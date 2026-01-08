package org.codewithua.webapplicationmain.repository;

import org.codewithua.webapplicationmain.entity.DeliveryZone;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeliveryZoneRepository extends JpaRepository<DeliveryZone, Long> {
    List<DeliveryZone> findByCountryCodeAndActiveTrue(String countryCode);
}
