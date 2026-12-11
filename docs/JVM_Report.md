# JVM Report

This note explains what happens between `java -cp out com.airtribe.meditrack.Main` and the first
line of the MediTrack menu, and how the JVM keeps a long-running console session healthy.

## 1. Class loader

The JVM does not read `.class` files one at a time from the disk on every call. A class loader
finds the bytes, defines the class, links it and initialises it, and the result stays in memory for
the rest of the run.

Three loaders do the work in a normal Java SE install:

| Loader | Loads |
| --- | --- |
| Bootstrap loader (native, no Java object) | `java.lang.*`, `java.util.*` and the rest of the platform core from the JDK image |
| Platform loader | modules such as `java.sql`, `java.xml`, and other JDK modules outside the core |
| Application (system) loader | the class path, which here is `out/` with the compiled `com.airtribe.meditrack` classes |

Delegation works parent first: the application loader asks the platform loader, which asks the
bootstrap loader. A class is only defined by the first loader that can find it, which is why a
`com.airtribe.meditrack` class can never accidentally replace `java.lang.String`.

Loading a class happens in three steps:

1. **Loading** - the loader reads the bytes and creates the runtime class.
2. **Linking** - verification (bytecode obeys the JVM rules), preparation (static fields get their
   default values) and resolution (symbolic references such as `com.airtribe.meditrack.entity.Bill`
   are replaced with direct references).
3. **Initialisation** - the static initialisers run, exactly once, in a single thread.

MediTrack relies on that last step in two places:

- `Constants` builds its `RUNTIME_SETTINGS` map in a static block and wraps it with
  `Collections.unmodifiableMap`. The block runs the first time `Constants` is touched and never
  again, so the settings cannot be rebuilt halfway through a session.
- `IdGenerator` fills its `EnumMap` of `AtomicInteger` counters in a static block, so the counters
  exist before the first id is generated.

A class is initialised on first active use: creating an instance, reading or writing a static field,
or calling a static method. That is also why the lazy singleton in `IdGenerator` works - the holder
class `Holder` is only initialised when `lazy()` is first called, and the JVM guarantees the
initialisation happens once, even with several threads calling at the same time.

## 2. Runtime data areas

| Area | Shared? | What lives there in MediTrack |
| --- | --- | --- |
| Heap | Yes, all threads | Every object: `Doctor`, `Patient`, `Appointment`, the `LinkedHashMap` inside `DataStore`, the strings printed by the menu |
| Method area (metaspace in HotSpot) | Yes | Class metadata: field and method definitions, the bytecode of `AppointmentService.book`, the static `SYMPTOM_RULES` map of `AIHelper` |
| JVM stack | Per thread | One frame per active method call, each holding local variables and the operand stack. `ConsoleMenu.run()` sits at the bottom, `bookAppointment()` above it, `AppointmentService.book()` above that |
| PC register | Per thread | Address of the instruction the thread is executing right now |
| Native method stack | Per thread | Frames for native calls, for example the file system calls under `Files.newBufferedWriter` |

The stack is where a stack trace comes from. When `AppointmentService.book` throws a
`SlotUnavailableException`, the trace is the list of frames that were live at that moment: the
`TestRunner` check, `AppointmentService.book`, and the exception constructor.

Heap objects are created by `new` and collected when nothing reachable points at them. In a session
that registers patients, books appointments and prints reports, the short-lived objects (formatted
strings, stream pipeline objects, temporary `ArrayList` copies returned by `DataStore.all()`) die
young and are collected cheaply, while the entity objects stay reachable from the services for the
whole session.

Two details of this design matter for the heap:

- `DataStore` keeps its entities in a `LinkedHashMap`, so a store of ten thousand patients keeps
  those patients and their addresses alive. Removing a patient (`delete`) makes the whole graph
  eligible for collection.
- `DataStore.all()` returns a copy. Callers can sort it, stream it or throw it away without
  touching the map or holding the lock.

## 3. Execution engine

The execution engine runs bytecode. It has three parts worth naming:

1. **Interpreter** - reads and executes bytecode instruction by instruction. It starts immediately,
   which is why a small run like `--help` is fast without any warm-up.
2. **JIT compiler** - watches which methods run often and compiles the hot ones to native machine
   code (C1 for fast compilation, C2 for aggressive optimisation). The menu loop, `Validator`
   methods and `DateUtil.roundUpToSlot` become hot quickly in an interactive session and are
   compiled after a few thousand iterations.
3. **Garbage collector** - reclaims unreachable heap objects. HotSpot's default collector on a
   modern JDK (G1) is generational: young objects are collected often and cheaply, old objects
   rarely.

The JIT optimises on assumptions and deoptimises when they break. A typical case here: the
`Bill.getPayableAmount()` call inside `AnalyticsService.totalBilled` starts as a virtual call that
could hit `ConsultationBill`, `InsuranceBill` or `DiscountedBill`. Once the JIT sees only one type
at that call site it inlines that version, and if a different subtype shows up later it falls back
to the slower path. This is why the same source code can print different timings on different runs
without anything being wrong.

## 4. JIT compiler vs interpreter

| | Interpreter | JIT compiler |
| --- | --- | --- |
| Startup | Immediate, no warm-up | Needs profiling data first |
| Peak speed | Slow per instruction | Much faster, code is native and optimised |
| Memory | Almost none | Extra memory for compiled code and profiles |
| Behaviour | Executes exactly what is in the class file | May reorder, inline, fold constants, remove dead branches |

They are not alternatives; the JVM uses both. The interpreter runs code while the profiler decides
what deserves compiling, and falls back to interpretation when a compiled method is deoptimised.

For a console application the practical consequence is small: a session that runs for a minute is
fast either way. For a batch job that books a million appointments the JIT is what makes it
tolerable.

## 5. "Write once, run anywhere"

Source code compiles to bytecode, not to machine code. The class file contains a portable
instruction set, a constant pool and a description of the class, and it is the same file on Windows,
macOS and Linux. What changes per platform is the JVM implementation, which translates the same
bytecode into the local machine instructions and provides the platform-specific pieces: file
separators, character encodings, thread scheduling, native libraries.

MediTrack leans on that portability in a few concrete ways:

- `Paths.get(Constants.DATA_DIR)` and `Files.newBufferedWriter` work on every platform; no path
  separator is hard-coded.
- `CSVUtil` writes UTF-8 explicitly, so a name with non-ASCII characters reads back the same
  everywhere.
- `LocalDateTime` and `DateTimeFormatter` come from the platform library, so date formatting does
  not depend on the machine's locale settings.

The limits are worth knowing: bytecode portability does not make a program portable if it depends
on a native library, on a specific file system behaviour, or on a specific JDK version. This
project needs nothing beyond the standard library, which is why `build.sh` and `run.sh` work
unchanged on any machine with a JDK.
