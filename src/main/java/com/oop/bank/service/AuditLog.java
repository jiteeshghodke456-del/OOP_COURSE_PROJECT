package com.oop.bank.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.oop.bank.exception.BankException;
import com.oop.bank.model.base.Auditable;

/**
 * Writes every transfer to a text file: data/audit.log
 * Real banks must keep an audit trail outside the main database.
 *
 * FILE HANDLING CONCEPTS SHOWN HERE
 *  - CHARACTER STREAMS (Reader / Writer): for text. FileWriter + BufferedWriter to write,
 *    FileReader + BufferedReader to read line by line.
 *  - BYTE STREAMS (InputStream / OutputStream): for any raw data (images, PDFs, ...).
 *    FileInputStream + FileOutputStream in backup().
 *
 * EXCEPTION CONCEPTS SHOWN HERE
 *  - try / catch / finally, a NESTED try inside finally, MULTIPLE catch clauses,
 *    CHAINED exceptions (IOException wrapped in BankException), and try-with-resources.
 */
@Component
public class AuditLog {

	private final Path file;

	public AuditLog(@Value("${bank.audit-file:data/audit.log}") String fileName) {
		this.file = Path.of(fileName).toAbsolutePath();
	}

	/**
	 * WRITE one line (character stream, "true" = append to the end of the file).
	 * synchronized = only one thread at a time may write, so lines never get mixed up.
	 *
	 * If writing fails we throw, and because this runs inside the @Transactional transfer,
	 * the whole transfer is rolled back. No audit record = no transfer.
	 */
	public synchronized void record(Auditable entry) {
		BufferedWriter writer = null;
		try {
			Files.createDirectories(file.getParent());
			writer = new BufferedWriter(new FileWriter(file.toFile(), StandardCharsets.UTF_8, true));
			writer.write(entry.auditRecord());
			writer.newLine();
		} catch (IOException e) {
			// CHAINED EXCEPTION: our message for the user + the original IOException as the cause
			throw new BankException("Could not write the audit log, so the transfer was cancelled.", e);
		} finally {
			// finally ALWAYS runs (after success OR after an exception) -> the right place to close files
			if (writer != null) {
				try { // NESTED try: close() itself can throw an IOException
					writer.close();
				} catch (IOException closeProblem) {
					System.err.println("Could not close audit log: " + closeProblem.getMessage());
				}
			}
		}
	}

	/**
	 * READ the last few lines (character stream).
	 * try-with-resources: the reader is closed automatically, so no finally block is needed.
	 */
	public List<String> lastLines(int count) {
		LinkedList<String> lines = new LinkedList<>();
		try (BufferedReader reader = new BufferedReader(new FileReader(file.toFile(), StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				lines.add(line);
				if (lines.size() > count) {
					lines.removeFirst();
				}
			}
		} catch (FileNotFoundException noFileYet) {
			// MULTIPLE CATCH: the more specific exception (FileNotFoundException is a child of IOException)
			// must come first. No file yet simply means no transfers yet.
			return List.of();
		} catch (IOException e) {
			throw new BankException("Could not read the audit log.", e);
		}
		return lines;
	}

	/**
	 * Copy the log to audit.log.bak using a BYTE stream (reads raw bytes, 4 KB at a time).
	 * The same code could copy a photo or a PDF, because it does not care about characters.
	 */
	public synchronized Path backup() {
		Path copy = file.resolveSibling(file.getFileName() + ".bak");
		try (FileInputStream in = new FileInputStream(file.toFile());
				FileOutputStream out = new FileOutputStream(copy.toFile())) {
			byte[] buffer = new byte[4096];
			int bytesRead;
			while ((bytesRead = in.read(buffer)) != -1) { // -1 means "end of file"
				out.write(buffer, 0, bytesRead);
			}
		} catch (IOException e) {
			throw new BankException("Could not back up the audit log.", e);
		}
		return copy;
	}
}
