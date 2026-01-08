package org.codewithua.webapplicationmain.service;


import org.codewithua.webapplicationmain.entity.Country;
import org.codewithua.webapplicationmain.payload.CountryDTO;

import java.util.List;

public interface CountryService {

    CountryDTO save(CountryDTO countryDTO);

    CountryDTO update(Long id, CountryDTO countryDTO);

    void delete(Long id);

    CountryDTO getById(Long id);

    List<CountryDTO> getAll();

    Country getCountryByCode(String countryCode);
}
