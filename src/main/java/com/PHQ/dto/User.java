package com.PHQ.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

	private String id;

	private String firstName;

	private String lastName;

	private String username;

	private String password;

	private String email;

}
