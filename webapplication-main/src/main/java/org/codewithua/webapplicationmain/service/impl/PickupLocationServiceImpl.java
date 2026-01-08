package org.codewithua.webapplicationmain.service.impl;

import org.codewithua.webapplicationmain.entity.PickupLocation;
import org.codewithua.webapplicationmain.repository.PickupLocationRepository;
import org.codewithua.webapplicationmain.service.PickupLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PickupLocationServiceImpl implements PickupLocationService {
    @Autowired
    private PickupLocationRepository pickupLocationRepository;

    @Override
    public List<PickupLocation> getActivePickupLocations(String countryCode) {
        return pickupLocationRepository.findByCountryCodeAndActiveTrue(countryCode);
    }
}
