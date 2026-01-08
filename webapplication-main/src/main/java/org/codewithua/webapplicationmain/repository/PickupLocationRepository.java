package org.codewithua.webapplicationmain.repository;

import org.codewithua.webapplicationmain.entity.PickupLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PickupLocationRepository extends JpaRepository<PickupLocation, Long> {
    List<PickupLocation> findByCountryCodeAndActiveTrue(String countryCode);
}
