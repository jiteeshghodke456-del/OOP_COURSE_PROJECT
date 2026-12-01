package com.oop.bank.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oop.bank.model.Transfer;

/** Database access for the transfer history. Spring builds the query from the method name. */
public interface TransferRepository extends JpaRepository<Transfer, Long> {

	/** Last 50 transfers where this user either sent or received money, newest first. */
	List<Transfer> findTop50ByFromUsernameOrToUsernameOrderByCreatedAtDesc(String fromUsername, String toUsername);
}
