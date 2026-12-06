package com.fabio.carcare.vehicle;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    @GetMapping
    public List<VehicleResponse> list(){

        return List.of(
                new VehicleResponse(1,"Toyota","yaris",2012,"QZ-27-49",
                "diesel",104568),
                new VehicleResponse(2,"Seat","Ibiza",2001, "80-61-JK",
                        "Gasoline",87073)
        );
    }
}
