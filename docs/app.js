// =====================================================================
//  SecureBank website (runs in the browser).
//
//  The REAL bank is the Java server (src/main/java). This file only shows
//  screens and calls the Java REST API. All the important checks
//  (passwords, balances, locking) happen on the server, because anything
//  running in a browser can be changed by the user with DevTools.
//
//  If no Java server is reachable (e.g. plain GitHub Pages), the page falls
//  back to "Demo mode", which stores accounts in this browser only.
// =====================================================================
"use strict";

const $ = (id) => document.getElementById(id);
const SOURCE = "https://github.com/jiteeshghodke456-del/OOP_COURSE_PROJECT/blob/main/";
const money = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR" });

let bank;   // the active backend: serverBank(...) or demoBank()
let me;     // the signed-in account { username, fullName, balance }

// ---------------------------------------------------------------------
//  Backend 1: the Java server
// ---------------------------------------------------------------------
function serverBank(baseUrl) {
  // The login is kept in sessionStorage: it disappears when the tab is closed.
  let authHeader = sessionStorage.getItem("bank-auth");

  async function call(path, { method = "GET", body, auth = authHeader } = {}) {
    const headers = {};
    if (body) headers["Content-Type"] = "application/json";
    if (auth) headers["Authorization"] = auth;
    const response = await fetch(baseUrl + path, {
      method,
      headers,
      body: body ? JSON.stringify(body) : undefined,
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(data.error || "Request failed (" + response.status + ")");
    return data;
  }

  // "Basic " + base64("username:password")  (TextEncoder handles non-English characters)
  function basic(username, password) {
    const bytes = new TextEncoder().encode(username + ":" + password);
    return "Basic " + btoa(String.fromCharCode(...bytes));
  }

  return {
    hasSession: () => Boolean(authHeader),
    async login(username, password) {
      const header = basic(username.trim().toLowerCase(), password);
      const account = await call("/api/me", { auth: header }); // throws if the password is wrong
      authHeader = header;
      sessionStorage.setItem("bank-auth", header);
      return account;
    },
    async register(fullName, username, password, accountType) {
      await call("/api/register", { method: "POST", body: { fullName, username, password, accountType }, auth: null });
      return this.login(username, password);
    },
    me: () => call("/api/me"),
    history: () => call("/api/history"),
    transfer: (toUsername, amount, note) =>
      call("/api/transfer", { method: "POST", body: { toUsername, amount, note } }),
    logout() {
      authHeader = null;
      sessionStorage.removeItem("bank-auth");
    },
  };
}

// ---------------------------------------------------------------------
//  Backend 2: Demo mode (only this browser, for GitHub Pages without a server)
//  It copies the Java rules so the demo behaves the same:
//   - money is stored as whole paise (integers), never as floating point
//   - passwords are hashed (PBKDF2) with a random salt
// ---------------------------------------------------------------------
function demoBank() {
  const KEY = "securebank-demo";
  const load = () => JSON.parse(localStorage.getItem(KEY) || '{"accounts":{},"transfers":[]}');
  const save = (db) => localStorage.setItem(KEY, JSON.stringify(db));
  let current = sessionStorage.getItem("demo-user");

  async function hash(password, saltHex) {
    if (!crypto.subtle) throw new Error("Open this page over https or localhost to use Demo mode.");
    const salt = new Uint8Array(saltHex.match(/../g).map((h) => parseInt(h, 16)));
    const key = await crypto.subtle.importKey("raw", new TextEncoder().encode(password), "PBKDF2", false, ["deriveBits"]);
    const bits = await crypto.subtle.deriveBits({ name: "PBKDF2", hash: "SHA-256", salt, iterations: 100000 }, key, 256);
    return [...new Uint8Array(bits)].map((b) => b.toString(16).padStart(2, "0")).join("");
  }
  // Same limits as SavingsAccount.java and CurrentAccount.java (in paise)
  const LIMITS = { SAVINGS: 50000, CURRENT: 1000000 };
  const view = (a) => ({ username: a.username, fullName: a.fullName, accountType: a.type,
    transferLimit: LIMITS[a.type] / 100, balance: a.paise / 100 });

  return {
    hasSession: () => Boolean(current),
    async login(username, password) {
      const account = load().accounts[username.trim().toLowerCase()];
      if (!account || (await hash(password, account.salt)) !== account.hash) {
        throw new Error("Wrong username or password.");
      }
      current = account.username;
      sessionStorage.setItem("demo-user", current);
      return view(account);
    },
    async register(fullName, username, password, accountType) {
      username = username.trim().toLowerCase();
      if (!/^[a-z0-9_]{3,20}$/.test(username)) throw new Error("Username: 3-20 characters, lowercase letters, numbers or _");
      if (password.length < 8) throw new Error("Password must be at least 8 characters.");
      const db = load();
      if (db.accounts[username]) throw new Error("That username is already taken.");
      const salt = [...crypto.getRandomValues(new Uint8Array(16))].map((b) => b.toString(16).padStart(2, "0")).join("");
      db.accounts[username] = { username, fullName: fullName.trim(), salt, hash: await hash(password, salt), paise: 100000,
        type: accountType === "CURRENT" ? "CURRENT" : "SAVINGS" };
      save(db);
      return this.login(username, password);
    },
    async me() {
      const account = load().accounts[current];
      if (!account) throw new Error("Please sign in again.");
      return view(account);
    },
    async history() {
      return load().transfers.filter((t) => t.from === current || t.to === current).slice(-50).reverse();
    },
    async transfer(toUsername, amountText, note) {
      const db = load();
      const to = toUsername.trim().toLowerCase();
      const paise = toPaise(amountText);
      if (to === current) throw new Error("You cannot send money to yourself.");
      if (!db.accounts[to]) throw new Error("No account found with username '" + to + "'.");
      const sender = db.accounts[current];
      const limit = LIMITS[sender.type || "SAVINGS"];
      if (paise > limit) throw new Error("A " + (sender.type || "SAVINGS").toLowerCase() + " account can send at most " + money.format(limit / 100) + " per transfer.");
      if (sender.paise < paise) throw new Error("Insufficient funds: you have " + money.format(sender.paise / 100) + ".");
      db.accounts[current].paise -= paise;
      db.accounts[to].paise += paise;
      db.transfers.push({ id: Date.now(), from: current, to, amount: paise / 100, note: note || null, time: new Date().toISOString() });
      save(db);
      return view(db.accounts[current]);
    },
    logout() {
      current = null;
      sessionStorage.removeItem("demo-user");
    },
  };
}

// "12.5" -> 1250 paise. Rejects negative numbers, letters and more than 2 decimals.
function toPaise(text) {
  const match = /^(\d{1,7})(?:\.(\d{1,2}))?$/.exec(String(text).trim());
  if (!match) throw new Error("Enter an amount like 250 or 99.50");
  const paise = Number(match[1]) * 100 + Number((match[2] || "").padEnd(2, "0"));
  if (paise < 1) throw new Error("Amount must be at least 0.01");
  return paise;
}

// ---------------------------------------------------------------------
//  Screens
// ---------------------------------------------------------------------
function showMessage(element, text, ok) {
  element.textContent = text;
  element.className = "message " + (ok ? "ok" : "err");
}

function showAuth() {
  $("auth-view").classList.remove("hidden");
  $("dashboard-view").classList.add("hidden");
}

async function showDashboard() {
  $("auth-view").classList.add("hidden");
  $("dashboard-view").classList.remove("hidden");
  await refresh();
}

async function refresh() {
  try {
    me = await bank.me();
    $("balance").textContent = money.format(me.balance);
    $("who").textContent = me.username;
    $("fullname").textContent = me.fullName;
    $("acct-type").textContent = me.accountType + " account · max " + money.format(me.transferLimit) + " per transfer";
    renderHistory(await bank.history());
  } catch (error) {
    bank.logout();
    showAuth();
    showMessage($("auth-message"), error.message, false);
  }
}

function renderHistory(items) {
  const list = $("history");
  list.replaceChildren();
  $("history-empty").classList.toggle("hidden", items.length > 0);

  for (const t of items) {
    const incoming = t.to === me.username;
    // SECURITY: we build elements with textContent, never innerHTML.
    // A note like <img src=x onerror=alert(1)> is shown as plain text instead of running (no XSS).
    const li = document.createElement("li");
    const left = document.createElement("div");
    const who = document.createElement("div");
    who.className = "who";
    who.textContent = incoming ? "From " + t.from : "To " + t.to;
    const meta = document.createElement("div");
    meta.className = "meta";
    meta.textContent = new Date(t.time).toLocaleString() + (t.note ? " · " + t.note : "");
    left.append(who, meta);
    const amount = document.createElement("div");
    amount.className = "amt " + (incoming ? "in" : "out");
    amount.textContent = (incoming ? "+ " : "− ") + money.format(t.amount);
    li.append(left, amount);
    list.append(li);
  }
}

function switchTab(register) {
  $("tab-login").classList.toggle("active", !register);
  $("tab-register").classList.toggle("active", register);
  $("tab-login").setAttribute("aria-selected", String(!register));
  $("tab-register").setAttribute("aria-selected", String(register));
  $("login-form").classList.toggle("hidden", register);
  $("register-form").classList.toggle("hidden", !register);
  $("auth-message").textContent = "";
}

// Disables the button while a request is running, so a double-click cannot send money twice.
async function busy(form, task) {
  const button = form.querySelector("button[type=submit]");
  button.disabled = true;
  try {
    await task();
  } finally {
    button.disabled = false;
  }
}

// ---------------------------------------------------------------------
//  Event handlers
// ---------------------------------------------------------------------
$("tab-login").onclick = () => switchTab(false);
$("tab-register").onclick = () => switchTab(true);

$("login-form").onsubmit = (event) => {
  event.preventDefault();
  const form = event.target;
  busy(form, async () => {
    try {
      await bank.login(form.username.value, form.password.value);
      form.reset();
      await showDashboard();
    } catch (error) {
      showMessage($("auth-message"), error.message + demoAccountHint(form.username.value), false);
    }
  });
};

// Accounts made earlier in Demo mode live only in this browser, not on the Java server.
function demoAccountHint(username) {
  if (!usingServer) return "";
  try {
    const demo = JSON.parse(localStorage.getItem("securebank-demo") || '{"accounts":{}}');
    if (demo.accounts[username.trim().toLowerCase()]) {
      return " (This account was created in Demo mode and only exists in this browser. Please create it again with \"Create account\".)";
    }
  } catch (ignored) {
    // no saved demo data
  }
  return "";
}

$("register-form").onsubmit = (event) => {
  event.preventDefault();
  const form = event.target;
  busy(form, async () => {
    try {
      await bank.register(form.fullName.value, form.username.value, form.password.value, form.accountType.value);
      form.reset();
      await showDashboard();
      showMessage($("transfer-message"), "Welcome! ₹1,000 has been added to your account.", true);
    } catch (error) {
      showMessage($("auth-message"), error.message, false);
    }
  });
};

$("transfer-form").onsubmit = (event) => {
  event.preventDefault();
  const form = event.target;
  busy(form, async () => {
    try {
      const to = form.toUsername.value.trim().toLowerCase();
      const amountText = form.amount.value.trim();
      toPaise(amountText); // quick check in the browser; the server checks again (never trust the client)
      if (!confirm("Send " + money.format(Number(amountText)) + " to " + to + "?")) return;
      await bank.transfer(to, amountText, form.note.value.trim());
      form.reset();
      showMessage($("transfer-message"), "Sent " + money.format(Number(amountText)) + " to " + to + ".", true);
      await refresh();
    } catch (error) {
      showMessage($("transfer-message"), error.message, false);
    }
  });
};

$("refresh-btn").onclick = refresh;
$("logout-btn").onclick = () => {
  bank.logout();
  me = null;
  showAuth();
};

// ---------------------------------------------------------------------
//  "Why Java" cards (each links to the file that shows the idea)
// ---------------------------------------------------------------------
const WHY_JAVA = [
  ["BigDecimal for money", "double says 0.1 + 0.2 = 0.30000000000000004. BigDecimal is exact to the paisa.", "src/main/java/com/oop/bank/model/Account.java"],
  ["Encapsulation", "Balance is private with no setter. Only deposit() and withdraw() can change it, and they check the rules.", "src/main/java/com/oop/bank/model/Account.java"],
  ["All-or-nothing transfers", "@Transactional: if any step fails, the whole transfer is rolled back. Money is never lost halfway.", "src/main/java/com/oop/bank/service/BankService.java"],
  ["No double spending", "Row locks (SELECT … FOR UPDATE) make parallel transfers wait in line. A test fires 40 at once to prove it.", "src/test/java/com/oop/bank/BankSecurityTests.java"],
  ["BCrypt passwords", "Passwords are salted and hashed slowly, so a leaked database doesn't reveal them.", "src/main/java/com/oop/bank/config/SecurityConfig.java"],
  ["Validated input", "@Valid annotations reject negative amounts, bad usernames and huge numbers before any code runs.", "src/main/java/com/oop/bank/dto/TransferRequest.java"],
  ["No SQL injection", "Spring Data sends user input as query parameters, never glued into SQL text.", "src/main/java/com/oop/bank/repository/AccountRepository.java"],
  ["Server decides who you are", "The sender is taken from the login, not from the request, so you can't spend someone else's money.", "src/main/java/com/oop/bank/controller/BankController.java"],
  ["OOP: inheritance + polymorphism", "Account is abstract. SavingsAccount and CurrentAccount override its limit, and Java picks the right one at runtime.", "src/main/java/com/oop/bank/model/Account.java"],
  ["Audit trail in a file", "Every transfer is appended to data/audit.log with Java character streams. No audit line, no transfer.", "src/main/java/com/oop/bank/service/AuditLog.java"],
  ["Memory safety + strong types", "No pointers, no buffer overflows, and the compiler catches type mistakes before the code runs.", "src/main/java/com/oop/bank/BankApplication.java"],
  ["Errors don't leak", "Exceptions become short JSON messages. Stack traces stay on the server.", "src/main/java/com/oop/bank/controller/ErrorHandler.java"],
];

for (const [title, text, file] of WHY_JAVA) {
  const a = document.createElement("a");
  a.className = "why-card";
  a.href = SOURCE + file;
  a.target = "_blank";
  a.rel = "noopener";
  const h3 = document.createElement("h3");
  h3.textContent = title;
  const p = document.createElement("p");
  p.textContent = text;
  const code = document.createElement("code");
  code.textContent = file.split("/").pop();
  a.append(h3, p, code);
  $("why-grid").append(a);
}

// ---------------------------------------------------------------------
//  Start: find the Java server, otherwise use Demo mode
// ---------------------------------------------------------------------
function serverAddress() {
  if (window.BANK_API_URL) return window.BANK_API_URL.replace(/\/+$/, "");
  if (location.hostname.endsWith("github.io") || location.protocol === "file:") return null;
  return ""; // same address as this page (when Spring Boot serves the site locally)
}

let usingServer = false;

// Asks the Java server "are you up?". Returns the health JSON, or null if it did not answer in time.
async function checkServer(address, seconds) {
  try {
    const response = await fetch(address + "/api/health", { cache: "no-store", signal: AbortSignal.timeout(seconds * 1000) });
    return response.ok ? await response.json() : null;
  } catch (error) {
    return null;
  }
}

async function start() {
  const pill = $("mode-pill");
  const banner = $("demo-banner");
  const address = serverAddress();

  if (address) {
    // A server address is configured: never fall back to Demo mode silently.
    // The free server sleeps when unused and can take about a minute to wake up, so we keep trying.
    let health = null;
    for (let attempt = 1; attempt <= 6 && !health; attempt++) {
      pill.textContent = attempt === 1 ? "Connecting to Java server…" : "Waking up Java server… (" + attempt + "/6)";
      health = await checkServer(address, 30);
    }
    if (!health) {
      pill.textContent = "Server offline";
      banner.textContent = "The Java server is not answering right now. It may still be starting up. ";
      const retry = document.createElement("button");
      retry.className = "btn ghost";
      retry.textContent = "Try again";
      retry.onclick = () => location.reload();
      banner.append(retry);
      banner.classList.remove("hidden");
      $("auth-view").classList.add("hidden"); // nothing to log in to until the server answers
      return;
    }
    bank = serverBank(address);
    usingServer = true;
    pill.textContent = "● Live · " + health.server + " server";
    pill.classList.add("live");
  } else if (address === "") {
    // Local run: the website is served by Spring Boot itself.
    const health = await checkServer(address, 10);
    if (health) {
      bank = serverBank(address);
      usingServer = true;
      pill.textContent = "● Live · " + health.server + " server";
      pill.classList.add("live");
    }
  }

  if (!bank) {
    bank = demoBank();
    pill.textContent = "Demo mode";
    pill.classList.add("demo");
    banner.classList.remove("hidden");
  }
  if (bank.hasSession()) await showDashboard();
  else showAuth();
}

start();
