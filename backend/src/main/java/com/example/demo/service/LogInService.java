package com.example.demo.service;

import com.example.demo.domain.Customer;
import com.example.demo.domain.LogIn;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.repository.LogInRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Locale;

@Service
@AllArgsConstructor
public class LogInService {
	//Variables for password generation
	private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
	private static final String NUMBERS = "0123456789";
	private static final String SPECIAL_CHARACTERS = "!@#$*";
	private static final String PASSWORD_CHARACTERS = LETTERS + NUMBERS + SPECIAL_CHARACTERS;
	private static final SecureRandom RANDOM = new SecureRandom();

	private final LogInRepository logInRepository;
	private final CustomerRepository customerRepository;
	private final EmailService emailService;

	//Creates a new user
	@Transactional
	public LogIn create(LogIn registeredUser){
		return logInRepository.save(registeredUser);
	}

	//Creates new user credentials and sends an email to the user with those credentials
	@Transactional
	public LogIn createCustomerCredentials(Customer customer) {

		//If first and last name are NULL, throw exception
		if (customer.getId() == null
				|| customer.getFirstName() == null || customer.getFirstName().isBlank()
				|| customer.getLastName() == null || customer.getLastName().isBlank()) {
			throw new IllegalArgumentException("Customer ID, first name, and last name are required");
		}

		//Set the user variables to those entered in
		String firstName = customer.getFirstName().trim();
		String lastName = customer.getLastName().trim();
		LogIn credentials = new LogIn();
		credentials.setFirstName(firstName);
		credentials.setLastName(lastName);
		credentials.setUserName(
				firstName.substring(0, 1).toLowerCase(Locale.ROOT)
						+ lastName.toLowerCase(Locale.ROOT)
						+ customer.getId());
		credentials.setPassword(generatePassword(customer));
		credentials.setRole("customer");
		credentials.setCustomerId(customer.getId());

		//Sends credentials to the customer using email and saves the credentials to the database
		emailService.sendEmail(customer.getEmail(), "Credentials", "username: " + credentials.getUserName() + "\npassword: " + credentials.getPassword());
		return logInRepository.save(credentials);
	}

	//Finds the customer record from an email and sends a temporary password to the customer's email
	@Transactional
	public LogIn forgotPassword(String email){
		//Finds the customer record based on the email
		Customer customer = customerRepository.findByEmailIgnoreCase(email.trim()).orElse(null);
		if (customer == null) {
			return null;
		}

		//Sets the customer's password to the temporary password
		LogIn credentials = logInRepository.findByCustomerId(customer.getId());
		String username = credentials.getUserName();
		String temporaryPassword = generateTemporaryPassword();
		credentials.setPassword(temporaryPassword);
		logInRepository.save(credentials);

		//Sends an email to the customer with the temporary password
		emailService.sendEmail(customer.getEmail(), "Password reset", "Your username is: " + username + "\nYour temporary password is: " + temporaryPassword);
		return credentials;
	}

	//Updates a customer's password
	@Transactional
	public LogIn updatePassword(Long id, String newPassword){
		LogIn credentials = logInRepository.findByCustomerId(id);
		credentials.setPassword(newPassword);
		return logInRepository.save(credentials);
	}

	//Returns the credentials if found, for validation
	@Transactional
	public LogIn getCredentials(String userName, String password){
		return logInRepository.findByUserNameAndPassword(userName, password);
	}

	//Generates a password based on the customer's first name, last name, and their id
	private String generatePassword(Customer customer) {
		char firstName = customer.getFirstName().charAt(0);
		char lastName = customer.getLastName().charAt(0);
		long id = customer.getId();

		return "" + firstName + lastName + id + "00";
	}

	//Generates a random password
	private String generateTemporaryPassword() {
		char[] password = new char[12];
		password[0] = LETTERS.charAt(RANDOM.nextInt(LETTERS.length()));
		password[1] = NUMBERS.charAt(RANDOM.nextInt(NUMBERS.length()));
		password[2] = SPECIAL_CHARACTERS.charAt(RANDOM.nextInt(SPECIAL_CHARACTERS.length()));

		for (int i = 3; i < password.length; i++) {
			password[i] = PASSWORD_CHARACTERS.charAt(RANDOM.nextInt(PASSWORD_CHARACTERS.length()));
		}

		for (int i = password.length - 1; i > 0; i--) {
			int swapIndex = RANDOM.nextInt(i + 1);
			char current = password[i];
			password[i] = password[swapIndex];
			password[swapIndex] = current;
		}
		return new String(password);
	}
}
