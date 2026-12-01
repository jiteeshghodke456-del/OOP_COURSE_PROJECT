# SecureBank: who explains what

Our project splits into **4 parts**. Each person explains their own files to the teacher.
Every part has: the files you own, what to say (in plain words), what to show on screen, and questions the teacher may ask with short answers.

> **Before the viva, everyone:** read your files top to bottom (every file has comments), read your part of [VIVA_NOTES.md](VIVA_NOTES.md), and run the project once:
> ```
> ./mvnw test                                                    (runs the 12 security tests)
> java src/main/java/com/oop/bank/concepts/OopConceptsDemo.java  (syllabus tour)
> ./mvnw spring-boot:run   then open http://localhost:8080      (the app)
> ```

| Part | Person | Topic | Syllabus unit |
|---|---|---|---|
| 1 | Member 1: ____________ | Java basics, classes, encapsulation, money | Unit 1 |
| 2 | Member 2: ____________ | Inheritance & polymorphism (account types) | Unit 2 |
| 3 | Member 3: ____________ | Packages, interfaces, security & the API | Unit 3 |
| 4 | Member 4: ____________ | Transfers, exceptions, file handling, tests | Unit 4 |

**Order of presenting:** 1 → 2 → 3 → 4. Each part builds on the one before, the same way a request travels through the code.

---

## Part 1: Java basics, classes & encapsulation (Member 1)

**Your files**
- [`BankApplication.java`](src/main/java/com/oop/bank/BankApplication.java): `main()`, the starting point, plus a comment list of *why Java for fintech*
- [`util/Money.java`](src/main/java/com/oop/bank/util/Money.java): final class, static members, method overloading
- [`model/Account.java`](src/main/java/com/oop/bank/model/Account.java): **only the fields, constructor, `deposit()` / `withdraw()` and getters** (Member 2 covers the inheritance side of this file)
- [`concepts/OopConceptsDemo.java`](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java): **only `unit1Basics()`** and the `Customer` / `OldStyleResource` classes

**What to say**
1. *"Java code is compiled by `javac` into bytecode, and the JVM runs that bytecode on any OS. That's why Java is platform independent. JDK = tools to develop, JRE = what you need to run, JVM = the engine."* (comment at the top of `OopConceptsDemo.java`)
2. *"Banks use Java because it's memory safe (no pointers), strongly typed, and has exact decimal maths."* Then show this output line from the demo: `0.1 + 0.2 = 0.30000000000000004`. *"That's why we store money in `BigDecimal`, never `double`."* ([Account.java#L59](src/main/java/com/oop/bank/model/Account.java#L59))
3. **Encapsulation:** *"`balance` is `private` and there is no `setBalance()`. The only way to change money is `deposit()` or `withdraw()`, and both check the rules, so nobody can write `balance = 1000000`."* ([Account.java#L93](src/main/java/com/oop/bank/model/Account.java#L93))
4. **`this` + constructor:** `this.username = username;` separates the field from the parameter ([Account.java#L77](src/main/java/com/oop/bank/model/Account.java#L77)).
5. **Static + overloading:** *"`Money` is a `final` class with a private constructor, so it only has static methods. `Money.of(...)` exists three times with different parameters: that's method overloading, decided at compile time."* ([Money.java#L31-L43](src/main/java/com/oop/bank/util/Money.java#L31-L43))
6. **Data types, operators, if/switch/loops, static block, `finalize()`:** walk through `unit1Basics()` in the demo.

**Show on screen:** run `OopConceptsDemo` and point at the UNIT 1 output.

**Teacher may ask**
| Question | Answer |
|---|---|
| Why is `main` static? | The JVM calls it without creating an object. |
| Why not `double` for money? | It can't store 0.1 exactly, so rounding errors pile up. `BigDecimal` is exact. |
| Why compare BigDecimal with `compareTo` and not `equals`? | `equals` also compares scale, so `1.0` ≠ `1.00`. `compareTo` compares the value only. |
| Does Java have destructors? | No. The garbage collector frees memory. `finalize()` is deprecated; we use try-with-resources. |
| What is a static block? | Code that runs once when the class is loaded, before `main`. |

---

## Part 2: Inheritance & polymorphism (Member 2)

**Your files**
- [`model/base/BankEntity.java`](src/main/java/com/oop/bank/model/base/BankEntity.java): abstract parent of everything we save
- [`model/Account.java`](src/main/java/com/oop/bank/model/Account.java): **the abstract methods, `final withdraw()`, and `toString/equals/hashCode`**
- [`model/SavingsAccount.java`](src/main/java/com/oop/bank/model/SavingsAccount.java) and [`model/CurrentAccount.java`](src/main/java/com/oop/bank/model/CurrentAccount.java)
- [`model/Transfer.java`](src/main/java/com/oop/bank/model/Transfer.java)
- [`concepts/OopConceptsDemo.java`](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java): **only `unit2InheritanceAndPolymorphism()`** and the `Wallet`, `Branch`, `Locker`, `Teller` classes

**What to say**
1. **Class tree** (draw it on the board):
   ```
                BankEntity (abstract)
               /                     \
     Account (abstract)            Transfer          ← single inheritance
       /            \
   SavingsAccount  CurrentAccount                    ← hierarchical
   BankEntity → Account → SavingsAccount             ← multilevel
   ```
2. **Abstract class:** *"`Account` is abstract. You can't do `new Account()`. It declares `getTransferLimit()` without a body, and each child must override it: Savings returns ₹500, Current returns ₹10,000."* ([SavingsAccount.java#L40](src/main/java/com/oop/bank/model/SavingsAccount.java#L40))
3. **Runtime polymorphism / dynamic method dispatch:** *"Inside `withdraw()` we call `getTransferLimit()`. The variable type is just `Account`, but the JVM checks the real object at runtime and runs the Savings or Current version."* ([Account.java#L100](src/main/java/com/oop/bank/model/Account.java#L100))
4. **`final` method:** *"`withdraw()` is `final`, so a subclass can't override it and skip the balance check. That's a security use of `final`."* ([Account.java#L98](src/main/java/com/oop/bank/model/Account.java#L98))
5. **`super`:** `super(username, fullName, ...)` in each child constructor calls the parent constructor ([SavingsAccount.java#L36](src/main/java/com/oop/bank/model/SavingsAccount.java#L36)).
6. **Object class:** *"Every class extends `Object`. We override `toString()` (without the password hash!), and `equals()` + `hashCode()` together, because HashMap needs both."* ([Account.java#L129-L146](src/main/java/com/oop/bank/model/Account.java#L129-L146))
7. **Association / aggregation / composition:** a `Transfer` is associated with two accounts; in the demo, a `Branch` *has* customers (aggregation) and *owns* lockers (composition).

**Show on screen:** in the app, sign up with a **Savings** account and try to send ₹600. You get *"A savings account can send at most ₹500.00 per transfer."* Do the same with a **Current** account and it works. Same method, different behaviour = polymorphism.

**Teacher may ask**
| Question | Answer |
|---|---|
| Overloading vs overriding? | Overloading: same class, different parameters, compile time. Overriding: child class, same signature, runtime. |
| Why no multiple inheritance of classes? | Diamond problem: if two parents had the same method, which one should the child use? Interfaces solve this. |
| Can an abstract class have a constructor? | Yes. `Account` has one; it runs when a Savings/Current object is created. |
| Difference between `this` and `super`? | `this` = current object / same-class constructor. `super` = parent object / parent constructor. |
| Aggregation vs composition? | Aggregation: parts live on their own (customers). Composition: parts die with the whole (lockers). |

---

## Part 3: Packages, interfaces, security & the REST API (Member 3)

**Your files**
- The **package structure** (`model`, `model.base`, `service`, `repository`, `controller`, `dto`, `exception`, `util`, `config`)
- [`model/base/Identifiable.java`](src/main/java/com/oop/bank/model/base/Identifiable.java) and [`model/base/Auditable.java`](src/main/java/com/oop/bank/model/base/Auditable.java): interfaces
- [`config/SecurityConfig.java`](src/main/java/com/oop/bank/config/SecurityConfig.java): login, BCrypt, access rules, CORS
- [`service/AccountUserDetailsService.java`](src/main/java/com/oop/bank/service/AccountUserDetailsService.java): how a login is checked
- [`controller/BankController.java`](src/main/java/com/oop/bank/controller/BankController.java): the 5 URLs the website calls
- [`dto/`](src/main/java/com/oop/bank/dto) records and [`repository/`](src/main/java/com/oop/bank/repository) interfaces
- [`concepts/OopConceptsDemo.java`](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java): **only `unit3Interfaces()`** and the `Payable`, `NeedsOtp`, `FeeRule` interfaces

**What to say**
1. **Packages:** *"Each package groups related classes: `model` = data, `service` = rules, `controller` = web API. It avoids name clashes and controls access."*
2. **Access protection across packages:** *"`BankEntity` is in package `model.base`. Its constructor is `protected`, so `Account` in another package can call it through `super()`, but normal classes can't."* ([BankEntity.java#L36](src/main/java/com/oop/bank/model/base/BankEntity.java#L36))
3. **Constructor chaining across packages:** `new SavingsAccount(3 args)` → `this(4 args)` → `super(...)` in `Account` → `super()` in `BankEntity`.
4. **Interfaces + interface inheritance:** *"`Auditable extends Identifiable`, so `Transfer` must implement both `displayName()` and `auditLine()`. Auditable also has a `default` method, a `static` method and a constant."* ([Auditable.java#L13-L29](src/main/java/com/oop/bank/model/base/Auditable.java#L13-L29)) Types of interfaces (normal, functional with a lambda, marker) are in the demo.
5. **Spring Data repository = interface:** *"`AccountRepository` is just an interface, and Spring writes the class for us. User input is sent as a parameter, never glued into SQL, so SQL injection is impossible."* ([AccountRepository.java](src/main/java/com/oop/bank/repository/AccountRepository.java))
6. **Security config:** *"Every request passes through Spring Security first."* Then show: public URLs vs login-required URLs ([SecurityConfig.java#L47](src/main/java/com/oop/bank/config/SecurityConfig.java#L47)), BCrypt hashing ([#L39](src/main/java/com/oop/bank/config/SecurityConfig.java#L39)), stateless login ([#L58](src/main/java/com/oop/bank/config/SecurityConfig.java#L58)).
7. **The key security idea in the controller:** *"The sender of a transfer comes from `Principal`, the logged-in user checked by Spring, never from the JSON. So you can't send money from someone else's account. The original project had exactly this bug."* ([BankController.java#L68](src/main/java/com/oop/bank/controller/BankController.java#L68))
8. **Records as DTOs:** *"`AccountView` copies only safe fields, so the password hash can never leak to the browser. `TransferRequest` has `@DecimalMin("0.01")`, so negative amounts are rejected before our code runs."*

**Show on screen:** browser DevTools → Network tab → click Send. Show the `POST /api/transfer` request. The body has no "from" field and the response has no password hash.

**Teacher may ask**
| Question | Answer |
|---|---|
| Abstract class vs interface? | Abstract class: can have fields + a constructor, extend only one. Interface: only constants, implement many; a "can-do" contract. |
| What is a functional interface? | Exactly one abstract method, so it can be written as a lambda (`FeeRule`, `Runnable`). |
| What is a marker interface? | An empty interface used as a tag (`Serializable`, our `NeedsOtp`). |
| Which package is imported automatically? | `java.lang` (String, Math, System). |
| How are passwords stored? | Only as a BCrypt hash with a random salt. Even we can't read them. |
| What is a record? | A short immutable data class; Java writes the constructor, getters, `equals`, `hashCode`, `toString`. |

---

## Part 4: Transfers, exceptions, file handling & tests (Member 4)

**Your files**
- [`service/BankService.java`](src/main/java/com/oop/bank/service/BankService.java): register + **transfer** logic
- [`exception/BankException.java`](src/main/java/com/oop/bank/exception/BankException.java) and [`exception/InsufficientFundsException.java`](src/main/java/com/oop/bank/exception/InsufficientFundsException.java)
- [`service/AuditLog.java`](src/main/java/com/oop/bank/service/AuditLog.java): file handling (character + byte streams)
- [`controller/ErrorHandler.java`](src/main/java/com/oop/bank/controller/ErrorHandler.java): exceptions → clean JSON errors
- [`src/test/.../BankSecurityTests.java`](src/test/java/com/oop/bank/BankSecurityTests.java): 12 tests
- [`concepts/OopConceptsDemo.java`](src/main/java/com/oop/bank/concepts/OopConceptsDemo.java): **only `unit4ExceptionsAndFiles()`** and `InsufficientBalanceException` / `SimpleAccount`

**What to say**
1. **A transfer step by step** ([BankService.java#L99](src/main/java/com/oop/bank/service/BankService.java#L99)):
   lock both accounts in alphabetical order (no deadlock) → `sender.withdraw()` → `receiver.deposit()` → save the `Transfer` → write the audit line.
   *"`@Transactional` makes this all-or-nothing. If any step throws an exception, the database rolls everything back, so money is never taken from A without reaching B."*
2. **Row locks:** *"`SELECT … FOR UPDATE` makes a second transfer on the same account wait. Without it, two transfers could both read ₹1,000 and both spend it."* ([AccountRepository.java#L35](src/main/java/com/oop/bank/repository/AccountRepository.java#L35))
3. **Own exceptions:** *"`BankException extends RuntimeException`, and `InsufficientFundsException extends BankException`, so we have our own exception hierarchy that carries the balance and the requested amount."*
4. **Chained exception:** *"If writing the audit file fails, the `IOException` is wrapped inside a `BankException` with `new BankException(message, cause)`. The original error isn't lost, and the transfer is cancelled."*
5. **try / catch / finally / nested try:** `AuditLog.record()` closes the file in `finally`, with a nested `try` because `close()` can also throw ([AuditLog.java#L53-L72](src/main/java/com/oop/bank/service/AuditLog.java#L53-L72)). **Multiple catch:** `FileNotFoundException` comes before `IOException` in `lastLines()` ([#L89](src/main/java/com/oop/bank/service/AuditLog.java#L89)).
6. **File handling:** *"Character stream (`FileWriter`/`BufferedWriter`) appends each transfer to `data/audit.log`. `BufferedReader` reads it back. `backup()` copies it with a byte stream (`FileInputStream`/`FileOutputStream`), which works for any file, even images."*
7. **ErrorHandler:** *"Exceptions become short messages like `{"error":"Insufficient funds"}`. Stack traces stay on the server, because they would show attackers our libraries and table names."*
8. **Tests prove it:** the star test is `concurrentTransfersNeverCreateOrLoseMoney` ([BankSecurityTests.java#L184](src/test/java/com/oop/bank/BankSecurityTests.java#L184)). 40 threads each send ₹30 from an account holding ₹1,000. Exactly 33 succeed, ₹10 is left, and the total money stays ₹2,000.

**Show on screen:** run `./mvnw test` → *Tests run: 12, Failures: 0*. Then make a transfer in the app and open `data/audit.log` to show the new line.

**Teacher may ask**
| Question | Answer |
|---|---|
| Checked vs unchecked exception? | Checked (e.g. `IOException`) must be caught or declared with `throws`. Unchecked (`RuntimeException` and children) need not be. |
| `throw` vs `throws`? | `throw` actually throws an object; `throws` in the signature warns the method may throw. |
| When does `finally` not run? | Only if the JVM stops (`System.exit()`, crash). |
| `final` vs `finally` vs `finalize`? | Keyword (constant / no override / no inherit) vs block that always runs vs old GC method. |
| Byte stream vs character stream? | Bytes for any binary data (`InputStream`); characters for text (`Reader`/`Writer`). |
| What is try-with-resources? | `try (resource) {...}` closes the file automatically, so no `finally` is needed. |
| Why is `record()` `synchronized`? | So two threads never write to the file at the same time and mix up lines. |

---

## Common questions anyone may get

- **What does the project do?** Users sign up, get ₹1,000 of play money, and send money to each other by username, from any device.
- **Architecture?** Website on GitHub Pages (HTML/JS) → calls the Java Spring Boot server over HTTPS → H2 database + audit file.
- **What did you fix from the original code?** It didn't build; anyone could transfer from anyone's account; negative amounts were allowed; money was a `double`; double spending was possible; the database console was public. (Full list in the README.)
- **30-second pitch:** at the end of [VIVA_NOTES.md](VIVA_NOTES.md).
