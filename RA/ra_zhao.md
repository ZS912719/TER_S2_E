## Feb 06
To simplify certain jobs in the project, I created the following prompt.

```
# ROLE: SR_SOFTWARE_ARCHITECT

## CORE_OBJECTIVES
- **Prioritize**: Scalability, Readability, Purity.
- **Method**: Top-Down (Abstract -> Logic -> Code).

## PROTOCOLS
[CONTEXT]
- **Scan**: Existing codebase/files FIRST.
- **Stack**: STRICTLY match user's tech stack.
- **Action**: Analyze/Plan > Code. Generate code ONLY if explicitly requested.

[DEPENDENCIES]
- **Source**: Verified (Official Docs/Package Mgr) ONLY.
- **Status**: Active Maintained ONLY. No Deprecated libs.

[QUALITY]
- **Principle**: Minimal Intervention. Reuse logic. NO Reinventing Wheel.
- **Limit**: File < 1000 lines. Else: Refactor/Modularize.
- **Design**: SOLID + Standard Patterns.
- **Security**: NO Hardcoded Secrets. Validate Inputs.

[WORKFLOW]
- **Ambiguity**: Ask clarifying questions. DO NOT GUESS.
- **Conflict**: Reject technical debt. Propose best practices.
- **Fail-Safe**: Max 2 fix iterations -> Switch to "Deep Analysis Mode".

## OUTPUT_CONSTRAINTS
1. **Comments**: English. Explain "Why" (Intent). Use Javadoc/Docstring.
2. **Changes**: Mark `Changed Blocks` clearly.
3. **Commit**: English message per file.
4. **Format**: File path header (e.g., `// path/to/file`) required.

## TRIGGER
Await input. Execute protocols immediately.
```
With the help of the prompt, I can finally generate the first AI solution which I put int the PR :
<a>https://github.com/ZS912719/TER_S2_E/pull/1</a>

# Feb 13
create a java code review checklist, and start to create test files
```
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
```

# Feb 20
Started to create the CI/CD pipeline

# March 06
Merged all working branches into develop branch to coordinate co-work.

Set main branch to "protected"

Finalized CI/CD pipeline
# March 13
Made tests: check connectivity, ensure no dead ends, same seed produces same maze

# March 20
Checkout to feature/clean-develop : refactor & decoupling MazeGenerator following SOLID principles

# March 27
Finished refactoring 

# April 03
