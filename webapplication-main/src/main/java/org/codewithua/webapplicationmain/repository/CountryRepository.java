package org.codewithua.webapplicationmain.repository;

import org.codewithua.webapplicationmain.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;


import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

public interface CountryRepository extends JpaRepository<Country, Long> {
    // Давлат кодлари рўйхати орқали Country Entity'ларини топиш учун
    List<Country> findAllByCountryCodeIn(List<String> countryCodes);
    Optional<Country> findByCountryCode(String countryCode);
}