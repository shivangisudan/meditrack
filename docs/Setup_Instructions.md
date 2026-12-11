# Setup instructions

Everything below was run on the machine that built this project (Ubuntu, JDK 17 from Eclipse
Temurin). The output blocks are copied from the terminal, not retyped.

## 1. Install a JDK

A JDK is needed, not just a JRE, because the project is compiled from source. JDK 17 is what the
project was built and tested with; JDK 11 or newer also works.

**Ubuntu / Debian**

```bash
sudo apt update
sudo apt install -y openjdk-17-jdk
```

**macOS (Homebrew)**

```bash
brew install openjdk@17
```

**Windows**

Download the Temurin 17 MSI from <https://adoptium.net/temurin/releases/?version=17>, run it, and
leave "Set JAVA_HOME variable" and "Add to PATH" ticked.

**Any platform without a package manager**

```bash
curl -L -o jdk.tar.gz 'https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse'
tar xzf jdk.tar.gz
export PATH="$PWD/$(ls -d jdk-17*)/bin:$PATH"
```

That last route is the one used here.

## 2. Verify the install

```bash
javac -version
java -version
```

Actual output on this machine:

```
javac 17.0.21.1
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment Temurin-17.0.21.1+2 (build 17.0.21.1+2)
OpenJDK 64-Bit Server VM Temurin-17.0.21.1+2 (build 17.0.21.1+2, mixed mode, sharing)
```

If `javac` is not found but `java` is, only a JRE is installed: install the JDK package.

On Windows, `where javac` should print a path under the JDK folder, and `echo %JAVA_HOME%` should
print the JDK root.

## 3. Build the project

```bash
cd meditrack
./build.sh
```

`build.sh` compiles every source file under `src/main/java` into `out/`:

```
Build OK -> out/
```

The equivalent manual command, if you prefer to type it:

```bash
mkdir -p out
find src/main/java -name '*.java' > out/sources.txt
javac -Xlint:all -d out @out/sources.txt
```

Maven users can run `mvn package` instead; `pom.xml` points at the same source directory and sets
`com.airtribe.meditrack.Main` as the main class.

## 4. Run it

Interactive menu:

```bash
./run.sh
```

Scripted demo, which seeds four doctors and three patients and walks through booking, billing,
notifications, the symptom rules and the reports:

```bash
./run.sh --demo
```

First lines of the demo output on this machine:

```
Seeded demo data: 4 doctors, 3 patients, 2 appointments.
Tax rate: 0.18

=== MediTrack demo ===
Doctors (4):
  Dr. Neha Kapoor (DOC-1003) - General Medicine, fee 500.00, 4 yrs exp
  ...
```

Save what the session created, then start from it again:

```bash
./run.sh --demo --save          # writes data/*.csv and data/clinic.ser
./run.sh --loadData             # prints: Loaded 10 records from .../data
```

## 5. Run the tests

```bash
java -cp out com.airtribe.meditrack.test.TestRunner
```

Last lines:

```
Passed: 40
Failed: 0
```

The process exits with status 1 if any check fails, so it can be wired into a script.

## 6. Command-line switches

```
--loadData          load persisted data from the data directory on start
--demo              run the scripted demo instead of the interactive menu
--save              save all data when the session ends
--data-dir=<path>   data directory (default: data)
--help              show the usage text
```

## 7. Common problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| `javac: command not found` | JRE only, or the JDK `bin` folder is not on PATH | Install the JDK, add `<jdk>/bin` to PATH |
| `Could not find or load main class` | `out/` is missing or the class path is wrong | Run `./build.sh` first, then run from the project root |
| `PersistenceException: Could not read CSV file` | A CSV file was edited by hand and the header changed | Delete the file or restore the header, then reload |
| `InvalidDataException: Age must be between 1 and 120` | Input validation working as intended | Enter a realistic age |
| `SlotUnavailableException` | That doctor already has an appointment in the slot | Pick another slot or doctor |
