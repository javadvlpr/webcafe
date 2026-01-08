package org.codewithua.webapplicationmain.service.impl;

import org.codewithua.webapplicationmain.entity.DeliveryZone;
import org.codewithua.webapplicationmain.repository.DeliveryZoneRepository;
import org.codewithua.webapplicationmain.service.DeliveryZoneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeliveryZoneServiceImpl implements DeliveryZoneService {
    @Autowired
    private DeliveryZoneRepository deliveryZoneRepository;

    @Override
    public List<DeliveryZone> getActiveDeliveryZones(String countryCode) {
        return deliveryZoneRepository.findByCountryCodeAndActiveTrue(countryCode);
    }
}
