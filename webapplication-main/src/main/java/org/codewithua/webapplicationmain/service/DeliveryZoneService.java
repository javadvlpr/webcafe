package org.codewithua.webapplicationmain.service;

import org.codewithua.webapplicationmain.entity.DeliveryZone;
import java.util.List;

public interface DeliveryZoneService {
    List<DeliveryZone> getActiveDeliveryZones(String countryCode);
}
