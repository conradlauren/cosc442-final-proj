# AGENTS.md

- Build with Java 25 and Maven through `.\mvnw.cmd` in Windows PowerShell.
- Run `./mvnw test` or `.\mvnw.cmd test` before work is complete. Run PIT and SpotBugs with `pitest:mutationCoverage` and `spotbugs:spotbugs` when the change is relevant to mutation or static-analysis quality.
- Preserve existing behavior unless a change is explicitly requested.
- Do not weaken, remove, skip, or disa
ble tests to make the build pass.
- Identify every production-code change clearly in the final summary for human review.
- Do not push or merge changes automatically.

Commenting: For each change, the author will comment both their name and a one-line description above the test/bug correction made (excluding any added/removed imports). Example listed below 
{
//Lauren
//This boundary test checks that the correct price is returned when MyMethod() is called 
}

Changes Made/Quality Assurance: Each change to the code that is made must have associated tests to confirm the quality and validity of the change. Quality will also be guaranteed through mutation test scores and statement/branch coverage, which will be monitored throughout the testing process.
