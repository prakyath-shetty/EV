package com.voltway.route;
import jakarta.validation.constraints.*;
public record RouteRequest(@NotNull @DecimalMin("-90") @DecimalMax("90") Double originLat,
                           @NotNull @DecimalMin("-180") @DecimalMax("180") Double originLon,
                           @NotNull @DecimalMin("-90") @DecimalMax("90") Double destinationLat,
                           @NotNull @DecimalMin("-180") @DecimalMax("180") Double destinationLon,
                           @NotNull @DecimalMin("1") Double batteryKwh,
                           @NotNull @DecimalMin("0") @DecimalMax("100") Double socPercent,
                           @NotNull @DecimalMin("0") @DecimalMax("100") Double reservePercent,
                           @NotNull @DecimalMin("1") Double consumptionKwhPer100Km) {}

