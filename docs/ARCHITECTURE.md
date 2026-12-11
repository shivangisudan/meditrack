# Architecture

## Class map

```
                       <<interface>>        <<interface>>          <<interface>>
                        Identifiable         Payable                Searchable<T>
                             ^                  ^                        ^
                             |                  |                        |
                     MedicalEntity (abstract, implements Comparable)    |
                       id, createdAt, getSummary()                      |
                             ^                                          |
                  +----------+-----------+                              |
                  |                      |                              |
              Person (abstract)     Appointment ---<<interface>> Billable
        name, age, gender, phone,      patient, doctor, slot,
        email, getRole()               status, notes, clone()
                  ^        ^                   |
                  |        |                   |  generateBill(strategy)
              Doctor    Patient ---clone()     v
        specialization,  address,        BillingStrategy
        fee, available   allergies,       - StandardBillingStrategy
                         history          - InsuranceBillingStrategy
                                          - SeniorCitizenBillingStrategy
                                                |
                                                v  builds
                                            BillFactory
                                                |
                          Bill (abstract) ------+--> ConsultationBill
                          base, tax, discount,      InsuranceBill
                          getPayableAmount()        DiscountedBill
                                 |
                                 v
                          BillSummary (immutable)
```

Services own stores; the console and the tests only talk to services.

```
Main -> CliOptions
     -> ClinicApplication
          PatientService   [DataStore<Patient>]
          DoctorService    [DataStore<Doctor>]
          AppointmentService [DataStore<Appointment>] -> AppointmentNotifier -> observers
                                                        -> BillingStrategy -> BillFactory
          AnalyticsService (stateless, streams over the collections it is given)
          PersistenceService (CSV + serialization)
          ReminderScheduler (Timer thread, TimerTask per reminder)
     -> ConsoleMenu (Main.runMenu holds the menu loop, ConsoleMenu the actions)
```

## Decisions worth explaining

**One entity root.** `MedicalEntity` carries the id, the creation time, the natural ordering and the
`equals`/`hashCode` contract, so a doctor and a patient compare consistently and both can sit in one
sorted list. `Person` adds the human fields and the role. `Doctor` and `Patient` add only what makes
them different. That keeps the inheritance chain shallow enough to read.

**Validation in one place.** `Validator` is the only code that decides what a valid name, age, phone
or fee is. Entities call it from constructors and setters, so an invalid `Doctor` cannot exist. The
price is that a bad CSV row fails at load time rather than silently producing a broken object, which
is the behaviour wanted for persisted data.

**Overloading versus overriding.** Overloading is used for searches that read differently at the call
site (`searchPatient("PAT-1001")`, `searchPatient("aarti", true)`, `searchPatient(34)`). Overriding
is used where the behaviour genuinely differs by type: `InsuranceBill` pays less than
`ConsultationBill`, and `Billable.generateBill` means "bill a visit" for an appointment and "bill a
walk-in consultation" for a doctor. Iterating a `List<Bill>` and calling `getPayableAmount()` is the
dynamic dispatch demonstration.

**Strategy plus Factory for billing.** The strategy answers "what does this visit cost under these
rules"; the factory answers "which bill object do I hand back". Keeping them apart means a new
pricing rule is a new strategy class, and a new bill shape is a new factory method, without either
side knowing about the other.

**Observer for notifications.** `AppointmentService` publishes an event after every state change and
knows nothing about the console or the reminder thread. The console observer prints, and a test
observer records events, without touching the service.

**Clone semantics.** `Patient.clone()` rebuilds the nested `Address` and copies both collections;
`Appointment.clone()` clones the patient and the doctor as well. A shallow copy would share the
address object, so renaming a city on the copy would change the original - the test suite asserts
that it does not.

**Immutability.** `BillSummary` is final, every field is final, the constructor is private, line items
are copied in and exposed through an unmodifiable list. `TestRunner` also asserts by reflection that
no field is non-final, so a later refactor cannot quietly break it.

**Thread safety.** `DataStore` methods are synchronized and return copies, so a reader never sees a
half-built map and never holds a lock while iterating. Ids come from `AtomicInteger` counters, which
is why four threads generating ids at once produce no duplicates. Reminders run on a daemon `Timer`
thread so the JVM can still exit normally.

**Persistence without a database.** CSV is the human-readable format and the Java serialization
snapshot is the exact-state format. Both are written to a temporary file and moved into place for
CSV, so an interrupted save does not leave a half-written file.

**Errors.** Unchecked exceptions with meaning: `InvalidDataException` (with the offending field name
and an optional cause), `AppointmentNotFoundException`, `PatientNotFoundException`,
`DoctorNotFoundException`, `SlotUnavailableException`, `PersistenceException`. The console catches
them at the menu boundary and prints the message instead of a stack trace.

## Group submission note

MediTrack is a group project (Airtribe group 33). This repository is the submission built by Shivangi
Sudan for the group; the platform records the submission against the whole group.
