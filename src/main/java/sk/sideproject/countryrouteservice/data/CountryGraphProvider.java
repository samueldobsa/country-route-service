package sk.sideproject.countryrouteservice.data;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import sk.sideproject.countryrouteservice.model.CountryData;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

@Component
public class CountryGraphProvider {

    private static final String COUNTRY_DATA_PATH = "data/countries.json";
    private static final Pattern COUNTRY_CODE_PATTERN = Pattern.compile("[A-Z]{3}");

    private final Map<String, List<String>> graph;

    public CountryGraphProvider(CountryDataLoader countryDataLoader) {
        List<CountryData> countries = countryDataLoader.load(new ClassPathResource(COUNTRY_DATA_PATH));
        this.graph = createGraph(countries);
    }

    public Map<String, List<String>> graph() {
        return graph;
    }

    static Map<String, List<String>> createGraph(List<CountryData> countries) {
        Map<String, TreeSet<String>> mutableGraph = new TreeMap<>();

        for (CountryData country : countries) {
            if (country == null) {
                continue;
            }
            String countryCode = normalizeCountryCode(country.cca3());
            if (countryCode != null) {
                mutableGraph.computeIfAbsent(countryCode, ignored -> new TreeSet<>());
            }
        }

        for (CountryData country : countries) {
            if (country == null) {
                continue;
            }
            String countryCode = normalizeCountryCode(country.cca3());
            if (countryCode == null || country.borders() == null) {
                continue;
            }

            for (String border : country.borders()) {
                String borderCode = normalizeCountryCode(border);
                if (borderCode == null || countryCode.equals(borderCode) || !mutableGraph.containsKey(borderCode)) {
                    continue;
                }
                mutableGraph.get(countryCode).add(borderCode);
                mutableGraph.get(borderCode).add(countryCode);
            }
        }

        Map<String, List<String>> immutableGraph = new TreeMap<>();
        mutableGraph.forEach((countryCode, borders) -> immutableGraph.put(countryCode, List.copyOf(borders)));
        return Collections.unmodifiableMap(immutableGraph);
    }

    private static String normalizeCountryCode(String countryCode) {
        if (countryCode == null) {
            return null;
        }
        String normalizedCode = countryCode.trim().toUpperCase(Locale.ROOT);
        return COUNTRY_CODE_PATTERN.matcher(normalizedCode).matches() ? normalizedCode : null;
    }
}
