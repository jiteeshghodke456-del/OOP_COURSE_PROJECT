# SecureBank: student version (easy to explain)

This is the **same bank idea** as the main project, written in **plain Java**:
- no Spring, no database, no website;
- 16 small files, about 800 lines in total, most of it comments;
- just `javac` and `java`.

People open accounts, get ₹1,000, and send money to each other from a text menu.

Every syllabus topic is marked in the code with a tag like `// [Unit 2.2] DYNAMIC METHOD DISPATCH`.
In VS Code press **Ctrl + Shift + F** and search `[Unit 2.2]` to jump straight to it.

## Run it

You only need Java (JDK 17 or newer). Open a terminal **in this folder**:

```
run.bat demo        (Windows: plays every case automatically, best for presenting)
run.bat             (Windows: interactive menu)
./run.sh demo       (Mac / Linux)
```

What `run.bat` does: `javac -d out <all .java files>` compiles to bytecode, then `java -cp out bank.Main` runs it on the JVM.

### What the demo prints (real output)

```
>> 1. Why banks use BigDecimal, not double
  double:     0.1 + 0.2 = 0.30000000000000004
  BigDecimal: 0.1 + 0.2 = 0.3

>> 3. Transfers: one works, the rest are stopped by the rules
  1001 -> 1002  Rs.300 : OK
  1001 -> 1002  Rs.1500 : REFUSED - STUDENT accounts can send at most Rs.1000
  1002 -> 1001  Rs.4000 : REFUSED - Not enough money: you have Rs.1300 but need Rs.4005
  1002 -> 1001  Rs.10 : REFUSED - Wrong PIN
  1002 -> 5555  Rs.10 : REFUSED - No account with number 5555
  1002 -> 1001  Rs.-50 : REFUSED - Amount must be more than zero
  1002 -> 1001  Rs.abc : REFUSED - 'abc' is not a number
```
(₹4,000 needs ₹4,005 because transfers above ₹2,000 pay a ₹5 fee.)

## The files

```
src/bank/
├── Main.java                  menu + demo (program structure, loops, switch, try/catch)
├── model/                     the objects
│   ├── Account.java           abstract parent: encapsulation, constructors, final withdraw()
│   ├── SavingsAccount.java    child: limit ₹5,000, 4% interest
│   ├── StudentAccount.java    grandchild: limit ₹1,000, 5% interest (final class)
│   ├── CurrentAccount.java    child: limit ₹50,000, KYC-verified
│   └── Transaction.java       one history line (immutable)
├── interfaces/                Printable, InterestBearing, FeeRule (lambda), KycVerified (marker)
├── service/Bank.java          keeps all accounts, does transfers
├── exceptions/                our own exceptions (checked, unchecked, chained)
└── util/FileManager.java      saves to transactions.txt (char stream), backup (byte stream)
```

## Who explains what (4 teammates)

| Person | Files to explain | Syllabus |
|---|---|---|
| **1** | `Main.java`, top half of `model/Account.java` (fields, constructors) | Unit 1: structure, JVM, data types, operators, loops, switch, class & object, constructors, static, `this`, overloading, encapsulation |
| **2** | `model/SavingsAccount.java`, `StudentAccount.java`, `CurrentAccount.java`, `Transaction.java`, bottom half of `Account.java` | Unit 2: inheritance types, overriding, dynamic dispatch, `super`, `final`, Object class, abstract class, association / aggregation / composition |
| **3** | `interfaces/` (4 files), `service/Bank.java`, the folder layout | Unit 3: packages, access protection, imports, constructor chaining, interfaces, their types, interface inheritance |
| **4** | `exceptions/` (4 files), `util/FileManager.java`, the `try/catch` blocks in `Main.java` | Unit 4: checked/unchecked, try/catch, multiple catch, nested try, `throw`/`throws`, `finally`, own and chained exceptions, byte and character streams |

**How to present your part:** run `run.bat demo`, point at the output line that shows your concept, then open the file at the line from the table below.

## Concept → exact line

### Unit 1: Java & OOP basics
| Concept | Where |
|---|---|
| Program structure (package → imports → class → main) | `Main.java` lines 1–40 |
| JVM / JRE / JDK | `Main.java` comment, line 18 |
| Data types and variables | `Main.java` 44 (boolean), 135 (double); `Account.java` 24–28 (instance variables) |
| Operators | `Main.java` 39 (`&&`), 144 (`++`); `Transaction.java` 32 (ternary `?:`); `Account.java` 78 (relational) |
| Control structures | `Main.java` 45 (do-while), 49 (switch), 113 (for-each), 144 (for); `Bank.java` 54 (switch) |
| Class and object | `Account.java` (class); `Bank.java` 55–62 (`new` objects) |
| Constructors | `Account.java` 33–46 |
| Destructor / finalize | `Account.java` 127–129 (explained: Java has none, GC instead) |
| Method overloading | `Account.java` 57–66 (two `deposit`); `Bank.java` 47–51 (two `openAccount`); `Account.java` 39 (two constructors) |
| Static members | `Account.java` 20–21 (counter), 96 (static method); `Main.java` 27 (field), 30–33 (static block) |
| `this` keyword | `Account.java` 36 (`this(...)`), 42–45 (`this.field`) |
| Encapsulation, access specifiers | `Account.java` 23–28 (`private`), 40 (`protected`), 92–96 (public getters, no `setBalance`) |

### Unit 2: Inheritance & polymorphism
| Concept | Where |
|---|---|
| Single / hierarchical inheritance | `SavingsAccount.java` 13, `CurrentAccount.java` 13 (both extend `Account`) |
| Multilevel inheritance | `StudentAccount.java` 11 (`Account → SavingsAccount → StudentAccount`) |
| Method overriding | `SavingsAccount.java` 22–31; `StudentAccount.java` 17–31 |
| Dynamic method dispatch | `Account.java` 73–76; `Bank.java` 100–108 (one loop, each account prints its own type) |
| `super` keyword | `SavingsAccount.java` 17–19 (`super(...)`); `StudentAccount.java` 27–30 (`super.method()`) |
| `final` with inheritance | `Account.java` 68–70 (final method); `StudentAccount.java` 11, `Transaction.java` 14 (final classes) |
| Object class | `Account.java` 104–125 (`toString`, `equals`, `hashCode`) |
| Compile-time vs runtime polymorphism | overloading (Unit 1 rows above) vs dispatch (row above) |
| Abstract class | `Account.java` 14, 18, 48–50 |
| Association | `Transaction.java` 12, 20 (remembers another account's number) |
| Aggregation | `Bank.java` 30–35 (bank has accounts and a FileManager made outside) |
| Composition | `Account.java` 30–31 (account creates and owns its history list) |

### Unit 3: Packages & interfaces
| Concept | Where |
|---|---|
| Packages (creating and using) | first line of every file; folders `model`, `service`, `interfaces`, `exceptions`, `util` |
| Access protection | `Account.java` 40 (`protected` constructor used by subclasses) |
| Importing, standard packages | `Account.java` 3–9 (`java.math`, `java.util`); `FileManager.java` 3–12 (`java.io`); `Transaction.java` 3–5 (`java.time`) |
| Constructor chaining | `Account.java` 34–37 (`this(...)`) → `SavingsAccount.java` 17–19 (`super(...)`) |
| Interfaces | `interfaces/Printable.java`; `Account.java` 18 (`implements`) |
| Features of interfaces (default, static, constant) | `Printable.java` 14–24 |
| Types: normal, functional, marker | `Printable.java` (normal), `FeeRule.java` + lambda in `Bank.java` 37–40 (functional), `KycVerified.java` (marker), checked in `Bank.java` 118 |
| Interface inheritance | `InterestBearing.java` 11 (`extends Printable`) |

### Unit 4: Exceptions & files
| Concept | Where |
|---|---|
| Checked vs unchecked | `InsufficientBalanceException.java` (extends `Exception`) vs `InvalidAmountException.java` (extends `RuntimeException`) |
| try / catch, multiple catch | `Main.java` 48–68; `FileManager.java` 53–57 (child exception first) |
| Nested try | `FileManager.java` 61–65 |
| `throw` / `throws` | `Account.java` 69–71 (`throws`), 79 (`throw`) |
| `finally` | `FileManager.java` 58–67; `Main.java` 66 |
| Built-in exceptions | `NumberFormatException` in `Main.java` 62; `SecurityException` in `Bank.java` 88 |
| Own exception subclasses | the 4 files in `exceptions/` |
| Chained exceptions | `BankFileException.java`; used in `FileManager.java` 38 |
| Uncaught exceptions | none can escape the menu: every action in `Main.java` is inside try/catch |
| Writing a file (character stream) | `FileManager.java` 32–41 (`FileWriter`, append) |
| Reading a file (character stream) | `FileManager.java` 44–69 (`BufferedReader.readLine()`) |
| Byte stream | `FileManager.java` 72–86 (`FileInputStream` / `FileOutputStream`, `-1` = end of file) |

## Student version vs main project

| | Student version (this folder) | Main project (`src/main/java`) |
|---|---|---|
| Runs as | console program | website + cloud server |
| Data kept | in memory + `transactions.txt` | database |
| Login | 4-digit PIN | username + BCrypt-hashed password |
| Libraries | none (only Java) | Spring Boot, Spring Security, JPA |
| Same ideas | abstract Account, overriding, final `withdraw()`, BigDecimal, custom exceptions, file streams | ← the same, plus transactions and row locks |

Explain this folder first; mention the main project as "the same design, made into a real web bank".
