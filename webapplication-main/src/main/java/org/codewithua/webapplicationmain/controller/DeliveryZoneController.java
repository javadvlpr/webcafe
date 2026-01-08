package org.codewithua.webapplicationmain.controller;

import org.codewithua.webapplicationmain.entity.DeliveryZone;
import org.codewithua.webapplicationmain.service.DeliveryZoneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/delivery-zones")
@CrossOrigin(origins = "http://localhost:3000")
public class DeliveryZoneController {
    @Autowired
    private DeliveryZoneService deliveryZoneService;

    @GetMapping
    public List<DeliveryZone> getDeliveryZones(@RequestParam String countryCode) {
        return deliveryZoneService.getActiveDeliveryZones(countryCode);
    }
}
