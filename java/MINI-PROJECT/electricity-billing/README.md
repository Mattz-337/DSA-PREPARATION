# Electricity Billing and Usage Analytics

Group 10 console-based Java project. Requires JDK 17 or later. Open a terminal in the extracted project folder. The project uses the Java standard library and stores its records as CSV.

## Compile and run

macOS or Linux:

```sh
mkdir -p out
find src -name '*.java' > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
java -cp out app.Main
```

Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -d out $sources
java -cp out app.Main
```

In an IDE, open the project folder, set the project SDK to JDK 17 or later, mark `src` as the Java source root, and run `src/app/Main.java`. Use the project folder as the working directory so the relative paths in the demo resolve.

By default, the program stores data in `data/`. Pass a directory as the first program argument to use a different dataset, for example `java -cp out app.Main demo-data`.

## How the modules work

1. **Consumer and connection registration.** Menu options 1 and 2 use `ConsumerRegistry`. When a consumer is registered, `ConnectionType` creates the correct `Connection` subclass. The registry enforces unique consumer IDs and writes the account to `consumers.csv`.
2. **Meter reading entry.** Options 3 and 4 use `MeterService`, the implementation of `Meterable`. It keeps readings in a `HashMap` keyed by consumer ID. The first reading establishes a baseline. Later readings must have later dates and cumulative values at least as high as the previous value. An invalid CSV row cancels the entire import. The service sorts imported rows by consumer and date before validation and writes accepted readings to `readings.csv`.
3. **Slab-based bill generation and payment.** Options 5, 6, and 9 use `BillingService`. It gets the month's usage from `Meterable`, asks the account's connection to calculate its charge, and stores the `Bill` in an `ArrayList` and in `bills.csv`. `Tariff<T extends Connection>` splits usage across slabs and adds the fixed charge. One full payment can be recorded per bill. A payment after the due date is saved with a late-payment notice.
4. **Usage and defaulter reports.** Options 7 and 8 use `ReportService`. A `TreeSet` sorts usage from highest to lowest and breaks ties by consumer ID. A lambda filters by the usage threshold. A stream sums the amounts paid during the selected month. The defaulter report lists bills that were overdue and unpaid on the report date and saves them as CSV.

## Billing rules

- Usage for a reading interval is assigned to the month of the later reading. A new bill requires at least one interval ending in the billing month.
- A bill can be issued on or after the month's last day and is due 15 days after issue. After a bill is created, that consumer's usage for the billed month is closed to further readings.
- Revenue is the sum of payments received in the chosen calendar month. Tariff values are illustrative and use unspecified currency units.

| Connection | Fixed charge | Progressive rates per unit |
|---|---:|---|
| Domestic | 50.00 | First 100 at 1.50, next 100 at 2.50, next 300 at 4.00, remainder at 6.00 |
| Commercial | 150.00 | First 100 at 3.00, next 400 at 5.00, remainder at 7.00 |
| Industrial | 500.00 | First 500 at 4.00, next 500 at 6.00, remainder at 8.00 |

## Demo and screenshots

After compiling, run the demo with a fresh data directory. From macOS or Linux:

```sh
java -cp out app.Main demo-data < examples/demo-input.txt
```

From Windows PowerShell:

```powershell
Get-Content examples/demo-input.txt | java -cp out app.Main demo-data
```

The demo registers three consumers, imports readings, tries an invalid reading, generates three October 2026 bills, records a late payment, and runs the usage and defaulter reports. Expected bill amounts are **325.00** for D001, **700.00** for C001, and **7,100.00** for I001. The November revenue is **325.00** and two accounts are still overdue on 2026-11-20. Use a new directory name for each clean demo run.

For interactive screenshots, run `java -cp out app.Main demo-data` to reopen the demo records. Choose option 2 to list accounts, option 7 with month `2026-10` and threshold `150` for ranked usage, or option 9 with month `2026-10` for the bill list. Open the generated CSVs in `demo-data/exports/` for the file-output screenshots.

The reading import expects UTF-8 CSV with the header `consumer_id,date,meter_value`. Dates use `YYYY-MM-DD` and meter values are cumulative whole units. CSV fields containing commas or double quotes use standard CSV quoting. Fields are single-line.

## Source files

| File | What it does |
|---|---|
| `src/app/Main.java` | Loads saved data and starts the console application. |
| `src/app/ConsoleMenu.java` | Handles menu choices, prompts, and console output. |
| `src/consumer/Consumer.java` | Stores an account identifier, name, and connection. |
| `src/consumer/ConsumerRegistry.java` | Registers accounts, finds consumers, and saves account data. |
| `src/consumer/Connection.java` | Defines the common connection and tariff operations. |
| `src/consumer/ConnectionType.java` | Selects and creates a connection subclass. |
| `src/consumer/DomesticConnection.java` | Supplies domestic tariff slabs and the fixed charge. |
| `src/consumer/CommercialConnection.java` | Supplies commercial tariff slabs and the fixed charge. |
| `src/consumer/IndustrialConnection.java` | Supplies industrial tariff slabs and the fixed charge. |
| `src/consumer/Meterable.java` | Defines the methods to record readings and get monthly usage. |
| `src/consumer/MeterReading.java` | Stores a cumulative reading and calculates a reading difference. |
| `src/consumer/MeterService.java` | Validates, imports, saves, and summarizes readings. |
| `src/consumer/InvalidReadingException.java` | Represents an invalid meter reading. |
| `src/consumer/ConsumerNotFoundException.java` | Represents a missing consumer ID. |
| `src/billing/Tariff.java` | Implements the generic progressive slab calculation. |
| `src/billing/Bill.java` | Stores charges, issue and due dates, and the payment date. |
| `src/billing/Payable.java` | Defines payment status, payment recording, and due-date checks. |
| `src/billing/PaymentOverdueException.java` | Supplies the late-payment notice. |
| `src/billing/BillingService.java` | Generates bills, records payments, and saves and exports bills. |
| `src/report/ReportService.java` | Produces usage rankings, monthly revenue, and defaulter exports. |
| `src/storage/CsvStore.java` | Reads and writes UTF-8 CSV, using atomic replacement for saved files. |
