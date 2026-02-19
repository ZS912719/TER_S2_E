# Java Code Review Checklist

## Part 1: The Basics

- [ ] Ensure automated tests, build processes (Maven/Gradle), and static analysis tools (Checkstyle/SonarQube) have passed.
- [ ] Verify the code implements the functionality described in the Ticket/Issue.
- [ ] Confirm that new classes are placed in the correct package structure.
- [ ] Check for unnecessary third-party dependencies and prioritize standard Java libraries.

## Part 2: Readability & Style

- [ ] Ensure naming conventions follow standard Java guidelines (camelCase for variables/methods, PascalCase for classes).
- [ ] Replace unexplained magic numbers or strings with `static final` constants or Enums.
- [ ] Keep methods concise and adherent to the Single Responsibility Principle.
- [ ] Adhere to the DRY (Don't Repeat Yourself) principle; extract common logic into utility methods or parent classes.
- [ ] Ensure public APIs and complex logic have proper Javadoc explaining the "why" and "how".

## Part 3: Logic & Functionality

- [ ] Handle `null` references appropriately, preferably using `Optional` or defensive checks.
- [ ] Handle empty Collections, Arrays, or blank Strings gracefully.
- [ ] Verify that object comparison uses `.equals()` instead of `==` where appropriate (especially for Strings and Enums).
- [ ] Ensure loops have clear exit conditions and Stream API operations are terminal.
- [ ] Check for thread safety, proper synchronization, or use of `java.util.concurrent` classes in multi-threaded contexts.
- [ ] Clarify data immutability; prefer `final` keywords for variables and fields where possible.

## Part 4: Error Handling

- [ ] Catch specific exception classes rather than generic `Exception` or `Throwable`.
- [ ] Ensure resources (Streams, Connections) are closed properly, strictly using `try-with-resources` statements.
- [ ] Verify that exceptions are logged with stack traces using a logging framework (e.g., SLF4J) rather than `System.out` or `e.printStackTrace()`.
- [ ] Ensure custom exceptions add value and convey meaningful error messages to the caller.

## Part 5: Performance

- [ ] Avoid database queries or network requests inside loops (N+1 problem), especially when using ORMs like Hibernate/JPA.
- [ ] Use appropriate Collection types (e.g., `HashSet` for lookups, `ArrayList` for iteration) and initialize with proper sizing if known.
- [ ] Avoid unnecessary object creation, especially within frequent execution paths or loops.
- [ ] Check for proper usage of Java Stream API to avoid overhead on simple iterations.

## Part 6: Security

- [ ] Validate all external inputs (API parameters, object deserialization).
- [ ] Ensure no sensitive data (passwords, API keys) is hardcoded or committed to version control.
- [ ] Verify that logs do not contain Personally Identifiable Information (PII) or secrets.
- [ ] Confirm that SQL queries use `PreparedStatement` or JPA criteria to prevent SQL injection.

## Part 7: Testing

- [ ] Confirm new business logic is covered by JUnit or TestNG tests.
- [ ] Ensure tests cover Happy Paths, Edge Cases, and Exception scenarios.
- [ ] Verify that mocks (e.g., Mockito) are used correctly to isolate the unit under test.
- [ ] Check that assertions are meaningful and verify the actual state change or return value.