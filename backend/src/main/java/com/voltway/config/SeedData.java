package com.voltway.config;
import com.voltway.station.*; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration;
@Configuration public class SeedData {
    @Bean CommandLineRunner seed(StationRepository stations, ChargerRepository chargers){return args->{if(stations.count()>0)return; var a=stations.save(new Station("VOLTWAY Indiranagar Hub","100 Feet Road, Bengaluru",12.9784,77.6408,StationStatus.AVAILABLE,0.24,true));var b=stations.save(new Station("VOLTWAY Airport Express","Terminal Road, Bengaluru",13.1986,77.7066,StationStatus.LIMITED,0.29,true));var c=stations.save(new Station("VOLTWAY Mangaluru Coast","NH 66, Mangaluru",12.9141,74.8560,StationStatus.AVAILABLE,0.22,true)); chargers.save(new Charger(a,"CCS2",120,ChargerStatus.AVAILABLE)); chargers.save(new Charger(a,"Type2",22,ChargerStatus.AVAILABLE)); chargers.save(new Charger(b,"CCS2",180,ChargerStatus.AVAILABLE)); chargers.save(new Charger(c,"CCS2",60,ChargerStatus.AVAILABLE));};}
}

