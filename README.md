# SecureBank: why fintech runs on Java

A small OOP course project. People create an account, get **₹1,000 of play money**, and send money to each other by username.
The code is kept at student level, and every file has comments explaining **what each line does and why it matters for security**.

**Live website:** https://jiteeshghodke456-del.github.io/OOP_COURSE_PROJECT/  
**Java server:** https://secure-bank-api-xudh.onrender.com/api/health  
**Revision sheet for the viva:** [VIVA_NOTES.md](VIVA_NOTES.md)  
**Who explains which part:** [TEAM_PARTS.md](TEAM_PARTS.md)  
**Easy plain-Java version for explaining:** [student-version/](student-version/README.md)

```
 Browser (GitHub Pages)                    Java server (Spring Boot)
 docs/index.html, app.js   ── HTTPS ──►    /api/register  /api/me  /api/transfer  /api/history
                                               │
                                               ├── Spring Security  (login, BCrypt, access rules)
                                               ├── BankService      (rules, @Transactional, row locks)
                                               ├── H2 database      (accounts, transfers)
                                               └── data/audit.log   (file handling, audit trail)
```

> **Why two parts?** GitHub Pages can only host static files (HTML/CSS/JS). It cannot run Java.
> So the website lives on GitHub Pages and the Java server runs on a free host (Render).
> Until the server is deployed, the website runs in **Demo mode**: it works, but accounts are saved only in that one browser.

---

## Run it on your computer

You need **Java 17 or newer** (check with `java -version`). Maven is downloaded automatically by `mvnw`.

```powershell
./mvnw spring-boot:run
```

Open http://localhost:8080. The same website is served by the Java server, so it runs in **Live** mode.
Open a second browser (or a private window), create another account, and send money between them.

```powershell
./mvnw test
```

This runs 12 automated tests that **prove** the security claims, including one where 40 threads try to double-spend at the same time.

```powershell
java src/main/java/com/oop/bank/concepts/OopConceptsDemo.java
```

This runs the one-file tour of the whole syllabus (data types, loops, inheritance, interfaces, exceptions, files). No Maven needed.

---

## Deploy the Java server

So that friends on different phones and laptops can send money to each other:

1. Go to **https://render.com/deploy?repo=https://github.com/jiteeshghodke456-del/OOP_COURSE_PROJECT**, sign in with GitHub, and press **Apply**. Render reads [`render.yaml`](render.yaml) and builds the [`Dockerfile`](Dockerfile). It's free, no card needed.
2. When it shows a URL like `https://secure-bank-api-xxxx.onrender.com`, open `<that URL>/api/health`. You should see `{"status":"UP",...}`.
3. Put that URL in [`docs/config.js`](docs/config.js):
   ```js
   window.BANK_API_URL = "https://secure-bank-api-xxxx.onrender.com";
   ```
   Commit and push. The website now shows **● Live · Java server**.

Notes about the free plan: the server sleeps after 15 minutes without visitors, so the first visit can take about a minute (the website waits for it). Its disk is temporary, so accounts reset whenever Render redeploys. That's fine for a demo; a real bank would use PostgreSQL.

---

## Why Java for fintech (and where to see it in the code)

| Security idea | What could go wrong without it | Where |
|---|---|---|
| **BigDecimal for money** | `double` says `0.1 + 0.2 = 0.30000000000000004`, so small errors add up across millions of payments | [Account.java#L59](src/main/java/com/oop/bank/model/Account.java#L59), test `bigDecimalKeepsMoneyExact` |
| **Encapsulation**: no `setBalance()` | Any code could write `balance = 1000000` | [Account.java#L94-L110](src/main/java/com/oop/bank/model/Account.java#L94-L110) |
| **`final` method** | A subclass could override `withdraw()` and skip the balance check | [Account.java#L98](src/main/java/com/oop/bank/model/Account.java#L98) |
| **@Transactional** (all-or-nothing) | Money taken from A but never given to B if the server crashes halfway | [BankService.java#L99](src/main/java/com/oop/bank/service/BankService.java#L99) |
| **Row locks** (`SELECT … FOR UPDATE`) + `@Version` | Two transfers read the same balance and both spend it (double spend) | [AccountRepository.java#L37](src/main/java/com/oop/bank/repository/AccountRepository.java#L37), test `concurrentTransfersNeverCreateOrLoseMoney` |
| **BCrypt** password hashing | A leaked database reveals everyone's password | [SecurityConfig.java#L39](src/main/java/com/oop/bank/config/SecurityConfig.java#L39) |
| **Bean Validation** (`@Valid`, `@DecimalMin`) | Sending `-500` "pulls" money from the receiver | [TransferRequest.java](src/main/java/com/oop/bank/dto/TransferRequest.java) |
| **Sender comes from the login** | Anyone could send money *from* someone else's account | [BankController.java](src/main/java/com/oop/bank/controller/BankController.java), test `senderAlwaysComesFromLoginNotFromRequest` |
| **Spring Data parameters** | SQL injection (`' OR '1'='1`) | [AccountRepository.java](src/main/java/com/oop/bank/repository/AccountRepository.java) |
| **DTOs instead of entities** | `passwordHash` accidentally sent to the browser | [AccountView.java](src/main/java/com/oop/bank/dto/AccountView.java) |
| **Exceptions + clean error handler** | Stack traces reveal library versions and table names to attackers | [ErrorHandler.java](src/main/java/com/oop/bank/controller/ErrorHandler.java) |
| **Audit file** | Nobody can trace what happened after a dispute | [AuditLog.java](src/main/java/com/oop/bank/service/AuditLog.java) |
| **Memory safety, strong typing, JVM** | Buffer overflows (C/C++), type mix-ups at runtime | [BankApplication.java](src/main/java/com/oop/bank/BankApplication.java) |
| **textContent, not innerHTML** (website) | A note like `<img onerror=…>` would run as code (XSS) | [docs/app.js](docs/app.js) `renderHistory` |

---

## Syllabus → code map (for the viva)

Files under `concepts/` are in the demo: [OopConceptsDemo.java](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java). Everything else is in the real bank app.

### Unit 1: Java & OOP basics
| Topic | Where |
|---|---|
| OOP principles, features of Java | [BankApplication.java#L25](src/main/java/com/oop/bank/BankApplication.java#L25) (comment list) |
| Program structure, JVM / JRE / JDK | [OopConceptsDemo.java#L14-L25](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L14-L25) |
| Data types, variables | [demo#L54](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L54) |
| Operators | [demo#L67](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L67) |
| if / switch / loops | [demo#L76](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L76), switch expression in [BankService.java#L67](src/main/java/com/oop/bank/service/BankService.java#L67) |
| Class and object | `Customer` [demo#L260](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L260), `new SavingsAccount(...)` in [BankService.java#L67](src/main/java/com/oop/bank/service/BankService.java#L67) |
| Constructors | [Account.java#L75](src/main/java/com/oop/bank/model/Account.java#L75), [demo#L267](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L267) |
| Destructor / `finalize()` | [demo#L297](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L297) |
| Method overloading | `Money.of(...)` ×3 [Money.java#L31-L43](src/main/java/com/oop/bank/util/Money.java#L31-L43), `pay(...)` [demo#L277](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L277) |
| Static members, static block | [Money.java#L21](src/main/java/com/oop/bank/util/Money.java#L21), [demo#L35](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L35) |
| `this` keyword | [Account.java#L77](src/main/java/com/oop/bank/model/Account.java#L77), `this(...)` [SavingsAccount.java#L31](src/main/java/com/oop/bank/model/SavingsAccount.java#L31) |
| Encapsulation, access specifiers | [Account.java](src/main/java/com/oop/bank/model/Account.java) (private fields, no setters), [BankEntity.java](src/main/java/com/oop/bank/model/base/BankEntity.java) (private / protected / public) |

### Unit 2: Inheritance & polymorphism
| Topic | Where |
|---|---|
| Single inheritance | `Transfer extends BankEntity` [Transfer.java#L25](src/main/java/com/oop/bank/model/Transfer.java#L25) |
| Multilevel | `BankEntity → Account → SavingsAccount` |
| Hierarchical | `Account → SavingsAccount` and `Account → CurrentAccount` [CurrentAccount.java#L18](src/main/java/com/oop/bank/model/CurrentAccount.java#L18) |
| Method overriding | [SavingsAccount.java#L40](src/main/java/com/oop/bank/model/SavingsAccount.java#L40) |
| Dynamic method dispatch | [Account.java#L100](src/main/java/com/oop/bank/model/Account.java#L100), [demo#L137](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L137) |
| `super` keyword | `super(...)` [Account.java#L76](src/main/java/com/oop/bank/model/Account.java#L76), `super.method()` in `StudentWallet` [demo#L345](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L345) |
| `final` with inheritance | final method [Account.java#L98](src/main/java/com/oop/bank/model/Account.java#L98), final class [Money.java#L21](src/main/java/com/oop/bank/util/Money.java#L21), [demo#L362](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L362) |
| Object class (`toString`, `equals`, `hashCode`) | [Account.java#L129-L146](src/main/java/com/oop/bank/model/Account.java#L129-L146) |
| Compile-time vs runtime polymorphism | overloading in `Money`, overriding in `SavingsAccount` / `CurrentAccount` |
| Abstract class | [BankEntity.java#L26](src/main/java/com/oop/bank/model/base/BankEntity.java#L26), [Account.java#L41](src/main/java/com/oop/bank/model/Account.java#L41) |
| Association | `Transfer` ↔ two accounts, `Teller` [demo#L413](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L413) |
| Aggregation | `BankService` has repositories [BankService.java#L39](src/main/java/com/oop/bank/service/BankService.java#L39), `Branch` has customers [demo#L374](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L374) |
| Composition | `Branch` creates its `Locker`s [demo#L374](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L374) |

### Unit 3: Packages & interfaces
| Topic | Where |
|---|---|
| Packages | `com.oop.bank.model`, `.model.base`, `.service`, `.exception`, `.util`, `.controller`, … |
| Access protection across packages | `protected BankEntity()` is called from another package [BankEntity.java#L36](src/main/java/com/oop/bank/model/base/BankEntity.java#L36) |
| Importing, standard packages | `java.math`, `java.util`, `java.io`, `java.nio.file`, `java.time` imports at the top of each file |
| Constructor chaining (same package / across packages) | `SavingsAccount(3 args) → this(4 args) → super(...)` in `Account` → `super()` in `BankEntity` (another package) |
| Interfaces | [Identifiable.java](src/main/java/com/oop/bank/model/base/Identifiable.java) |
| Features: default, static, constants | [Auditable.java#L13-L29](src/main/java/com/oop/bank/model/base/Auditable.java#L13-L29) |
| Types: normal, functional, marker | [demo#L435-L448](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L435-L448) |
| Interface inheritance | `Auditable extends Identifiable` [Auditable.java#L13](src/main/java/com/oop/bank/model/base/Auditable.java#L13) |

### Unit 4: Exceptions & files
| Topic | Where |
|---|---|
| try / catch, multiple catch, built-in exceptions | [demo#L186](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L186), [AuditLog.java#L89](src/main/java/com/oop/bank/service/AuditLog.java#L89) |
| Nested try, `throw` | [AuditLog.java#L66](src/main/java/com/oop/bank/service/AuditLog.java#L66), [demo#L200](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L200), `throw` in [Account.java#L98-L110](src/main/java/com/oop/bank/model/Account.java#L98-L110) |
| `finally` | [AuditLog.java#L63](src/main/java/com/oop/bank/service/AuditLog.java#L63) |
| Own exception subclasses | [BankException.java](src/main/java/com/oop/bank/exception/BankException.java), [InsufficientFundsException.java](src/main/java/com/oop/bank/exception/InsufficientFundsException.java), checked one in [demo#L466](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L466) |
| Chained exceptions | [BankException.java#L22](src/main/java/com/oop/bank/exception/BankException.java#L22), used in [AuditLog.java](src/main/java/com/oop/bank/service/AuditLog.java) |
| Uncaught exceptions | [demo#L248](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L248), and the catch-all in [ErrorHandler.java](src/main/java/com/oop/bank/controller/ErrorHandler.java) |
| Character streams (write / read) | [AuditLog.java#L53](src/main/java/com/oop/bank/service/AuditLog.java#L53), [AuditLog.java#L79](src/main/java/com/oop/bank/service/AuditLog.java#L79), [demo#L216](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L216) |
| Byte streams | [AuditLog.java#L103](src/main/java/com/oop/bank/service/AuditLog.java#L103), [demo#L235](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java#L235) |

---

## What was fixed from the original project

The starting code (Spring Boot 2.1, 2019) had these problems:

1. **Did not build**: Spring Boot 2.1, old Lombok and Springfox don't work on current Java, and `mvnw` was broken (`.mvn/` folder missing). Now Spring Boot 3.5 on Java 17+, with a working Maven wrapper.
2. **Anyone could move anyone's money**: the transfer API took the customer number from the URL and never checked that the logged-in user owned the "from" account.
3. **Negative amounts accepted**: transferring `-500` took money *from* the receiver. A missing amount crashed the server.
4. **Money stored as `double`**, which causes rounding errors.
5. **Race condition**: the balance was checked *before* `synchronized`, without database locks, so two parallel transfers could overspend.
6. **H2 database console open to the public**, with frame protection disabled. Anyone could read or delete all data.
7. **Hard-coded admin login** `bankapp / changeit`, and any logged-in user could list, edit or delete **all** customers.
8. Wrong HTTP status (`302 Found`) for successful lookups. Dates were stored as time only (`TemporalType.TIME`), which lost the day.
9. `NullPointerException` when a customer had no address/contact, and deleting a customer left orphan accounts.
10. Hard to explain: 30 files of mappers and cross-reference tables. Now there are fewer, smaller classes with comments.

## Project structure

```
src/main/java/com/oop/bank/
  BankApplication.java        start here (list of "why Java" reasons)
  model/base/                 BankEntity (abstract), Identifiable + Auditable (interfaces)
  model/                      Account (abstract), SavingsAccount, CurrentAccount, Transfer
  repository/                 database access (Spring Data JPA)
  service/                    BankService (rules), AuditLog (files), AccountUserDetailsService (login)
  controller/                 REST API + error handler
  dto/                        records for requests/responses (+ validation)
  exception/                  BankException, InsufficientFundsException
  util/Money.java             final class, static + overloaded methods
  concepts/OopConceptsDemo.java   one-file syllabus tour
src/test/java/...             12 security tests
docs/                         the website (GitHub Pages)
```

Based on the MIT-licensed project by sbathina (see [LICENSE](LICENSE)).
