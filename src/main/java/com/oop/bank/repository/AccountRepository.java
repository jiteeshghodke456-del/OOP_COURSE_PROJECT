package com.oop.bank.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.oop.bank.model.Account;

import jakarta.persistence.LockModeType;

/**
 * Database access for accounts.
 *
 * SECURITY IDEA: NO SQL INJECTION
 * We never glue user input into an SQL string like
 *     "SELECT * FROM account WHERE username = '" + name + "'"   // DANGEROUS
 * Spring Data writes the query for us and sends user input as a separate
 * parameter (:username), so input like  ' OR '1'='1  is treated as plain text.
 */
public interface AccountRepository extends JpaRepository<Account, Long> {

	Optional<Account> findByUsername(String username);

	boolean existsByUsername(String username);

	/**
	 * SECURITY IDEA: PESSIMISTIC LOCK (SELECT ... FOR UPDATE)
	 * While one transfer is using this row, any other transfer that wants the
	 * same account must WAIT until the first one finishes. This stops the
	 * "double spend" race where two transfers both see 100 and both spend it.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT a FROM Account a WHERE a.username = :username")
	Optional<Account> findByUsernameForUpdate(@Param("username") String username);
}
