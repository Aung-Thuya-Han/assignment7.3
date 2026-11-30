# Assignment 7.3 — JPA currency converter

This solution continues assignment 7.2. The interface and conversion formula stay familiar. JPA now reads and saves Currency objects in MariaDB.

## Run in IntelliJ

1. Keep the MariaDB database from assignment 7.1 running.
2. Open `pom.xml` and load/sync the Maven changes if IntelliJ asks.
3. Run `org.example.Main` with the green Run arrow.
4. Enter an amount, choose currencies, and click **Convert**.
5. Click **Add currency** to open the second window. Enter a three-letter code, a name, and the number of currency units equal to 1 EUR. Click **Save**.

### Database permission setup — completed

Assignment 7.1 gave `appuser` permission to read only. The student has now run the following command using the MariaDB administrator session:

```sql
GRANT INSERT ON currency_converter.CURRENCY TO 'appuser'@'localhost';
```

The same command is in `database-permission.sql`. It adds permission to insert into this table. It does not recreate the database. Administrator authentication was unavailable during initial preparation. The student subsequently applied the command successfully, and Codex verified the live INSERT grant. A live JPA insert, generated ID and readback passed; that test transaction was rolled back, leaving the original eight currency rows intact.

The settings are in `src/main/resources/META-INF/persistence.xml`: database `currency_converter`, port `3306`, user `appuser`, password `password` (the existing local lecture settings). The schema action is `none`, as required. Hibernate uses the existing table.

## Understand one step at a time

1. `Main` starts `CurrencyConverterView`.
2. The view creates the text fields, currency choices, buttons, and labels.
3. The controller asks `CurrencyDao.getAllCurrencies()` for the currencies.
4. The DAO obtains an EntityManager from `MariaDbJpaConnection`. An EntityManager is the JPA object that reads and saves entities.
5. JPA turns each table row into a `Currency` object. The view displays its `toString()` text in the currency choices.
6. **Convert** calls the controller. It checks the amount and asks the DAO for the two rates. It divides by the source rate to get euros, then multiplies by the target rate. For example, 100 EUR becomes 109.57 USD using the stored example rate 1.09570.
7. **Add currency** creates a second `Stage` (window). **Save** sends its three field values to `addCurrency()`.
8. The controller checks the values and rejects an existing currency code. It creates a new `Currency` object and passes it to `persist()`.
9. The DAO starts a transaction, persists the object, and commits. A transaction confirms the save as one operation. On failure it rolls back and reports the failure to the controller.
10. A successful save closes the second window. Code after `showAndWait()` reloads the choices, so the new currency appears in both lists.

## The small JPA additions

- `@Entity`: JPA can store objects of this class.
- `@Table(name = "CURRENCY")`: use the existing table with this exact name.
- `@Id`: the `id` field identifies a row.
- `@GeneratedValue`: MariaDB creates the ID automatically.
- `@Column(name = "units_per_euro")`: connect the Java field to the existing column.
- The empty constructor lets JPA create Currency objects. Annotations are on fields, so JPA reads/writes those fields directly.
- DAO query text uses Java entity/field names (`Currency`, `unitsPerEuro`), rather than SQL table/column names. This is called JPQL. `:abbreviation` is a query parameter. We query by abbreviation because this is what the existing controller supplies; it is not the table's primary key.
- `event -> controller.convert()` means “when this button is clicked, call convert.” It is the same event-handler form used in 7.2.
- `matches("[A-Z]{3}")` checks for exactly three letters from A to Z. The controller first changes the input to uppercase.
- `try`/`catch` lets the GUI display an error instead of closing the program when a database operation fails.

## Assignment criteria

| Item | Implementation and evidence |
|---|---|
| 1 — JPA connection and existing schema | Implemented; reads the existing eight rows. Schema action is `none`. |
| 2 — DAO retrieval method | `getAllCurrencies()` and `getExchangeRate()` use JPA. |
| 3 — GUI displays DAO data | Both currency choices use the returned Currency objects; conversion checked. |
| 4 — Separate add window | Implemented and checked with JavaFX controls. |
| 5 — Insert currency | Implemented; save and generated ID verified on a temporary MariaDB database. Live INSERT permission and JPA insert/readback also verified; test transaction rolled back. |
| 6 — Graceful errors | Input and duplicate checks; GUI permission-error handling checked. Failed saves leave the window open. |
| 7 — Extra: refreshed currency options | Both lists include the new saved currency after the add window closes; checked on the temporary database. |

## Verification on 30 November 2026

- Maven compile passed with Java 25.
- On a separate temporary MariaDB instance with the same 7.1 schema: JPA read, conversion, insertion, generated ID, close/reopen persistence, and refreshed list passed.
- JavaFX checks passed for conversion, invalid amount, empty currency fields, duplicate currency code, successful save, dialog closure, and new options in both lists.
- On the existing server: reads and conversion passed; an INSERT permission failure appeared in the add window, which remained open. The original eight rows remain unchanged.
- Follow-up: the student applied INSERT permission. Live JPA insertion, generated ID, readback and rollback passed. The original eight rows remain. Full commit-and-reopen and GUI save checks were performed on the temporary database.
- The temporary database was used only for checking. Submission and student understanding: **Not provided**.

## Sources and approach

This is a Codex-created solution based on the student's assignment 7.2 and the following course examples:

- [7.3 Basics of object-relational mapping](https://github.com/vesavvo/Object-Oriented-Programming/blob/main/7.3_Basics_of_object-relational_mapping.md): sections 7.3.3–7.3.8 for dependencies, configuration, entity, DAO, and connection; assignment Step 2 for the second Stage and `showAndWait()` refresh.
- [7.2 JDBC and DAO](https://github.com/vesavvo/Object-Oriented-Programming/blob/main/7.2_Database_usage_via_JDBC_driver.md): retain the package structure and read rates through the DAO.
- Local `demo_file/jpanewdemo`: inspected `Employee`, `EmployeeDao`, `MariaDbJpaConnection`, `CompanyApp`, and `pom.xml`. The entity and connection structure follow this demo. Its authorship was not independently established.
- The read-only teacher repository snapshot has introductory Module 1 examples only; it does not establish a JPA style. No later-topic teacher preference is claimed.

The lesson's project-structure image `images/structure_of_project.PNG` was inspected. External linked articles were not opened; they were not needed for this implementation. Source page/slide numbers: **Not provided**.

Small additions beyond the short lecture example: rollback and connection cleanup after a failed save, input validation, duplicate-code check, finite-number checks, and connection timeouts. They support the assignment's error-handling requirement. No framework beyond JavaFX/JPA/Hibernate is introduced.

Before submission, review the code and provide the required version-specific GitHub links for each source file. The permission setup and live transactional insertion check are complete. Full GUI save/commit was verified on the temporary database.
