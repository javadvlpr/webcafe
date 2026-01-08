package org.codewithua.webapplicationmain.service.impl;

import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.entity.Country;
import org.codewithua.webapplicationmain.payload.CountryDTO;
import org.codewithua.webapplicationmain.repository.CountryRepository;
import org.codewithua.webapplicationmain.service.CountryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CountryServiceImpl implements CountryService {

    private final CountryRepository countryRepository;

    @Override
    public CountryDTO save(CountryDTO countryDTO) {
        Country country = toCountry(countryDTO);
        country.setId(null);
        return toCountryDTO(countryRepository.save(country));
    }

    @Override
    public CountryDTO update(Long id, CountryDTO countryDTO) {
        Country country = countryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Country not found with id " + id));
        updateEntity(country, countryDTO);
        return toCountryDTO(countryRepository.save(country));
    }

    @Override
    public void delete(Long id) {
        countryRepository.deleteById(id);
    }

    @Override
    public CountryDTO getById(Long id) {
        return countryRepository.findById(id)
                .map(this::toCountryDTO)
                .orElseThrow(() -> new RuntimeException("Country not found with id " + id));
    }

    @Override
    public List<CountryDTO> getAll() {
        return countryRepository.findAll()
                .stream()
                .map(this::toCountryDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Country getCountryByCode(String countryCode) {
        return countryRepository.findByCountryCode(countryCode).orElseThrow();
    }


    private CountryDTO toCountryDTO(Country country) {
        return CountryDTO.builder()
                .id(country.getId())
                .name(country.getName())
                .countryCode(country.getCountryCode())
                .currency(country.getCurrency())
                .vat(country.getVat())
                .build();
    }

    private Country toCountry(CountryDTO countryDTO) {
        return Country.builder()
                .id(countryDTO.getId())
                .name(countryDTO.getName())
                .countryCode(countryDTO.getCountryCode())
                .currency(countryDTO.getCurrency())
                .vat(countryDTO.getVat())
                .build();
    }

    private void updateEntity(Country entity, CountryDTO dto) {
        entity.setName(dto.getName());
        entity.setCountryCode(dto.getCountryCode());
        entity.setCurrency(dto.getCurrency());
        entity.setVat(dto.getVat());
    }
}
