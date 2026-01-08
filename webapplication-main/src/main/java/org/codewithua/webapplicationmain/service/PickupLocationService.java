package org.codewithua.webapplicationmain.service;

import org.codewithua.webapplicationmain.entity.PickupLocation;
import java.util.List;

public interface PickupLocationService {
    List<PickupLocation> getActivePickupLocations(String countryCode);
}
