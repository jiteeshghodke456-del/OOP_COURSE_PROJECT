package com.oop.bank.controller;

import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.oop.bank.exception.BankException;

/**
 * Turns Java exceptions into clean JSON error messages like {"error": "Insufficient funds."}.
 *
 * SECURITY IDEA: DON'T LEAK INTERNALS
 * A raw stack trace tells an attacker which libraries, versions and table names we use.
 * Unknown errors are logged on the server and the user only sees a generic message.
 */
@RestControllerAdvice
public class ErrorHandler {

	private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);

	/** Broken banking rule (insufficient funds, unknown user...) -> 400 */
	@ExceptionHandler(BankException.class)
	public ResponseEntity<Map<String, String>> bankRule(BankException e) {
		return error(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	/** @Valid failed (blank username, negative amount...) -> 400 with the first problem */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> invalid(MethodArgumentNotValidException e) {
		String message = e.getBindingResult().getFieldErrors().stream()
				.map(f -> f.getField() + ": " + f.getDefaultMessage())
				.collect(Collectors.joining("; "));
		return error(HttpStatus.BAD_REQUEST, message);
	}

	/** JSON could not be read (e.g. amount = "abc") -> 400 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, String>> unreadable(HttpMessageNotReadableException e) {
		return error(HttpStatus.BAD_REQUEST, "Request body is not valid JSON.");
	}

	/** Two people registered the same username at the same moment -> the unique constraint caught it */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, String>> conflict(DataIntegrityViolationException e) {
		return error(HttpStatus.CONFLICT, "That username is already taken.");
	}

	/** @Version detected a concurrent update -> ask the user to retry */
	@ExceptionHandler(OptimisticLockingFailureException.class)
	public ResponseEntity<Map<String, String>> busy(OptimisticLockingFailureException e) {
		return error(HttpStatus.CONFLICT, "The account was busy. Please try again.");
	}

	/** Anything we did not expect -> 500 without details */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, String>> unexpected(Exception e) {
		// Normal web errors (404 unknown URL, 405 wrong method...) already know their status code.
		if (e instanceof ErrorResponse web) {
			return error(HttpStatus.valueOf(web.getStatusCode().value()), web.getBody().getTitle());
		}
		log.error("Unexpected error", e);
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.");
	}

	private static ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
		return ResponseEntity.status(status).body(Map.of("error", message));
	}
}
