package com.oop.bank.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.oop.bank.dto.AccountView;
import com.oop.bank.dto.RegisterRequest;
import com.oop.bank.dto.TransferRequest;
import com.oop.bank.dto.TransferView;
import com.oop.bank.service.BankService;

import jakarta.validation.Valid;

/**
 * The REST API the website calls. Every URL starts with /api.
 *
 *   GET  /api/health      -> is the server up?           (public)
 *   POST /api/register    -> create an account           (public)
 *   GET  /api/me          -> my name and balance         (login required)
 *   GET  /api/history     -> my last 50 transfers        (login required)
 *   POST /api/transfer    -> send money to someone       (login required)
 *
 * SECURITY IDEA: THE SERVER DECIDES WHO YOU ARE
 * "Principal" is filled in by Spring Security after checking the password.
 * We never trust a username sent in the request body to decide whose money to move.
 */
@RestController
@RequestMapping("/api")
public class BankController {

	private final BankService bankService;

	public BankController(BankService bankService) {
		this.bankService = bankService;
	}

	@GetMapping("/health")
	public Map<String, String> health() {
		return Map.of("status", "UP", "server", "Java " + Runtime.version().feature());
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public AccountView register(@Valid @RequestBody RegisterRequest request) {
		return bankService.register(request);
	}

	@GetMapping("/me")
	public AccountView me(Principal principal) {
		return bankService.getAccount(principal.getName());
	}

	@GetMapping("/history")
	public List<TransferView> history(Principal principal) {
		return bankService.history(principal.getName());
	}

	@PostMapping("/transfer")
	public AccountView transfer(Principal principal, @Valid @RequestBody TransferRequest request) {
		return bankService.transfer(principal.getName(), request);
	}
}
