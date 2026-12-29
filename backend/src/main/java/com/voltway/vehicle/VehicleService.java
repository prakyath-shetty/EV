package com.voltway.vehicle;
import jakarta.transaction.Transactional; import org.springframework.stereotype.Service; import java.math.BigDecimal; import java.util.*;
@Service public class VehicleService {
    private final VehicleRepository vehicles; public VehicleService(VehicleRepository vehicles){this.vehicles=vehicles;}
    public List<Vehicle> list(String owner){return vehicles.findByOwnerEmailOrderByCreatedAtDesc(owner);}
    @Transactional public Vehicle create(String owner,String make,String model,int year,BigDecimal battery,BigDecimal power,String connector,BigDecimal range,BigDecimal consumption){return vehicles.save(new Vehicle(owner,make,model,year,battery,power,connector,range,consumption));}
    @Transactional public Vehicle update(String owner,UUID id,String make,String model,int year,BigDecimal battery,BigDecimal power,String connector,BigDecimal range,BigDecimal consumption,boolean favourite){var v=owned(owner,id);v.update(make,model,year,battery,power,connector,range,consumption,favourite);return v;}
    @Transactional public void delete(String owner,UUID id){vehicles.delete(owned(owner,id));}
    private Vehicle owned(String owner,UUID id){return vehicles.findByIdAndOwnerEmail(id,owner).orElseThrow(()->new NoSuchElementException("vehicle not found"));}
}
