package sk.sideproject.countryrouteservice.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import sk.sideproject.countryrouteservice.model.CountryData;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CountryDataLoaderTest {

    private final CountryDataLoader countryDataLoader = new CountryDataLoader(new ObjectMapper());

    @Test
    void loadsCountryCodesBordersAndCountryWithoutBorders() {
        List<CountryData> countries = countryDataLoader.load(new ClassPathResource("countries-fixture.json"));

        assertThat(countries).hasSize(6);
        assertThat(countries.getFirst().cca3()).isEqualTo("AAA");
        assertThat(countries.getFirst().borders()).containsExactly("BBB", "BBB", "ccc", "", null, "ZZZ");
        assertThat(countries.get(1).borders()).isEmpty();
        assertThat(countries.get(2).borders()).isNull();
    }
}
