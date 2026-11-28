package com.klef.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
public class UserServiceIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private DiscoveryClient discoveryClient;

	// Login and extract JWT token
	private String getJWTToken(String email, String password) throws Exception {
		String loginRequest = "{"
				+ "\"email\":\"" + email + "\","
				+ "\"password\":\"" + password + "\""
				+ "}";

		MvcResult result = mockMvc.perform(
				post("/user/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(loginRequest)
		)
		.andExpect(status().isOk())
		.andReturn();

		String response = result.getResponse().getContentAsString();
		JsonNode jsonNode = objectMapper.readTree(response);
		JsonNode tokenNode = jsonNode.get("token");

		assertNotNull(tokenNode, "JWT token was not generated");
		String token = tokenNode.asText();
		assertFalse(token.isBlank(), "JWT token is empty");

		return token;
	}

	private String getAdminJWTToken() throws Exception {
		return getJWTToken("dheeraj@klu.in", "dheeraj123");
	}

	private String getUserJWTToken() throws Exception {
		return getJWTToken("lohitha@klu.in", "lohitha123");
	}

	// TEST CASE 1: Valid Workflow (Login -> JWT -> Protected API -> 200 OK)
	@Test
	void testValidWorkflow() throws Exception {
		System.out.println("==========================================");
		System.out.println("TEST CASE 1 : VALID WORKFLOW");
		System.out.println("==========================================");

		String token = getAdminJWTToken();
		assertNotNull(token);

		MvcResult result = mockMvc.perform(
				get("/user/displayall")
						.header("Authorization", "Bearer " + token)
		)
		.andExpect(status().isOk())
		.andReturn();

		String response = result.getResponse().getContentAsString();
		assertNotNull(response);
		assertFalse(response.isBlank());
		System.out.println("Status Code : " + result.getResponse().getStatus());
		System.out.println("TC-1 PASSED : Valid credentials -> JWT -> Protected API -> Success");
	}

	// TEST CASE 2: Invalid JWT Token -> 401 Unauthorized
	@Test
	void testInvalidJWT() throws Exception {
		System.out.println("==========================================");
		System.out.println("TEST CASE 2 : INVALID JWT");
		System.out.println("==========================================");

		String invalidToken = "invalid-jwt-token";
		MvcResult result = mockMvc.perform(
				get("/user/displayall")
						.header("Authorization", "Bearer " + invalidToken)
		)
		.andReturn();

		int status = result.getResponse().getStatus();
		System.out.println("Status Code : " + status);
		assertEquals(401, status);
		System.out.println("TC-2 PASSED : INVALID JWT -> 401");
	}

	// TEST CASE 3: No JWT Token -> 401 Unauthorized
	@Test
	void testNoJWTToken() throws Exception {
		System.out.println("==========================================");
		System.out.println("TEST CASE 3 : NO JWT TOKEN");
		System.out.println("==========================================");

		MvcResult result = mockMvc.perform(
				get("/user/displayall")
		)
		.andReturn();

		int status = result.getResponse().getStatus();
		System.out.println("Status Code : " + status);
		assertEquals(401, status);
		System.out.println("TC-3 PASSED : NO JWT -> 401");
	}

	// TEST CASE 4: Role-Based Access Control (USER forbidden on ADMIN endpoint)
	@Test
	void testRoleBasedAccessControl() throws Exception {
		System.out.println("==========================================");
		System.out.println("TEST CASE 4 : ROLE-BASED ACCESS CONTROL");
		System.out.println("==========================================");

		String userToken = getUserJWTToken();

		// USER role attempting to access ADMIN-only endpoint
		MvcResult result = mockMvc.perform(
				get("/user/displayall")
						.header("Authorization", "Bearer " + userToken)
		)
		.andReturn();

		int status = result.getResponse().getStatus();
		System.out.println("Status Code for USER accessing ADMIN endpoint: " + status);
		assertEquals(403, status);

		// USER role accessing permitted endpoint
		MvcResult allowedResult = mockMvc.perform(
				get("/user/display/3")
						.header("Authorization", "Bearer " + userToken)
		)
		.andExpect(status().isOk())
		.andReturn();

		System.out.println("Status Code for USER accessing own profile: " + allowedResult.getResponse().getStatus());
		System.out.println("TC-4 PASSED : Role-based security verified");
	}

	// TEST CASE 5: Inter-Service Communication & Circuit Breaker Fallback
	@Test
	void testInterServiceCommunicationWithCircuitBreaker() throws Exception {
		System.out.println("==========================================");
		System.out.println("TEST CASE 5 : INTER-SERVICE COMMUNICATION & CIRCUIT BREAKER");
		System.out.println("==========================================");

		String token = getAdminJWTToken();

		// Calling /user/allevents invokes EventService via Feign with CircuitBreaker fallback
		MvcResult result = mockMvc.perform(
				get("/user/allevents")
						.header("Authorization", "Bearer " + token)
		)
		.andExpect(status().isOk())
		.andReturn();

		String response = result.getResponse().getContentAsString();
		assertNotNull(response);
		System.out.println("Inter-service call response: " + response);
		System.out.println("TC-5 PASSED : Inter-service call returned cleanly (or handled via fallback)");
	}

	// TEST CASE 6: Service Discovery Check
	@Test
	void testServiceDiscovery() {
		System.out.println("==========================================");
		System.out.println("TEST CASE 6 : SERVICE DISCOVERY CHECK");
		System.out.println("==========================================");

		List<String> services = discoveryClient.getServices();
		System.out.println("Registered services in Eureka: " + services);
		assertNotNull(services);

		List<ServiceInstance> instances = discoveryClient.getInstances("user-service");
		System.out.println("User service instances found: " + instances.size());
		assertNotNull(instances);
		System.out.println("TC-6 PASSED : Service discovery check complete");
	}

	// TEST CASE 7: Public Home API Call
	@Test
	void testPublicHomeAPI() throws Exception {
		mockMvc.perform(
				get("/user/")
		)
		.andExpect(status().isOk())
		.andExpect(content().string("User Service Project"));
	}
}

