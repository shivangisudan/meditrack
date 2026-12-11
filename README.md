# MediTrack - Clinic & Appointment Management System

A console application in plain Java that runs a small clinic: doctors, patients, appointments,
billing and reporting. It was built as the MediTrack core project for the Airtribe Backend
Engineering Launchpad (Java track).

No framework, no database, no build tool required. A JDK, `javac` and a terminal are enough.

## What it does

- Registers doctors and patients, with every field validated in one place.
- Books, confirms, completes and cancels appointments, and refuses double bookings.
- Bills a visit with three pricing rules (standard, insurance, senior citizen).
- Saves everything to CSV and to a Java serialization snapshot, and loads it back on start.
- Reports appointment load per doctor, average fee, revenue per specialisation and monthly counts.
- Recommends a specialisation from a symptom description and suggests free slots.
- Sends appointment notifications to registered observers and fires reminders on a background thread.

## Quick start

```bash
./build.sh                 # compiles everything into out/
./run.sh                   # interactive menu
./run.sh --demo            # scripted walkthrough, no typing needed
./run.sh --demo --save     # demo, then persist to ./data
./run.sh --loadData        # start from the data saved earlier
java -cp out com.airtribe.meditrack.test.TestRunner    # 40 manual tests
```

`./build.sh` needs `javac` on the PATH (JDK 11 or newer; developed and verified on JDK 17).
`--data-dir=<path>` points the persistence layer at another folder.

## Menu

```
1  List doctors                 7  Cancel appointment
2  List patients                8  Generate bill
3  Register patient             9  Analytics
4  Register doctor              10 AI doctor recommendation
5  Book appointment             11 Save all data
6  View appointments            0  Exit
```

## Package layout

```
com.airtribe.meditrack
├── Main.java                 entry point, the menu loop and the CLI switches
├── cli/                      CliOptions, ClinicApplication (wiring), ConsoleMenu (the menu actions)
├── constants/                Constants: tax rate, slot length, clinic hours, file paths, static config block
├── entity/                   MedicalEntity -> Person -> Doctor, Patient; Appointment, Bill, BillSummary, enums
├── interfaces/               Identifiable, Payable, Searchable<T>, Billable
├── exception/                InvalidDataException, AppointmentNotFoundException, SlotUnavailableException, ...
├── service/                  PatientService, DoctorService, AppointmentService, AnalyticsService, PersistenceService
│   ├── billing/              BillingStrategy + three implementations, BillFactory
│   └── notification/         AppointmentObserver, AppointmentNotifier, ConsoleAppointmentObserver, ReminderScheduler
├── util/                     Validator, DateUtil, CSVUtil, IdGenerator, DataStore<T>, AIHelper
└── test/                     TestRunner - the manual test suite
```

The brief names an `interface` sub-package. `interface` is a reserved word in Java, so the
package is called `interfaces` and holds the same four types.

## How the brief maps to the code

| Requirement | Where it lives |
| --- | --- |
| JDK setup with screenshots, JVM report | `docs/Setup_Instructions.md` (six terminal screenshots in `docs/screenshots/`), `docs/JVM_Report.md` |
| Package structure | `com.airtribe.meditrack.*`, see above |
| Access modifiers, static vs instance scope, static blocks | `Constants` (static block builds the runtime settings), `IdGenerator` (static counters) |
| Primitive types and casting | `Bill.round()` (a `long` from `Math.round` widened back to `double`), `DateUtil.slotNumber()` (an explicit `long` to `int` narrowing cast), and the `=== Java basics ===` block that `--demo` prints |
| Encapsulation | private fields everywhere, setters validate through `Validator` |
| Inheritance, `super`, `this`, constructor chaining | `MedicalEntity -> Person -> Doctor/Patient` |
| Overloading | `PatientService.searchPatient(id)`, `searchPatient(name, partial)`, `searchPatient(age)`; same idea on `DoctorService` |
| Overriding and dynamic dispatch | `Bill.getPayableAmount()` in `InsuranceBill`, `getSummary()` in each entity, `Billable.generateBill()` |
| Abstract class and interfaces with default methods | `MedicalEntity`, `Payable.amountWithTax`, `Searchable.searchAll`, `Billable` |
| Deep vs shallow copy | `Patient.clone()` and `Appointment.clone()` deep-copy the nested `Address`, `Doctor` and collections |
| Immutable class | `BillSummary`: final class, final fields, no setters, defensive copy of line items |
| Enums instead of strings | `Specialization`, `AppointmentStatus` (with allowed transitions) |
| CRUD for patients and doctors | `PatientService`, `DoctorService` |
| Appointments with status | `AppointmentService` + `AppointmentStatus` |
| Billing with tax and multiple strategies | `service/billing/*` |
| Search | overloaded searches plus `Searchable.search(Predicate<T>)` |
| Menu-driven console UI in `Main.java` | `Main.runMenu()` holds the menu loop and the choice switch; `ConsoleMenu` implements each action |
| ArrayList, HashMap, generic store | `DataStore<T>` is a `LinkedHashMap` so iteration keeps insertion order, `all()` returns an `ArrayList`, and the analytics counts are grouped into a plain `HashMap` before they are sorted |
| Bonus A: file I/O and persistence | `PersistenceService` + `CSVUtil`, loaded with `--loadData` |
| Bonus B: design patterns | Singleton (`IdGenerator` eager and lazy), Factory (`BillFactory`), Observer (`AppointmentNotifier`), Strategy (`BillingStrategy`) |
| Bonus C: AI feature | `AIHelper` - symptom rules and free-slot suggestions |
| Bonus D: streams and lambdas | `AnalyticsService` - grouping, averages, totals, sorted maps |
| Concurrency | `DataStore` synchronized methods, `AtomicInteger` ids, `TimerTask` reminders, a threaded test |
| Testing, JavaDoc, CLI usage | `TestRunner` (40 checks), a doc comment on every public type, field and method, `CliOptions.usage()` |

## Docs

| File | What it covers |
| --- | --- |
| `docs/Setup_Instructions.md` | Installing a JDK, building, running, the switches, common problems, with screenshots of each step |
| `docs/JVM_Report.md` | Class loader, runtime data areas, execution engine, JIT vs interpreter, write once run anywhere |
| `docs/ARCHITECTURE.md` | Package map, class hierarchy and the design patterns in use |
| `docs/screenshots/` | The terminal screenshots embedded in the setup instructions |

## JavaDoc

Every public type, field and method carries a doc comment, and the documentation builds with no
warnings:

```bash
javadoc -d docs/api $(find src/main/java -name '*.java')
```

`docs/api` is generated output and is not committed.

## Git workflow

The work was done on a branch and merged through a pull request, which is how the
assignment asks for it:

```bash
git checkout -b feature/meditrack-implementation
# ... commits ...
git push -u origin feature/meditrack-implementation
# pull request opened on GitHub, reviewed, merged into main
```

`main` carries the merged result. Commit messages are imperative and grouped by layer
(entity model, services and UI, tests, scaffold and docs).

## Persistence

`data/patients.csv`, `data/doctors.csv`, `data/appointments.csv` and `data/clinic.ser`.
CSV rows are written with try-with-resources and are quoted when a value contains a comma or a
quote. `--loadData` restores all three files; the snapshot is the serialization route.

## Tests

`TestRunner` prints one line per check and exits non-zero if anything fails:

```
Passed: 40
Failed: 0
```

It covers validation and exception chaining, enum transitions, inheritance and dynamic dispatch,
deep cloning, `BillSummary` immutability (including a reflection check that every field is final),
`equals`/`hashCode`, the generic store under concurrent writers, unique ids across four threads,
the full appointment lifecycle, slot conflicts, all billing strategies, observers, a real
`TimerTask` reminder, CSV and serialization round trips, stream analytics, date helpers and the
symptom rules.

## Notes

- Money is `double` with rounding to two decimals at every step; the exercise does not need `BigDecimal`.
- Patient names are letters only, so the validation rule is visible in the tests.
- The demo data is fictional.
