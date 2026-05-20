package com.country.routing.controller;

import com.country.routing.dto.RouteResponse;
import com.country.routing.exception.NoRouteFoundException;
import com.country.routing.service.RoutingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoutingController.class)
class RoutingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RoutingService routingService;

    @Test
    void getRoute_ValidRoute_ReturnsRoute() throws Exception {
        when(routingService.findRoute("CZE", "ITA"))
                .thenReturn(new RouteResponse(List.of("CZE", "AUT", "ITA")));

        mockMvc.perform(get("/routing/CZE/ITA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route").isArray())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"))
                .andExpect(jsonPath("$.route[2]").value("ITA"));
    }

    @Test
    void getRoute_LowercaseCodes_WorksCorrectly() throws Exception {
        when(routingService.findRoute("CZE", "ITA"))
                .thenReturn(new RouteResponse(List.of("CZE", "AUT", "ITA")));

        mockMvc.perform(get("/routing/cze/ita"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route").isArray());
    }

    @Test
    void getRoute_SameOriginAndDestination_ReturnsBadRequest() throws Exception {
        when(routingService.findRoute("CZE", "CZE"))
                .thenThrow(new IllegalArgumentException("Origin and destination must be different"));

        mockMvc.perform(get("/routing/CZE/CZE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void getRoute_NoRouteFound_ReturnsBadRequest() throws Exception {
        when(routingService.findRoute("CZE", "JPN"))
                .thenThrow(new NoRouteFoundException("CZE", "JPN"));

        mockMvc.perform(get("/routing/CZE/JPN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.code").value("NO_ROUTE_FOUND"));
    }
}
