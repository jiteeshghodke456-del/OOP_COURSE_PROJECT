package com.oop.bank.service;

import java.util.Locale;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.oop.bank.repository.AccountRepository;

/**
 * Tells Spring Security how to find a user when someone logs in.
 * Spring then compares the typed password with the stored BCrypt hash for us
 * (in constant time, so attackers cannot guess the password by measuring response times).
 */
@Service
public class AccountUserDetailsService implements UserDetailsService {

	private final AccountRepository accounts;

	public AccountUserDetailsService(AccountRepository accounts) {
		this.accounts = accounts;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		String normalized = username.trim().toLowerCase(Locale.ROOT);
		return accounts.findByUsername(normalized)
				.map(account -> User.withUsername(account.getUsername())
						.password(account.getPasswordHash())
						.roles("CUSTOMER")
						.build())
				// Same vague message for "wrong user" and "wrong password" so attackers
				// cannot find out which usernames exist.
				.orElseThrow(() -> new UsernameNotFoundException("Bad credentials"));
	}
}
