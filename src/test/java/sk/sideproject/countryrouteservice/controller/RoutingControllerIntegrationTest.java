package sk.sideproject.countryrouteservice.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RoutingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsRouteFromCzechRepublicToItaly() throws Exception {
        mockMvc.perform(get("/routing/CZE/ITA"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"route":["CZE","AUT","ITA"]}
                        """));
    }

    @Test
    void acceptsLowercaseCountryCodes() throws Exception {
        mockMvc.perform(get("/routing/cze/ita"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"route":["CZE","AUT","ITA"]}
                        """));
    }

    @Test
    void returnsSingleCountryForSameOriginAndDestination() throws Exception {
        mockMvc.perform(get("/routing/CZE/CZE"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"route":["CZE"]}
                        """));
    }

    @Test
    void returnsBadRequestForMalformedCountryCode() throws Exception {
        mockMvc.perform(get("/routing/CZ/ITA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Origin country code must contain exactly three letters"))
                .andExpect(jsonPath("$.path").value("/routing/CZ/ITA"));
    }

    @Test
    void returnsBadRequestForUnknownCountry() throws Exception {
        mockMvc.perform(get("/routing/ZZZ/ITA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Country not found: ZZZ"));
    }

    @Test
    void returnsBadRequestWhenNoLandRouteExists() throws Exception {
        mockMvc.perform(get("/routing/CZE/AUS"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "status": 400,
                          "error": "Bad Request",
                          "message": "No land route found from CZE to AUS",
                          "path": "/routing/CZE/AUS"
                        }
                        """));
    }
}
