# Bank Account & ATM Simulation Engine (Java 17+)

A core banking engine with an interactive ATM console. It models savings and
checking accounts with inheritance and polymorphism, guards every transaction
with custom checked exceptions, and records every event (including declined
attempts) in an append-only audit trail.

## Run

```bash
javac -d out src/*.java
java -cp out ATM            # interactive ATM console
java -cp out ATM --demo     # scripted walkthrough of every rule and exception
```

On shutdown the full audit trail is exported to `audit_log.csv`.

Demo cards (card number / PIN):

| Customer      | Card             | PIN  | Accounts             | Daily ATM limit |
|---------------|------------------|------|----------------------|-----------------|
| Alice Sharma  | 4000123412341234 | 2580 | SAV-1001, CHK-2001   | $1,000          |
| Bob Mehta     | 4000567856785678 | 1357 | CHK-2002, SAV-1002   | $500            |
| Carol D'Souza | 4000999988887777 | 8642 | SAV-1003             | $800            |

## Design

```
Account (abstract)                 BankingException (abstract, checked)
 ├── SavingsAccount                 ├── InsufficientFundsException
 └── CheckingAccount                ├── InvalidPINException
                                    ├── AccountLockedException
Customer ── owns ──> Account*       ├── InvalidAmountException
Bank     ── registry, transfers     ├── WithdrawalLimitExceededException
ATM      ── console UI + demo       ├── AccountNotFoundException
TransactionLog ── Transaction*      └── InvalidTransactionException
```

- **Template Method for integrity.** `Account.debit()` is `final`: it holds the account lock and
  runs validate → post → log → post-hook. Subclasses only supply `validateDebit()` and
  `onDebitPosted()`, so no account type can skip validation or logging.
- **Polymorphism.** `getAvailableFunds()`, `processMonthEnd()` and `describeTerms()` behave
  differently per subtype; `Bank.runMonthEnd()` just iterates over `Account`.
- **Exact money.** All amounts are `BigDecimal` at scale 2 with banker's rounding (HALF_EVEN).
  Inputs that are zero or negative, have more than 2 decimals, or are over $1,000,000 are rejected.

### Account rules

| | SavingsAccount | CheckingAccount |
|---|---|---|
| Interest | APR / 12 credited monthly | APR / 12 charged on a negative month-end balance |
| Floor | Cannot go below the minimum balance | Can go to −overdraft limit |
| Fees | — | Flat fee on every debit that leaves the balance negative; the fee must also fit inside the limit |
| Limits | N debits/month (withdrawals + outgoing transfers), reset at month-end | — |

### Security controls

- PINs are never stored: only a random 16-byte salt and SHA-256(salt + PIN), compared in constant time.
- The card locks after 3 consecutive failures; an operator can unlock it (and the unlock is logged).
- PIN policy: 4–6 digits; repeated (`1111`) and sequential (`1234`) PINs are rejected.
- PIN entry is masked when run in a real terminal.
- ATM controls: cash in multiples of $10, and a per-card daily limit. The daily limit is released if the account then declines.
- Transfers lock both accounts in a fixed order (no deadlock); if the debit is declined, nothing is credited.
- Card numbers are masked (`****1234`) in all output and logs.

### Audit trail

`Transaction` is an immutable record: id, timestamp, reference, type, amount, resulting balance,
status (`SUCCESS`/`DECLINED`) and note. `TransactionLog` is append-only and thread-safe, and it only
hands out read-only views. Declined attempts are logged with the reason.

The `--demo` run includes a stress test on a separate bank: 8 threads run 2,000 opposing
transfers, and the run checks that they finish without deadlock and that the total balance is unchanged.
