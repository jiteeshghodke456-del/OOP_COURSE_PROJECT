# Java OOP viva notes (quick revision)

Format for each concept: **one-line definition**, then 💡 a memory hook, then a tiny code example.
Most examples come from this bank project, so you can point at the real code. 📍 = where to find it.

---

## UNIT 1: Introduction to Java & OOP

### What is OOP?
**Programming by modelling real-world things as objects that hold data (fields) and behaviour (methods).**
💡 Your bank account is an *object*: it **has** a balance (data) and **can** deposit/withdraw (behaviour).

### The 4 pillars of OOP: "A PIE"
| Pillar | One line | Bank example |
|---|---|---|
| **A**bstraction | Show *what* it does, hide *how* | You press "Send". You don't see the SQL and locking. |
| **P**olymorphism | One name, many forms | `withdraw()` applies a ₹500 limit for Savings, ₹10,000 for Current |
| **I**nheritance | Child class reuses the parent's code | `SavingsAccount extends Account` |
| **E**ncapsulation | Hide data, allow access only through methods | `balance` is private; no `setBalance()` |

**Benefits of OOP:** reusability (inheritance), security (encapsulation), easy maintenance (modular classes), flexibility (polymorphism).

### Features of Java (buzzwords)
| Feature | Meaning | 💡 Hook |
|---|---|---|
| **Platform independent** | Compiled to *bytecode*, runs on any JVM | "Write once, run anywhere": same `.class` file on Windows, Linux, Mac |
| **Object oriented** | Everything lives inside classes | |
| **Robust** | Strong type checking, exception handling, garbage collection | Hard to crash by accident |
| **Secure** | No pointers, bytecode verifier, sandbox, no manual memory access | No buffer-overflow hacks like in C |
| **Simple** | No pointers, no operator overloading, no multiple inheritance of classes | C++ minus the scary parts |
| **Multithreaded** | Many tasks at once | 40 transfers at the same time in our test |
| **Architecture neutral / portable** | `int` is always 4 bytes everywhere | |
| **High performance** | JIT compiler turns hot bytecode into machine code | |
| **Distributed** | Built-in networking (`java.net`) | |
| **Dynamic** | Loads classes at runtime when needed | |

### Why do banks use Java? (project question!)
Security (no pointers, memory safe), `BigDecimal` for exact money, strong typing, mature libraries (Spring Security), transactions, multithreading, runs for years on any server (LTS versions).
💡 `0.1 + 0.2` in `double` = `0.30000000000000004`. Use that line in the viva.

### JDK vs JRE vs JVM
| | What it is | 💡 Hook |
|---|---|---|
| **JVM** | Virtual machine that **runs** bytecode | The *engine* |
| **JRE** | JVM + standard libraries = what you need to **run** Java | The *car* (engine + body) |
| **JDK** | JRE + tools (`javac`, `jar`, debugger) to **develop** Java | The *car factory* |

`JDK ⊃ JRE ⊃ JVM`  ·  `Hello.java` → **javac** → `Hello.class` (bytecode) → **JVM** → output

### Java program structure
```java
package com.oop.bank;          // 1. package (optional)
import java.util.List;         // 2. imports
public class Hello {           // 3. class
    public static void main(String[] args) {   // 4. main method = entry point
        System.out.println("Hi");              // 5. statements
    }
}
```
**Why `public static void main`?** `public`: the JVM must be able to call it. `static`: it runs without creating an object. `void`: it returns nothing. `String[] args`: command-line arguments.

### Data types
**Primitive (8):** `byte`(1B) `short`(2) `int`(4) `long`(8) `float`(4) `double`(8) `char`(2, Unicode) `boolean`
💡 "**B**e **S**ure **I**n **L**ife, **F**ollow **D**reams, **C**hase **B**ig" = byte short int long float double char boolean
**Non-primitive / reference:** `String`, arrays, classes, interfaces (store an address of an object).

### Variables
| Type | Declared | Lives | Example |
|---|---|---|---|
| **Local** | inside a method | until the method ends | `int total = 0;` |
| **Instance** | in the class, no `static` | one copy per object | `private BigDecimal balance;` |
| **Static / class** | in the class, with `static` | one copy shared by all objects | `static int count;` |

### Operators
Arithmetic `+ - * / %` · Relational `== != > < >= <=` · Logical `&& || !` · Assignment `= += -=` · Unary `++ --` · Ternary `cond ? a : b` · Bitwise `& | ^ ~ << >>` · `instanceof`
💡 `17 % 5 = 2` (remainder). `++x` increments first, then uses; `x++` uses first, then increments.

### Control structures
- **if / else-if / else**: choose based on a condition
- **switch**: choose among many fixed values. Forget `break` and it **falls through** to the next case!
- **for**: when you know how many times · **for-each**: walk through an array or list
- **while**: checks first (may run 0 times) · **do-while**: runs **at least once**, checks after
- **break** exits the loop · **continue** skips to the next round

📍 `OopConceptsDemo.java`, `unit1Basics()`

### Class and object
**Class** = blueprint/template. **Object** = a real instance created from it with `new`.
💡 Class = *cookie cutter*, objects = *cookies*. `Account` is the cutter, Asha's and Ravi's accounts are cookies.
```java
Account a = new SavingsAccount("asha", "Asha", hash, Money.of(1000));
```

### Constructor
**A special method that initialises a new object. Same name as the class, no return type, runs automatically on `new`.**
- **Default constructor**: Java adds one with no arguments if you write none
- **Parameterised**: takes values `SavingsAccount(String username, ...)`
- **Overloaded constructors**: several constructors with different parameters
💡 A constructor is the *birth certificate* of an object.

### Destructor & `finalize()`
**Java has no destructor.** The **Garbage Collector (GC)** deletes objects nobody references.
`finalize()` was called by the GC before deleting an object. It's **deprecated** because there's no guarantee it ever runs.
Today: use **try-with-resources** / `close()`.
💡 GC = automatic cleaning staff. You can *ask* with `System.gc()`, but they come when they want.
📍 `OldStyleResource` in the demo

### Method overloading
**Same method name, different parameter list (number, type or order), in the same class.** Decided at **compile time**.
```java
Money.of("99.50");   Money.of(500);   Money.of(10, 50);
```
💡 One "pay" button, different ways: cash, card, UPI. Return type alone can NOT overload.

### `static` keyword
**Belongs to the class, not to objects. One shared copy.** Use it as `ClassName.member`.
- static variable: `Customer.count` (shared counter)
- static method: `Money.format(...)`; it can't use `this` or instance fields
- static block: runs **once** when the class is loaded, before `main`
💡 static = the *bank's notice board*: one board everyone reads, not one per customer.

### `this` keyword
**Refers to the current object.**
1. `this.name = name;`: separate the field from the parameter
2. `this(...)`: call another constructor of the same class (constructor chaining, must be the first line)
3. pass the current object: `list.add(this)`
💡 `this` = "**me**, the object running this code".

### Encapsulation
**Wrapping data and methods together and hiding the data (private) behind public methods.**
💡 ATM: you can't open the cash box, you can only use the buttons (methods), and they check your PIN and balance.
📍 `Account.java`: private `balance`, no setter, only `deposit()` / `withdraw()`.

### Access specifiers
| Modifier | Same class | Same package | Subclass (other pkg) | Everywhere |
|---|:-:|:-:|:-:|:-:|
| `private` | ✅ | ❌ | ❌ | ❌ |
| *default* (none) | ✅ | ✅ | ❌ | ❌ |
| `protected` | ✅ | ✅ | ✅ | ❌ |
| `public` | ✅ | ✅ | ✅ | ✅ |
💡 private = your diary · default = family (package) · protected = family + children who moved away · public = Instagram post

---

## UNIT 2: Inheritance & polymorphism

### Inheritance
**One class acquires the fields and methods of another using `extends`.** "IS-A" relationship.
💡 A `SavingsAccount` **is an** `Account`.
| Type | Shape | Project example |
|---|---|---|
| **Single** | A → B | `BankEntity → Transfer` |
| **Multilevel** | A → B → C | `BankEntity → Account → SavingsAccount` |
| **Hierarchical** | A → B, A → C | `Account → SavingsAccount`, `Account → CurrentAccount` |
| Multiple (classes) | B, C → A | ❌ **Not allowed** for classes (diamond problem). ✅ Allowed with interfaces. |
| Hybrid | mix | only through interfaces |

**Why no multiple inheritance?** If two parents had the same method, which one should the child use? (Diamond problem.)

### Method overriding
**A subclass gives its own body to a method it inherited, with the same name, parameters and return type.**
```java
@Override public BigDecimal getTransferLimit() { return Money.of(500); }
```
Rules: same signature · access can't be more restrictive · `static`, `final` and `private` methods can't be overridden.
💡 Dad says "drive at 60". The son *overrides*: "I drive at 40 (Savings limit)".

### Overloading vs overriding (asked every time!)
| | Overloading | Overriding |
|---|---|---|
| Where | same class | parent + child class |
| Parameters | **must differ** | **must be same** |
| Polymorphism | compile-time (static) | runtime (dynamic) |
| Decided by | compiler | JVM at runtime |
| Example | `Money.of(500)` / `Money.of("5")` | `SavingsAccount.getTransferLimit()` |

### Dynamic method dispatch = runtime polymorphism
**A parent-class reference points to a child object, and the overridden method of the REAL object is chosen at runtime.**
```java
Account acc = new CurrentAccount(...);   // upcasting
acc.getTransferLimit();                   // runs CurrentAccount's version → ₹10,000
```
💡 Same remote (`Account` reference), different TV (object). The TV decides what "power" does.
📍 `Account.withdraw()` calls `getTransferLimit()`

### Compile-time vs runtime polymorphism
- **Compile-time (static binding):** overloading. The compiler picks the method from the arguments.
- **Runtime (dynamic binding):** overriding. The JVM picks the method from the actual object.

### `super` keyword
**Refers to the parent class.**
1. `super(...)`: call the parent constructor (must be the first line)
2. `super.method()`: call the parent's version of an overridden method
3. `super.field`: access a parent field hidden by the child
💡 `this` = me, `super` = my parent.
📍 `SavingsAccount` constructor → `super(username, ...)`; `StudentWallet.monthlyInterest()` → `super.monthlyInterest() + 1`

### `final` keyword
| On | Means | Example |
|---|---|---|
| variable | constant, can't be reassigned | `static final BigDecimal ZERO` |
| method | **can't be overridden** | `public final void withdraw()`: no child can skip the balance check |
| class | **can't be extended** | `final class Money`, `String` |
💡 final = **"sealed with a padlock"**.

### final vs finally vs finalize (classic trick question)
`final` = keyword for constants / no override / no inheritance · `finally` = block that **always** runs after try/catch · `finalize()` = old GC cleanup method (deprecated)

### The Object class
**The root of every class. Every class extends `java.lang.Object` automatically.**
Important methods: `toString()`, `equals()`, `hashCode()`, `getClass()`, `clone()`, `finalize()`, `wait()/notify()`
Rule: **override `equals()` → also override `hashCode()`** (HashMap/HashSet depend on both).
📍 `Account.java` overrides all three.

### Abstract class
**A class declared `abstract` that cannot be instantiated. It can have abstract methods (no body) AND normal methods.**
```java
public abstract class Account { public abstract BigDecimal getTransferLimit(); }
```
💡 "Vehicle" is abstract: you never buy *a vehicle*, you buy a car or a bike.
Can have constructors? **Yes** (called by children through `super`).

### Association, aggregation, composition
| | Meaning | Strength | 💡 Example |
|---|---|---|---|
| **Association** | two classes *use/know* each other | weakest | Teller **serves** Customer |
| **Aggregation** | HAS-A, parts **can live alone** | weak has-a | Branch **has** Customers (customers exist without the branch) |
| **Composition** | PART-OF, parts **die with** the whole | strong has-a | Branch **owns** Lockers (no branch → no lockers) |
💡 Aggregation = *college and students* (students survive if the college shuts). Composition = *house and rooms* (rooms don't survive).
📍 `Branch`, `Locker`, `Teller` in the demo; `BankService` has repositories (aggregation)

---

## UNIT 3: Packages & interfaces

### Package
**A folder-like group of related classes and interfaces. Avoids name clashes and controls access.**
```java
package com.oop.bank.service;      // creating: first line of the file
import com.oop.bank.model.Account; // using: import one class
import java.util.*;                // import all classes of a package
```
💡 Package = *folder*, class = *file*. Two "Account" classes can exist in different packages.
**Built-in packages:** `java.lang` (String, Math, System; **auto-imported**) · `java.util` (List, ArrayList, Scanner, HashMap) · `java.io` (File, streams) · `java.net` (URL, Socket)

### Access protection with packages
`protected` members are visible to subclasses **even in another package**.
📍 `BankEntity` (package `model.base`) has a `protected` constructor called by `Account` (package `model`).

### Constructor chaining
**One constructor calling another, using `this(...)` (same class) or `super(...)` (parent class).** It must be the first statement.
```
new SavingsAccount(u, n, h)
  → this(u, n, h, ZERO)          same class
    → super(u, n, h, balance)    Account (same package)
      → super()                  BankEntity (different package: model.base)
```
💡 Like passing a form up the chain of office desks: each desk fills its own part.

### Interface
**A contract: a set of abstract methods a class promises to implement. Use `implements`.**
Fields are automatically `public static final`; methods are `public abstract` (unless default/static).
💡 Interface = *job description*. Class = *employee* who must do every task listed.

### Features of interfaces
- Can't create objects of an interface
- A class can **implement many** interfaces (multiple inheritance of type ✅)
- Since Java 8: **default** methods (with body) and **static** methods
- Since Java 9: **private** methods
📍 `Auditable`: abstract `auditLine()`, default `auditRecord()`, static `clean()`, constant `SEPARATOR`

### Types of interfaces
| Type | Meaning | Example |
|---|---|---|
| **Normal** | several abstract methods | `Payable` |
| **Functional** | **exactly one** abstract method, works with **lambdas** | `FeeRule fee = amt -> amt / 100;` (`Runnable`, `Comparator`) |
| **Marker** | **no methods at all**, just a tag | `NeedsOtp`, `Serializable`, `Cloneable` |

### Interface inheritance
**An interface can `extend` one or MORE interfaces.**
📍 `Auditable extends Identifiable`: a class implementing Auditable must write both methods.

### Abstract class vs interface
| | Abstract class | Interface |
|---|---|---|
| Methods | abstract + concrete | abstract + default + static |
| Variables | any | only `public static final` constants |
| Constructor | yes | no |
| Inheritance | `extends` **one** | `implements` **many** |
| Use when | classes share code ("is-a") | classes share a *capability* ("can-do") |
💡 Abstract class = *half-built house*. Interface = *building rules*.

---

## UNIT 4: Exception handling & file handling

### Exception
**An unwanted event at runtime that disturbs the normal flow of the program.**
💡 Exception = *flat tyre* during a trip: handle it (catch) and continue, or the trip stops.

### Exception hierarchy
```
Throwable
├── Error            (serious, don't catch: OutOfMemoryError, StackOverflowError)
└── Exception
    ├── IOException, SQLException ...      ← CHECKED
    └── RuntimeException                    ← UNCHECKED
        ├── ArithmeticException, NullPointerException
        ├── ArrayIndexOutOfBoundsException, NumberFormatException
        └── BankException → InsufficientFundsException   (ours!)
```
| Checked | Unchecked |
|---|---|
| checked at **compile time** | happen at **runtime** |
| **must** catch or declare with `throws` | handling is optional |
| `IOException`, `FileNotFoundException` | `ArithmeticException`, `NullPointerException` |
💡 Checked = the compiler is your *strict teacher*. Unchecked = *your own mistakes* (bugs).

### Uncaught exception
**An exception nobody catches. The JVM's default handler prints the stack trace and stops the thread.**
`int x = 10 / 0;` → `Exception in thread "main" java.lang.ArithmeticException: / by zero`

### try, catch, multiple catch
```java
try { risky code }
catch (NumberFormatException e) { ... }        // more specific first
catch (ArithmeticException | NullPointerException e) { ... }   // multi-catch (Java 7)
```
**Rule:** child exceptions before parent ones (`FileNotFoundException` before `IOException`), otherwise compile error.

### Nested try
**A try block inside another try block.** The inner one handles its own errors; anything it can't handle goes to the outer one.
📍 `AuditLog.record()`: a `try` inside `finally` to close the file

### throw vs throws
| `throw` | `throws` |
|---|---|
| actually **throws** one exception object | **declares** that a method *might* throw |
| inside the method body | in the method signature |
| `throw new InsufficientFundsException(...)` | `void withdraw(int a) throws InsufficientBalanceException` |
💡 `throws` = *warning sign* "may contain nuts". `throw` = actually *throwing* the nut.

### finally
**A block that ALWAYS runs after try/catch, whether there was an exception or not.** Used to close files and connections.
(Only skipped if the JVM dies, e.g. `System.exit()`.)
💡 finally = *switching off the lights* when you leave, whatever happened.

### Java built-in exceptions (examples)
`ArithmeticException` (÷0) · `NullPointerException` (using null) · `ArrayIndexOutOfBoundsException` · `NumberFormatException` (`"abc"` → int) · `ClassCastException` · `FileNotFoundException` · `IOException` · `InterruptedException`

### Creating your own exception
**Extend `Exception` (checked) or `RuntimeException` (unchecked).**
```java
public class InsufficientFundsException extends BankException {
    public InsufficientFundsException(BigDecimal bal, BigDecimal req) { super("Insufficient funds..."); }
}
```
💡 Custom exceptions make errors *speak business language*: "Insufficient funds" instead of "error 42".

### Chained exception
**Wrapping one exception inside another so the original cause isn't lost.** `new BankException("msg", cause)` → `getCause()`
📍 `AuditLog`: `IOException` wrapped in `BankException` → transfer cancelled
💡 Like a complaint passed to the manager *with the original receipt attached*.

### try-with-resources (Java 7)
**Resources declared in `try (...)` are closed automatically.** No `finally` needed.
```java
try (BufferedReader r = new BufferedReader(new FileReader("a.txt"))) { ... }
```

### File handling: streams
**Stream = a flow of data from a source to a destination.**
| | **Byte stream** | **Character stream** |
|---|---|---|
| Unit | 8-bit bytes | 16-bit Unicode chars |
| For | images, audio, PDF, any binary | text files |
| Base classes | `InputStream` / `OutputStream` | `Reader` / `Writer` |
| File classes | `FileInputStream` / `FileOutputStream` | `FileReader` / `FileWriter` |
| Buffered | `BufferedInputStream` | `BufferedReader` (`readLine()`) / `BufferedWriter` |
💡 Byte stream = *truck carrying any boxes*. Character stream = *postman carrying only letters (text)*.
📍 Writing: `AuditLog.record()` (FileWriter, append mode) · Reading: `AuditLog.lastLines()` (BufferedReader) · Byte copy: `AuditLog.backup()`
`read()` returns **-1 at end of file**. `new FileWriter(file, true)` = **append** instead of overwrite.

---

## Rapid-fire viva questions

| Question | Answer in one breath |
|---|---|
| What is runtime polymorphism? | Overridden method chosen at runtime from the real object, via a parent reference (dynamic method dispatch). |
| What is compile-time polymorphism? | Method overloading: the compiler picks the method from the arguments. |
| Can we override a static method? | No. That's *method hiding*. Static methods belong to the class. |
| Can we override a private/final method? | No. |
| Can a constructor be final/static/abstract? | No. |
| Can an abstract class have a constructor? | Yes, it runs when a child object is created. |
| Can we create an object of an abstract class / interface? | No (only of their concrete subclasses). |
| Why is `main` static? | So the JVM can call it without creating an object. |
| Is Java 100% object oriented? | No, because of the 8 primitive types and static members. |
| Why is String immutable / final? | Security (passwords, URLs), thread safety, string pool. |
| `==` vs `equals()`? | `==` compares references (same object?), `equals()` compares content. |
| Default value of int / boolean / object? | `0` / `false` / `null` (for fields, not local variables). |
| What is the JIT? | Just-In-Time compiler: turns frequently used bytecode into fast machine code. |
| What is bytecode? | Platform-independent instructions in a `.class` file, run by the JVM. |
| Can `finally` be skipped? | Only if the JVM stops (`System.exit()`, crash). |
| Can we have try without catch? | Yes, `try-finally` or try-with-resources. |
| What does `instanceof` do? | Checks if an object is of a given type: `acc instanceof SavingsAccount`. |
| What is upcasting / downcasting? | Child → parent reference (automatic) / parent → child (needs a cast and can throw `ClassCastException`). |
| Why BigDecimal for money? | `double` can't store 0.1 exactly; BigDecimal is exact decimal arithmetic. |
| What is a record? | A short immutable data class (Java 16): fields, constructor, getters, `equals/hashCode/toString` auto-generated. 📍 `dto/` |

## 30-second project pitch
> "SecureBank is a Spring Boot app where users sign up and transfer money. It uses an **abstract `Account`** class with **`SavingsAccount`** and **`CurrentAccount`** subclasses that **override** the transfer limit, so `withdraw()` uses **runtime polymorphism**. Balance is **encapsulated**: private, no setter, and `withdraw()` is **final** so no subclass can skip the check. Money is **BigDecimal**, transfers are **@Transactional** with **row locks** so they're all-or-nothing and can't double-spend, passwords are **BCrypt-hashed**, and every transfer is written to an **audit file** with character streams. A failed write throws a **custom chained exception** and rolls back the transfer. Twelve tests prove these claims, including 40 parallel transfers."
