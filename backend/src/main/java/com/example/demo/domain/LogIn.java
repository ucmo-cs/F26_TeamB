package com.example.demo.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor // Lombok Library
@NoArgsConstructor // Lombok Library
@Data // Lombok library (Creates dataset)
@Entity // From JPA
public class LogIn {

	//Login id auto increments
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	//Login variables
	private String firstName;	//firstname of the user
	private String lastName;	//lastname of the user
	private String userName;	//username to log in with
	private String password;	//password to log in with
	private String role; 		//role of the user; Can be Admin or Customer
	private Long customerId;	//customer id of the user, NULL if an admin user
}
