package com.oop.bank;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.oop.bank.dto.RegisterRequest;
import com.oop.bank.dto.TransferRequest;
import com.oop.bank.repository.AccountRepository;
import com.oop.bank.exception.BankException;
import com.oop.bank.exception.InsufficientFundsException;
import com.oop.bank.model.CurrentAccount;
import com.oop.bank.model.SavingsAccount;
import com.oop.bank.service.AuditLog;
import com.oop.bank.service.BankService;

/**
 * Automated tests that PROVE the security claims made in the comments.
 * Run with:  ./mvnw test
 */
@SpringBootTest(properties = { "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
		"bank.audit-file=target/test-audit.log" })
@AutoConfigureMockMvc
class BankSecurityTests {

	@Autowired BankService bank;
	@Autowired AccountRepository accounts;
	@Autowired MockMvc mvc;
	@Autowired AuditLog auditLog;

	/** Creates a user with a random name so tests do not clash with each other. */
	private String newUser() {
		return newUser("SAVINGS");
	}

	private String newUser(String accountType) {
		String name = "u" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
		bank.register(new RegisterRequest(name, "Test User", "password123", accountType));
		return name;
	}

	private BigDecimal balanceOf(String username) {
		return accounts.findByUsername(username).orElseThrow().getBalance();
	}

	@Test
	void passwordIsStoredAsBcryptHashNotPlainText() {
		String user = newUser();
		String hash = accounts.findByUsername(user).orElseThrow().getPasswordHash();
		assertThat(hash).isNotEqualTo("password123").startsWith("$2a$");
	}

	@Test
	void bigDecimalKeepsMoneyExact() {
		// With double: 0.1 + 0.2 = 0.30000000000000004
		assertThat(0.1 + 0.2).isNotEqualTo(0.3);

		String alice = newUser();
		String bob = newUser();
		bank.transfer(alice, new TransferRequest(bob, new BigDecimal("0.10"), null));
		bank.transfer(alice, new TransferRequest(bob, new BigDecimal("0.20"), null));
		assertThat(balanceOf(bob)).isEqualByComparingTo("1000.30");
		assertThat(balanceOf(alice)).isEqualByComparingTo("999.70");
	}

	@Test
	void cannotSendMoreThanBalanceAndNothingChanges() {
		String alice = newUser("CURRENT");
		String bob = newUser();
		assertThatThrownBy(() -> bank.transfer(alice, new TransferRequest(bob, new BigDecimal("5000.00"), null)))
				.isInstanceOf(InsufficientFundsException.class).hasMessageContaining("Insufficient");
		assertThat(balanceOf(alice)).isEqualByComparingTo("1000.00");
		assertThat(balanceOf(bob)).isEqualByComparingTo("1000.00");
	}

	/** Runtime polymorphism: the same withdraw() applies a different limit for each account class. */
	@Test
	void eachAccountTypeHasItsOwnTransferLimit() {
		String saver = newUser("SAVINGS");
		String business = newUser("CURRENT");
		String friend = newUser();
		assertThatThrownBy(() -> bank.transfer(saver, new TransferRequest(friend, new BigDecimal("600.00"), null)))
				.isInstanceOf(BankException.class).hasMessageContaining("at most");
		bank.transfer(business, new TransferRequest(friend, new BigDecimal("600.00"), null));
		assertThat(accounts.findByUsername(saver).orElseThrow()).isInstanceOf(SavingsAccount.class);
		assertThat(accounts.findByUsername(business).orElseThrow()).isInstanceOf(CurrentAccount.class);
		assertThat(balanceOf(friend)).isEqualByComparingTo("1600.00");
	}

	/** File handling: every transfer is appended to the audit file, and the byte-stream backup copies it. */
	@Test
	void transfersAreWrittenToTheAuditFile() throws Exception {
		String alice = newUser();
		String bob = newUser();
		bank.transfer(alice, new TransferRequest(bob, new BigDecimal("12.34"), "lunch"));
		List<String> lines = auditLog.lastLines(200);
		assertThat(lines).anyMatch(line -> line.contains(alice + " -> " + bob) && line.contains("lunch"));
		assertThat(Files.readAllLines(auditLog.backup())).containsAll(lines);
	}

	@Test
	void transferToUnknownUserIsRolledBack() {
		String alice = newUser();
		assertThatThrownBy(() -> bank.transfer(alice, new TransferRequest("nobody_here", BigDecimal.TEN, null)))
				.isInstanceOf(BankException.class);
		assertThat(balanceOf(alice)).isEqualByComparingTo("1000.00");
	}

	@Test
	void apiRequiresLogin() throws Exception {
		mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/me").with(httpBasic(newUser(), "wrong-password"))).andExpect(status().isUnauthorized());
	}

	@Test
	void loggedInUserSeesOwnBalance() throws Exception {
		String user = newUser();
		mvc.perform(get("/api/me").with(httpBasic(user, "password123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value(user))
				.andExpect(jsonPath("$.balance").value(1000.00))
				.andExpect(jsonPath("$.passwordHash").doesNotExist());
	}

	@Test
	void negativeAmountIsRejectedByValidation() throws Exception {
		String alice = newUser();
		String bob = newUser();
		mvc.perform(post("/api/transfer").with(httpBasic(alice, "password123"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"toUsername\":\"" + bob + "\",\"amount\":-500}"))
				.andExpect(status().isBadRequest());
		assertThat(balanceOf(bob)).isEqualByComparingTo("1000.00");
	}

	@Test
	void senderAlwaysComesFromLoginNotFromRequest() throws Exception {
		String alice = newUser();
		String mallory = newUser();
		// Mallory adds "fromUsername": alice to the JSON. The server ignores it and uses Mallory's login.
		mvc.perform(post("/api/transfer").with(httpBasic(mallory, "password123"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fromUsername\":\"" + alice + "\",\"toUsername\":\"" + alice + "\",\"amount\":100}"))
				.andExpect(status().isOk());
		assertThat(balanceOf(alice)).isEqualByComparingTo("1100.00");
		assertThat(balanceOf(mallory)).isEqualByComparingTo("900.00");
	}

	@Test
	void duplicateUsernameIsRejected() {
		String user = newUser();
		assertThatThrownBy(() -> bank.register(new RegisterRequest(user, "Copy", "password123")))
				.isInstanceOf(BankException.class);
	}

	/**
	 * THE DOUBLE-SPEND TEST.
	 * 40 threads try to send 30.00 from the same account (balance 1000.00) at the same time.
	 * Only 33 can succeed (33 x 30 = 990). Without row locking, many threads would read the
	 * same old balance and the account could go negative or money could appear from nowhere.
	 */
	@Test
	void concurrentTransfersNeverCreateOrLoseMoney() throws Exception {
		String alice = newUser();
		String bob = newUser();
		AtomicInteger succeeded = new AtomicInteger();

		ExecutorService pool = Executors.newFixedThreadPool(8);
		List<Future<?>> jobs = new ArrayList<>();
		for (int i = 0; i < 40; i++) {
			jobs.add(pool.submit(() -> {
				try {
					bank.transfer(alice, new TransferRequest(bob, new BigDecimal("30.00"), null));
					succeeded.incrementAndGet();
				} catch (BankException insufficientFunds) {
					// expected once the money runs out
				}
			}));
		}
		for (Future<?> job : jobs) {
			job.get();
		}
		pool.shutdown();

		assertThat(succeeded.get()).isEqualTo(33);
		assertThat(balanceOf(alice)).isEqualByComparingTo("10.00");
		assertThat(balanceOf(bob)).isEqualByComparingTo("1990.00");
		// Total money in the system is unchanged: 2000.00
		assertThat(balanceOf(alice).add(balanceOf(bob))).isEqualByComparingTo("2000.00");
	}
}
