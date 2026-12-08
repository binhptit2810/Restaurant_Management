package vn.restauranthub.modules.user;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import vn.restauranthub.common.security.JwtTokenService;
import vn.restauranthub.common.security.Role;
import vn.restauranthub.modules.auth.api.LoginRequest;
import vn.restauranthub.modules.user.api.CreateStaffUserRequest;
import vn.restauranthub.support.AbstractIntegrationTest;

class AdminUserManagementIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Test
    void onlyAdminCanCreateStaffAccountsAndCreatedStaffCanOnlyLoginToOwnRolePortal() throws Exception {
        CreateStaffUserRequest createChef = new CreateStaffUserRequest(
                "chef_created_by_admin",
                "ChefPass123",
                "Đầu bếp Minh",
                "0909111222",
                "chef.minh@restauranthub.vn",
                Role.CHEF
        );

        // Anonymous -> 401
        mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createChef)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("TOKEN_EXPIRED"));

        // Non-admin (CUSTOMER & RECEPTIONIST) -> 403 ACCESS_DENIED
        String customerToken = jwtTokenService.generateAccessToken(201L, "cust_u", Set.of(Role.CUSTOMER));
        mockMvc.perform(post("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createChef)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("ACCESS_DENIED"));

        String receptionToken = jwtTokenService.generateAccessToken(202L, "rec_u", Set.of(Role.RECEPTIONIST));
        mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + receptionToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("ACCESS_DENIED"));

        // ADMIN creates CHEF account -> 201 Created
        String adminToken = jwtTokenService.generateAccessToken(200L, "admin_u", Set.of(Role.ADMIN));
        mockMvc.perform(post("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createChef)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("chef_created_by_admin"))
                .andExpect(jsonPath("$.roles", hasItem("CHEF")))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        // Duplicate username -> 409 CONFLICT
        mockMvc.perform(post("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createChef)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("CONFLICT"));

        // ADMIN cannot create CUSTOMER via staff endpoint -> 422 BUSINESS_RULE_VIOLATED
        CreateStaffUserRequest createCustomer = new CreateStaffUserRequest(
                "cust_via_admin",
                "CustPass123",
                "Khach Hang",
                null,
                null,
                Role.CUSTOMER
        );
        mockMvc.perform(post("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createCustomer)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("BUSINESS_RULE_VIOLATED"));

        // ADMIN lists users -> includes newly created chef
        mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].username", hasItem("chef_created_by_admin")));

        // Newly created CHEF logs into CHEF portal -> 200 OK
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginRequest("chef_created_by_admin", "ChefPass123", Role.CHEF))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.user.roles", hasItem("CHEF")));

        // Newly created CHEF tries to log into CASHIER or CUSTOMER portal -> 403 ACCESS_DENIED
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginRequest("chef_created_by_admin", "ChefPass123", Role.CASHIER))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("ACCESS_DENIED"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginRequest("chef_created_by_admin", "ChefPass123", Role.CUSTOMER))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("ACCESS_DENIED"));
    }
}
