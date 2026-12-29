package com.voltway.vehicle;

import com.voltway.api.VehicleController;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class VehicleValidationTest {
    @Test void rejectsInvalidVehicleSpecificationsAtApiBoundary() {
        var validator=Validation.buildDefaultValidatorFactory().getValidator();
        var input=new VehicleController.VehicleInput("","Model",1880,BigDecimal.ZERO,BigDecimal.ZERO,"",BigDecimal.ZERO,BigDecimal.ZERO,false,"", "",BigDecimal.valueOf(120),BigDecimal.ZERO,BigDecimal.ZERO);
        assertTrue(validator.validate(input).size()>=8);
    }
}
