package sk.sideproject.countryrouteservice.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import sk.sideproject.countryrouteservice.model.CountryData;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class CountryDataLoader {

    private final ObjectMapper objectMapper;

    public CountryDataLoader(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<CountryData> load(Resource resource) {
        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, new TypeReference<>() {
            });
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load country data from " + resource.getDescription(), exception);
        }
    }
}
