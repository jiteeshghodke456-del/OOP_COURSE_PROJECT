package com.oop.bank.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * All security rules in one place.
 *
 * Every request passes through Spring Security's "filter chain" BEFORE it reaches
 * our controller. If the rules say no, our banking code never even runs.
 */
@Configuration
public class SecurityConfig {

	/** Websites that are allowed to call this API from a browser (set in application.properties). */
	@Value("${bank.allowed-origins}")
	private List<String> allowedOrigins;

	/**
	 * BCrypt password hashing. "10" is the cost: the hash is calculated 2^10 = 1024 times,
	 * which is fast for one login but very slow for an attacker trying millions of guesses.
	 */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(10);
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http
			// 1. WHO MAY CALL WHAT. Rules are checked top to bottom.
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(HttpMethod.GET, "/api/health").permitAll()
				.requestMatchers(HttpMethod.POST, "/api/register").permitAll()
				.requestMatchers("/api/**").authenticated()   // everything else in the API needs a login
				.anyRequest().permitAll())                     // the static website files (html/css/js)

			// 2. HOW TO LOG IN: HTTP Basic = username + password sent in the "Authorization" header
			//    on every request. Safe only over HTTPS (GitHub Pages and Render both use HTTPS).
			.httpBasic(basic -> basic.authenticationEntryPoint(jsonUnauthorized()))

			// 3. NO SERVER SESSION / COOKIES: each request proves who it is by itself ("stateless").
			.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

			// 4. CSRF protection is for cookie logins, where the browser sends the cookie automatically
			//    even when another site makes the request. We use no cookies, and the browser never
			//    remembers our Basic credentials (see jsonUnauthorized), so CSRF does not apply here.
			.csrf(csrf -> csrf.disable())

			// 5. CORS: only our own website(s) may call the API from JavaScript.
			.cors(Customizer.withDefaults());

		// Spring Security also adds safe HTTP headers by default:
		// X-Content-Type-Options: nosniff, X-Frame-Options: DENY (no clickjacking),
		// Cache-Control: no-store (balances are not cached), and HSTS on HTTPS.
		return http.build();
	}

	/**
	 * When a login is missing or wrong, reply with JSON and status 401.
	 * We deliberately do NOT send the "WWW-Authenticate" header, because that makes
	 * browsers show their own login pop-up and remember the password.
	 */
	private AuthenticationEntryPoint jsonUnauthorized() {
		return (request, response, exception) -> {
			response.setStatus(401);
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			response.getWriter().write("{\"error\":\"Wrong username or password.\"}");
		};
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration cors = new CorsConfiguration();
		cors.setAllowedOrigins(allowedOrigins);
		cors.setAllowedMethods(List.of("GET", "POST"));
		cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/api/**", cors);
		return source;
	}
}
