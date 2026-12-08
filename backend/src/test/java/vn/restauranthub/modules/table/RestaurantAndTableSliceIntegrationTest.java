package vn.restauranthub.modules.table;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import vn.restauranthub.common.security.JwtTokenService;
import vn.restauranthub.common.security.Role;
import vn.restauranthub.modules.menu.domain.RestaurantInfoEntity;
import vn.restauranthub.modules.menu.repository.RestaurantInfoRepository;
import vn.restauranthub.modules.table.domain.RestaurantTableEntity;
import vn.restauranthub.modules.table.domain.TableStatus;
import vn.restauranthub.modules.table.repository.RestaurantTableRepository;
import vn.restauranthub.support.AbstractIntegrationTest;

class RestaurantAndTableSliceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RestaurantInfoRepository restaurantInfoRepository;

    @Autowired
    private RestaurantTableRepository restaurantTableRepository;

    @Autowired
    private JwtTokenService jwtTokenService;

    @BeforeEach
    void setUp() {
        restaurantInfoRepository.deleteAll();
        restaurantTableRepository.deleteAll();

        RestaurantInfoEntity info = new RestaurantInfoEntity();
        info.setName("RestaurantHub Test");
        info.setAddress("128 Nguyen Hue, Q1");
        info.setPhone("028-3822-6868");
        info.setLatitude(new BigDecimal("10.7734120"));
        info.setLongitude(new BigDecimal("106.7037210"));
        info.setOpeningHours("08:00 - 22:00");
        restaurantInfoRepository.save(info);

        RestaurantTableEntity t1 = new RestaurantTableEntity();
        t1.setCode("T01");
        t1.setName("Ban 01");
        t1.setCapacity(4);
        t1.setFloorArea("Tang 1");
        t1.setStatus(TableStatus.AVAILABLE);
        t1.setActive(true);
        restaurantTableRepository.save(t1);
    }

    @Test
    void restaurantInfoIsPublic() throws Exception {
        mockMvc.perform(get("/api/restaurant-info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("RestaurantHub Test"))
                .andExpect(jsonPath("$.openingHours").value("08:00 - 22:00"));
    }

    @Test
    void restaurantTablesEnforcesAdminAndReceptionistAuthorization() throws Exception {
        // Anonymous -> 401
        mockMvc.perform(get("/api/restaurant-tables"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("TOKEN_EXPIRED"));

        // CUSTOMER -> 403 ACCESS_DENIED
        String customerToken = jwtTokenService.generateAccessToken(10L, "cust", Set.of(Role.CUSTOMER));
        mockMvc.perform(get("/api/restaurant-tables")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + customerToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("ACCESS_DENIED"));

        // WAITER -> 403 ACCESS_DENIED
        String waiterToken = jwtTokenService.generateAccessToken(11L, "waiter", Set.of(Role.WAITER));
        mockMvc.perform(get("/api/restaurant-tables")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + waiterToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("ACCESS_DENIED"));

        // RECEPTIONIST -> 200 OK
        String receptionToken = jwtTokenService.generateAccessToken(12L, "reception", Set.of(Role.RECEPTIONIST));
        mockMvc.perform(get("/api/restaurant-tables")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + receptionToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("T01"));

        // ADMIN -> 200 OK
        String adminToken = jwtTokenService.generateAccessToken(13L, "admin", Set.of(Role.ADMIN));
        mockMvc.perform(get("/api/restaurant-tables")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("T01"));
    }
}
