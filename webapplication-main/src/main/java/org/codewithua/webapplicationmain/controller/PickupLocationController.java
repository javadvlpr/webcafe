package org.codewithua.webapplicationmain.controller;

import org.codewithua.webapplicationmain.entity.PickupLocation;
import org.codewithua.webapplicationmain.service.PickupLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pickup-locations")
@CrossOrigin(origins = "http://localhost:3000")
public class PickupLocationController {
    @Autowired
    private PickupLocationService pickupLocationService;

    @GetMapping
    public List<PickupLocation> getPickupLocations(@RequestParam String countryCode) {
        return pickupLocationService.getActivePickupLocations(countryCode);
    }
}
