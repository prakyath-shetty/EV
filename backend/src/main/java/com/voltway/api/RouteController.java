package com.voltway.api;
import com.voltway.route.*; import jakarta.validation.Valid; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/routes")
public class RouteController { private final RouteService routes; public RouteController(RouteService routes){this.routes=routes;} @PostMapping("/plan") public RoutePlan plan(@Valid @RequestBody RouteRequest request){return routes.plan(request);} }

