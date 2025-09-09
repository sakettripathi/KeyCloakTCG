package com.PHQ.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;


@RestController
@RequestMapping("/test")
@SecurityRequirement(name = "Keycloak")
public class TestController {
	
	@Autowired
	private RestTemplate restTemplate;

	@GetMapping("/public")
	// Public API
	public String getPublicAPI() {

		return "This is Public API";
	}
	
	@GetMapping("/private/user")
	@PreAuthorize("hasRole('ROLE_user')")
	public String getPrivateUserAPI() {
		return "This is user API";
	}
	
	@GetMapping("/private/admin")
	@PreAuthorize("hasRole('admin')")
	public String getPrivateAdminAPI() {
		return "This is Admin API";
	}
	
	@GetMapping("/private/admin/citizen-app")
	@PreAuthorize("hasRole('admin')")
	public String callCitizenApp(HttpServletRequest request) {
		String token = request.getHeader("Authorization").substring(7);
		HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
		HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(
            "http://localhost:9000/citizen/private/admin",
            HttpMethod.GET,
            entity,
            String.class
        );

        return response.getBody();
	}

}
