# HotelHub

## Requirements
- Java 21 or newer
- Eclipse IDE (Java Development Tools)

## Open in Eclipse
1. Extract the ZIP archive.
2. In Eclipse, choose **File → Import → Existing Projects into Workspace**.
3. Select the extracted `HotelHub` folder.
4. Confirm the project uses an installed JDK compatible with the project's compiler settings.
5. Let Eclipse rebuild the project.

## Run the application
Run `src/ui/Main.java` as a Java Application.

## Part C pattern justification

See [`docs/PART_C_PATTERN_JUSTIFICATION.md`](docs/PART_C_PATTERN_JUSTIFICATION.md) for the required problem, before/after design, and consequences of omitting each of the six design patterns.

## Run the acceptance scenarios
Run `src/ui/Main.java` with the program argument:

```text
--acceptance
```

The acceptance runner currently reports **24/24 passing scenarios**.

## Run all automated tests
From the project root:

```bash
./run-tests.sh
```

The script compiles the application and test sources using Java 21, then runs:
- 24 Appendix A acceptance scenarios.
- 62 additional edge-case, validation, payment/refund, lifecycle, housekeeping, command-history, reporting, and console scenarios.

The suite is deterministic and uses in-memory repositories and mock payment-provider SDKs. It does not enumerate every mathematically possible console input or replace external-service/infrastructure testing. The acceptance runner prints each scenario's expected result beside its actual result.

## Run only the application
```bash
mkdir -p bin
javac --release 21 -d bin $(find src -name '*.java')
java -cp bin ui.Main
```

The application uses in-memory repositories and mock payment-provider SDKs supplied in `com.thirdparty` for demonstration and acceptance testing. It does not connect to a live payment service.
