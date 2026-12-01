package com.oop.bank.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oop.bank.dto.AccountView;
import com.oop.bank.dto.RegisterRequest;
import com.oop.bank.dto.TransferRequest;
import com.oop.bank.dto.TransferView;
import com.oop.bank.exception.BankException;
import com.oop.bank.model.Account;
import com.oop.bank.model.CurrentAccount;
import com.oop.bank.model.SavingsAccount;
import com.oop.bank.model.Transfer;
import com.oop.bank.repository.AccountRepository;
import com.oop.bank.repository.TransferRepository;
import com.oop.bank.util.Money;

/**
 * All the banking rules live here (the "business logic").
 * The controller only handles HTTP; this class decides what is allowed.
 *
 * AGGREGATION ("has-a", parts live on their own): the service HAS a repository, a password
 * encoder and an audit log, but it does not create them. Spring creates them once and passes
 * them in through the constructor ("dependency injection"). They would exist without this class.
 */
@Service
public class BankService {

	/** Every new account gets this much play money so people can try transfers. */
	public static final BigDecimal WELCOME_BONUS = Money.of(1000);

	// "final" fields: must be set in the constructor and can never be changed afterwards.
	private final AccountRepository accounts;
	private final TransferRepository transfers;
	private final PasswordEncoder passwordEncoder;
	private final AuditLog auditLog;

	public BankService(AccountRepository accounts, TransferRepository transfers,
			PasswordEncoder passwordEncoder, AuditLog auditLog) {
		this.accounts = accounts;
		this.transfers = transfers;
		this.passwordEncoder = passwordEncoder;
		this.auditLog = auditLog;
	}

	/** Creates a new account with a hashed password and the welcome bonus. */
	@Transactional
	public AccountView register(RegisterRequest request) {
		String username = normalize(request.username());
		if (accounts.existsByUsername(username)) {
			throw new BankException("That username is already taken.");
		}
		// SECURITY: BCrypt adds a random "salt" and is deliberately slow,
		// so guessing passwords from a stolen hash takes a very long time.
		String hash = passwordEncoder.encode(request.password());
		String name = request.fullName().trim();

		// POLYMORPHISM / UPCASTING: the variable type is the parent (Account),
		// the object is a child (SavingsAccount or CurrentAccount).
		// switch expression (control structure) picks which class to create.
		Account account = switch (request.accountTypeOrDefault()) {
			case "CURRENT" -> new CurrentAccount(username, name, hash, WELCOME_BONUS);
			default -> new SavingsAccount(username, name, hash, WELCOME_BONUS);
		};
		return AccountView.from(accounts.save(account));
	}

	@Transactional(readOnly = true)
	public AccountView getAccount(String username) {
		return AccountView.from(accounts.findByUsername(username)
				.orElseThrow(() -> new BankException("No account found with username '" + username + "'.")));
	}

	@Transactional(readOnly = true)
	public List<TransferView> history(String username) {
		return transfers.findTop50ByFromUsernameOrToUsernameOrderByCreatedAtDesc(username, username)
				.stream()
				.map(TransferView::from)
				.toList();
	}

	/**
	 * Moves money from the logged-in user to another user.
	 *
	 * SECURITY: @Transactional = ALL OR NOTHING.
	 * Withdraw, deposit, history record and audit line succeed together. If anything throws an
	 * exception halfway, the database rolls everything back, so money is never "lost"
	 * (taken from A but not given to B).
	 *
	 * @param senderUsername comes from the login, NOT from the request body.
	 */
	@Transactional
	public AccountView transfer(String senderUsername, TransferRequest request) {
		String receiverUsername = normalize(request.toUsername());
		BigDecimal amount = request.amount().setScale(2); // validation already allowed max 2 decimals

		if (senderUsername.equals(receiverUsername)) {
			throw new BankException("You cannot send money to yourself.");
		}

		// SECURITY: LOCK BOTH ROWS (SELECT ... FOR UPDATE) IN A FIXED ORDER.
		// No other transfer can touch these accounts until we finish. Always locking in
		// alphabetical order prevents a "deadlock" (A->B waiting for B while B->A waits for A).
		boolean senderFirst = senderUsername.compareTo(receiverUsername) < 0;
		Account first = lockAccount(senderFirst ? senderUsername : receiverUsername);
		Account second = lockAccount(senderFirst ? receiverUsername : senderUsername);
		Account sender = senderFirst ? first : second;
		Account receiver = senderFirst ? second : first;

		// withdraw() checks limit + balance and throws if the rules are broken (encapsulation).
		// Which limit applies is decided at runtime by the real account type (dynamic dispatch).
		sender.withdraw(amount);
		receiver.deposit(amount);

		String note = request.note() == null ? null : request.note().trim();
		Transfer transfer = transfers.save(new Transfer(sender, receiver, amount, note));
		auditLog.record(transfer); // file handling: append one line to data/audit.log

		// No save() needed for the accounts: JPA notices the changed balances and
		// writes them when the transaction commits.
		return AccountView.from(sender);
	}

	private Account lockAccount(String username) {
		return accounts.findByUsernameForUpdate(username)
				.orElseThrow(() -> new BankException("No account found with username '" + username + "'."));
	}

	/** Usernames are stored in lowercase so "Alice" and "alice" are the same person. */
	private static String normalize(String username) {
		return username.trim().toLowerCase(Locale.ROOT);
	}
}
