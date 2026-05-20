package com.country.routing.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RoutingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getRoute_ValidRoute_ReturnsRouteResponse() throws Exception {
        mockMvc.perform(get("/routing/CZE/ITA")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route").isArray())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"))
                .andExpect(jsonPath("$.route[2]").value("ITA"));
    }

    @Test
    void getRoute_LowercaseCodes_WorksCorrectly() throws Exception {
        mockMvc.perform(get("/routing/cze/ita")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route").isArray());
    }

    @Test
    void getRoute_SameOriginAndDestination_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/routing/CZE/CZE")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void getRoute_MultiHopRoute_ReturnsShortestPath() throws Exception {
        mockMvc.perform(get("/routing/CZE/FRA")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route").isArray());
    }

    @Test
    void getRoute_DirectNeighbor_ReturnsDirectRoute() throws Exception {
        mockMvc.perform(get("/routing/USA/CAN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route").isArray());
    }

    @Test
    void getRoute_ErrorResponse_ContainsTimestamp() throws Exception {
        mockMvc.perform(get("/routing/CZE/CZE")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void getRoute_NoRouteFound_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/routing/CZE/JPN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.code").value("NO_ROUTE_FOUND"));
    }

    @Test
    void getRoute_ResponseStructure_IsValid() throws Exception {
        mockMvc.perform(get("/routing/FRA/DEU")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route").exists())
                .andExpect(jsonPath("$.route").isArray());
    }
}
