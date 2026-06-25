package sk.sideproject.countryrouteservice.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import sk.sideproject.countryrouteservice.model.CountryData;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CountryGraphProviderTest {

    private final CountryDataLoader countryDataLoader = new CountryDataLoader(new ObjectMapper());

    @Test
    void createsImmutableUndirectedGraphAndIgnoresInvalidData() {
        List<CountryData> countries = countryDataLoader.load(new ClassPathResource("countries-fixture.json"));

        Map<String, List<String>> graph = CountryGraphProvider.createGraph(countries);

        assertThat(graph).containsOnlyKeys("AAA", "BBB", "CCC");
        assertThat(graph.get("AAA")).containsExactly("BBB", "CCC");
        assertThat(graph.get("BBB")).containsExactly("AAA");
        assertThat(graph.get("CCC")).containsExactly("AAA");
        assertThatThrownBy(() -> graph.put("DDD", List.of())).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> graph.get("AAA").add("DDD")).isInstanceOf(UnsupportedOperationException.class);
    }
}
