package bank.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import bank.exceptions.BankFileException;

/**
 * Saves every bank action to a text file (transactions.txt), reads it back, and makes a backup.
 *
 * [Unit 4.7] FILE HANDLING
 *   CHARACTER streams (Reader / Writer): for text   -> save() and readAll()
 *   BYTE streams (InputStream / OutputStream): any file, byte by byte -> backup()
 */
public class FileManager {

    private final String fileName;

    public FileManager(String fileName) {
        this.fileName = fileName;
    }

    /** WRITE one line. "true" = append to the end instead of overwriting the file. */
    public void save(String line) {
        // try-with-resources: the file is closed automatically, even if an error happens
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            // [Unit 4.6] CHAINED EXCEPTION: our message + the original IOException as the cause
            throw new BankFileException("Could not save to " + fileName, e);
        }
    }

    /** READ every line, the old way, to show try / catch / finally and a nested try. */
    public List<String> readAll() {
        List<String> lines = new ArrayList<>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(fileName));
            String line;
            while ((line = reader.readLine()) != null) {   // readLine() returns null at the end
                lines.add(line);
            }
        } catch (FileNotFoundException e) {
            // [Unit 4.2] MULTIPLE CATCH: the more specific exception must come first
            System.out.println("  (no saved file yet)");
        } catch (IOException e) {
            throw new BankFileException("Could not read " + fileName, e);
        } finally {
            // [Unit 4.4] FINALLY: always runs, error or no error. The right place to close files.
            if (reader != null) {
                try {                                  // [Unit 4.3] NESTED TRY: close() can fail too
                    reader.close();
                } catch (IOException e) {
                    System.out.println("  Could not close the file");
                }
            }
        }
        return lines;
    }

    /** BYTE STREAM copy: reads one byte at a time. -1 means "end of file". */
    public void backup() {
        String backupName = fileName + ".bak";
        try (FileInputStream in = new FileInputStream(fileName);
             FileOutputStream out = new FileOutputStream(backupName)) {
            int b;
            int count = 0;
            while ((b = in.read()) != -1) {
                out.write(b);
                count++;
            }
            System.out.println("  Backup saved: " + backupName + " (" + count + " bytes)");
        } catch (IOException e) {
            throw new BankFileException("Backup failed", e);
        }
    }
}
