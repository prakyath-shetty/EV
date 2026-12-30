package com.voltway.booking;

import com.voltway.station.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import com.voltway.VoltwayApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.web.context.WebServerApplicationContext;
import com.voltway.auth.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named="VOLTWAY_TEST_DATABASE_URL",matches="jdbc:postgresql:.*")
class BookingPostgresConcurrencyTest {
    private static final String TEST_JWT_SECRET="voltway-integration-test-secret-32-bytes-minimum";
    private static final HttpClient HTTP=HttpClient.newHttpClient();
    private static ConfigurableApplicationContext context;
    private BookingService service;
    private BookingRepository bookings;
    private ChargerRepository chargers;
    private StationRepository stations;
    private BookingIdempotencyGuardRepository guards;
    private Charger fixtureCharger;
    private final List<UUID> createdBookingIds=Collections.synchronizedList(new ArrayList<>());
    private final List<String> createdKeys=Collections.synchronizedList(new ArrayList<>());

    @BeforeAll static void startApplication() {
        context=new SpringApplicationBuilder(VoltwayApplication.class).run(
                "--spring.datasource.url="+System.getenv("VOLTWAY_TEST_DATABASE_URL"),
                "--spring.datasource.username="+Optional.ofNullable(System.getenv("VOLTWAY_TEST_DATABASE_USERNAME")).orElse("voltway"),
                "--spring.datasource.password="+Optional.ofNullable(System.getenv("VOLTWAY_TEST_DATABASE_PASSWORD")).orElse("voltway"),
                "--spring.jpa.hibernate.ddl-auto=validate",
                "--server.port=0",
                "--voltway.auth.jwt-secret="+TEST_JWT_SECRET);
    }

    @AfterAll static void stopApplication() { if(context!=null)context.close(); }

    @BeforeEach void createFixture() {
        service=context.getBean(BookingService.class);bookings=context.getBean(BookingRepository.class);
        chargers=context.getBean(ChargerRepository.class);stations=context.getBean(StationRepository.class);
        guards=context.getBean(BookingIdempotencyGuardRepository.class);
        var station=stations.findAll().stream().findFirst().orElseThrow(()->new IllegalStateException("test database must be migrated and seeded"));
        fixtureCharger=chargers.saveAndFlush(new Charger(station,"TEST-CCS2",100,ChargerStatus.AVAILABLE));
    }

    @AfterEach void removeFixture() {
        bookings.deleteAllById(createdBookingIds);
        guards.deleteAllByIdempotencyKeyIn(createdKeys);
        if(fixtureCharger!=null)chargers.deleteById(fixtureCharger.getId());
        createdBookingIds.clear();createdKeys.clear();
    }

    @Test void serializesOverlappingReservationsOnOneCharger() throws Exception {
        Instant start=Instant.now().plusSeconds(3600),end=start.plusSeconds(3600);
        var pool=Executors.newFixedThreadPool(2);var gate=new CountDownLatch(1);
        try {
            Future<Booking> first=pool.submit(()->{gate.await();return create("race-a@voltway.test",start,end,"race-a-"+UUID.randomUUID());});
            Future<Booking> second=pool.submit(()->{gate.await();return create("race-b@voltway.test",start,end,"race-b-"+UUID.randomUUID());});
            gate.countDown();
            int succeeded=0,conflicted=0;
            for(Future<Booking> result:List.of(first,second))try{result.get(20,TimeUnit.SECONDS);succeeded++;}catch(ExecutionException e){if(e.getCause() instanceof IllegalStateException)conflicted++;else throw e;}
            assertEquals(1,succeeded);assertEquals(1,conflicted);
        } finally {pool.shutdownNow();}
    }

    @Test void sameConcurrentIdempotencyKeyReturnsOnePersistedBooking() throws Exception {
        Instant start=Instant.now().plusSeconds(3600),end=start.plusSeconds(1800);String key="idem-"+UUID.randomUUID();
        var pool=Executors.newFixedThreadPool(2);var gate=new CountDownLatch(1);
        try {
            Future<Booking> first=pool.submit(()->{gate.await();return create("same@voltway.test",start,end,key);});
            Future<Booking> second=pool.submit(()->{gate.await();return create("same@voltway.test",start,end,key);});
            gate.countDown();Booking a=first.get(20,TimeUnit.SECONDS),b=second.get(20,TimeUnit.SECONDS);
            assertEquals(a.getId(),b.getId());
            assertEquals(1,bookings.findByIdempotencyKey(key).stream().count());
        } finally {pool.shutdownNow();}
    }

    @Test void permitsAdjacentIntervalsAndSerializesCancellationAgainstReplacement() throws Exception {
        Instant start=Instant.now().plusSeconds(3600),middle=start.plusSeconds(1800),end=middle.plusSeconds(1800);
        Booking first=create("adjacent-a@voltway.test",start,middle,"adj-a-"+UUID.randomUUID());
        Booking adjacent=create("adjacent-b@voltway.test",middle,end,"adj-b-"+UUID.randomUUID());
        assertNotEquals(first.getId(),adjacent.getId());

        Instant overlapStart=end.plusSeconds(3600),overlapEnd=overlapStart.plusSeconds(3600);
        Booking active=create("cancel-race@voltway.test",overlapStart,overlapEnd,"cancel-old-"+UUID.randomUUID());
        var pool=Executors.newFixedThreadPool(2);var gate=new CountDownLatch(1);
        try {
            Future<?> cancel=pool.submit(()->{gate.await();service.cancel(active.getId(),active.getCustomerEmail());return null;});
            Future<Booking> replacement=pool.submit(()->{gate.await();return create("replacement@voltway.test",overlapStart,overlapEnd,"cancel-new-"+UUID.randomUUID());});
            gate.countDown();cancel.get(20,TimeUnit.SECONDS);
            try { replacement.get(20,TimeUnit.SECONDS); } catch(ExecutionException e) { assertInstanceOf(IllegalStateException.class,e.getCause()); }
            assertEquals(BookingStatus.CANCELLED,bookings.findById(active.getId()).orElseThrow().getStatus());
        } finally {pool.shutdownNow();}
    }

    @Test void reservationHttpApiEnforcesOwnerAndBearerTokenBoundaries() throws Exception {
        var auth=context.getBean(AuthService.class);
        String ownerEmail="owner-"+UUID.randomUUID()+"@voltway.test";
        String otherEmail="other-"+UUID.randomUUID()+"@voltway.test";
        var owner=auth.register(ownerEmail,"owner-test-password-123");
        var other=auth.register(otherEmail,"other-test-password-456");
        Instant start=Instant.now().plusSeconds(7200),end=start.plusSeconds(3600);String key="http-"+UUID.randomUUID();
        String payload="{\"chargerId\":\""+fixtureCharger.getId()+"\",\"startsAt\":\""+start+"\",\"endsAt\":\""+end+"\",\"idempotencyKey\":\""+key+"\",\"customerEmail\":\""+otherEmail+"\"}";
        var noAuth=send("POST","/api/v1/bookings",null,payload);
        assertEquals(401,noAuth.statusCode());
        var created=send("POST","/api/v1/bookings",owner.accessToken(),payload);
        assertEquals(200,created.statusCode(),created.body());
        UUID bookingId=UUID.fromString((String)new ObjectMapper().readValue(created.body(),Map.class).get("id"));
        createdBookingIds.add(bookingId);createdKeys.add(key);

        assertEquals(401,send("GET","/api/v1/bookings","not-a-jwt",null).statusCode());
        assertEquals(401,send("GET","/api/v1/bookings",expiredToken(ownerEmail),null).statusCode());
        var otherList=send("GET","/api/v1/bookings",other.accessToken(),null);
        assertEquals(200,otherList.statusCode());assertEquals("[]",otherList.body());
        assertEquals(404,send("DELETE","/api/v1/bookings/"+bookingId,other.accessToken(),null).statusCode());
        var ownerList=send("GET","/api/v1/bookings",owner.accessToken(),null);
        assertEquals(200,ownerList.statusCode());assertTrue(ownerList.body().contains(bookingId.toString()));
        assertEquals(204,send("DELETE","/api/v1/bookings/"+bookingId,owner.accessToken(),null).statusCode());
        var history=send("GET","/api/v1/bookings",owner.accessToken(),null);
        assertTrue(history.body().contains("CANCELLED"));
    }

    private Booking create(String email,Instant start,Instant end,String key) {
        Booking created=service.create(fixtureCharger.getId(),email,start,end,key);createdBookingIds.add(created.getId());createdKeys.add(key);return created;
    }

    private static HttpResponse<String> send(String method,String path,String token,String body)throws Exception {
        int port=((WebServerApplicationContext)context).getWebServer().getPort();
        var request=HttpRequest.newBuilder(URI.create("http://localhost:"+port+path));
        if(token!=null)request.header("Authorization","Bearer "+token);
        if(body!=null)request.header("Content-Type","application/json");
        request.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body));
        return HTTP.send(request.build(),HttpResponse.BodyHandlers.ofString());
    }

    private static String expiredToken(String subject)throws Exception {
        Base64.Encoder encoder=Base64.getUrlEncoder().withoutPadding();
        String header=encoder.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String claims=encoder.encodeToString(("{\"sub\":\""+subject+"\",\"role\":\"CUSTOMER\",\"iat\":1,\"exp\":1}").getBytes(StandardCharsets.UTF_8));
        String body=header+"."+claims;Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(TEST_JWT_SECRET.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
        return body+"."+encoder.encodeToString(mac.doFinal(body.getBytes(StandardCharsets.US_ASCII)));
    }
}
