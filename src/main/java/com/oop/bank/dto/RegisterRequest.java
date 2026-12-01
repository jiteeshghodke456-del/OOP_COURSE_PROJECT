package com.oop.bank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Data the browser sends when someone signs up.
 *
 * JAVA IDEA: RECORD = IMMUTABLE DATA CLASS
 * A record's fields are final. Once Spring creates it from the JSON, nobody can change it.
 * Java writes the constructor, getters, equals(), hashCode() and toString() for us.
 *
 * SECURITY IDEA: VALIDATE INPUT AT THE DOOR
 * The annotations below are checked automatically (because the controller uses @Valid)
 * BEFORE our code runs. Bad input is rejected with "400 Bad Request".
 */
public record RegisterRequest(

		@NotBlank
		@Pattern(regexp = "^[a-z0-9_]{3,20}$",
				message = "Username: 3-20 characters, lowercase letters, numbers or _")
		String username,

		@NotBlank
		@Size(max = 60, message = "Name is too long")
		String fullName,

		@NotBlank
		@Size(min = 8, max = 72, message = "Password must be 8-72 characters") // BCrypt only uses the first 72 bytes
		String password,

		// Optional. Only these two values are accepted.
		@Pattern(regexp = "^(SAVINGS|CURRENT)$", message = "Account type must be SAVINGS or CURRENT")
		String accountType) {

	/** Constructor overloading in a record: the old 3-argument form still works (defaults to SAVINGS). */
	public RegisterRequest(String username, String fullName, String password) {
		this(username, fullName, password, null);
	}

	public String accountTypeOrDefault() {
		return accountType == null ? "SAVINGS" : accountType;
	}
}
