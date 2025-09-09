package com.PHQ.controller;

import java.util.ArrayList;
import java.util.List;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.PHQ.dto.User;
import com.PHQ.security.KeycloakSecurityUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.ws.rs.core.Response;

@RestController
@RequestMapping("/keycloak")
@SecurityRequirement(name = "Keycloak")
public class UserResource {

	@Autowired
	KeycloakSecurityUtil keycloakUtil;
	
	@Value("${realm}")
	private String realm;
	
	@Operation(
		    summary = "Get all users",
		    description = "Fetches the list of all users from Keycloak"
		)
	@GetMapping("/users")
	public List<User> getUsers(){
		Keycloak keycloak = keycloakUtil.getKeyCloakInstance();
		List<UserRepresentation> userRepresentations = keycloak.realm(realm)
														.users().list();
		
		return mapUsers(userRepresentations);
	}
	
	private List<User> mapUsers(List<UserRepresentation> userRepresentations){
		ModelMapper modelMapper = new ModelMapper();
		return userRepresentations.stream()
                 .map(userRep -> modelMapper.map(userRep, User.class))
                 .toList();
	}
	
	@Operation(
		    summary = "Get a user identified by ID",
		    description = "Get the user identified by ID"
		)
	@GetMapping(value = "/users/{id}")
	public User getUser(@PathVariable("id") String id) {
		Keycloak keycloak = keycloakUtil.getKeyCloakInstance();
		return mapUser(keycloak.realm(realm).users().get(id).toRepresentation());
	}
	
	private User mapUser(UserRepresentation userRep) {
		ModelMapper modelMapper = new ModelMapper();
		return modelMapper.map(userRep, User.class);
	}
	
	@Operation(
		    summary = "Update the User",
		    description = "Update the user identified by ID (ID must be given in the user object)"
		)
	@PutMapping(value = "/user")
	public Response updateUser(@RequestBody User user) {
		UserRepresentation userRep = mapUserRep(user);
		Keycloak keycloak = keycloakUtil.getKeyCloakInstance();
		keycloak.realm(realm).users().get(user.getId()).update(userRep);
		return Response.ok(user).build();
	}
	
	@Operation(
		    summary = "Delete the User",
		    description = "Delete the user identified by ID"
		)
	@DeleteMapping(value = "/users/{id}")
	public Response deleteUser(@PathVariable("id") String id) {
		Keycloak keycloak = keycloakUtil.getKeyCloakInstance();
		keycloak.realm(realm).users().delete(id);
		return Response.ok().build();
	}
	
	@Operation(
		    summary = "Create user",
		    description = "Create the new user in keycloak"
		)
	@PostMapping("/user")
	public Response createUser(@RequestBody User user) {
		UserRepresentation userRep = mapUserRep(user);
		Keycloak keycloak = keycloakUtil.getKeyCloakInstance();
		Response response = keycloak.realm(realm).users().create(userRep);
		return Response.ok(response.getStatusInfo()).build();
	}
	
	private UserRepresentation mapUserRep(User user) {
		ModelMapper modelMapper = new ModelMapper();
		UserRepresentation userRep = modelMapper.map(user, UserRepresentation.class);
		userRep.setEnabled(true);
		userRep.setEmailVerified(true);
		List<CredentialRepresentation> creds = new ArrayList<>();
		CredentialRepresentation cred = new CredentialRepresentation();
		cred.setTemporary(false);
		cred.setType(CredentialRepresentation.PASSWORD);
		cred.setValue(user.getPassword());
		creds.add(cred);
		userRep.setCredentials(creds);
		return userRep;
	}
}
