# Exercise 4: Your First Green Pipeline

## The workflow

The workflow file is [.github/workflows/ci.yml](../../../../.github/workflows/ci.yml).
GitHub only reads workflows from the repository root, so it is not inside this folder.

It runs on pushes and pull requests to `main`:

1. Unit tests (`./gradlew test`)
2. Integration tests (`./gradlew integrationTest`, Testcontainers uses the runner's Docker)
3. Build the Docker image

Differences from the handout:

- `working-directory: CiT-Java-Alvin`, because the Library API is in a sub-folder.
- Java 21 instead of 25, to match the Dockerfile and Spring Boot 3.4.0.
- A step that fixes line endings and makes `gradlew` executable.

## Steps

1. Commit and push `ci.yml`, then watch the run in the Actions tab.
2. In GitHub: Settings, Branches, add a rule for `main`: require a pull request and
   require the `build` status check to pass.
3. On a new branch, break a test on purpose, for example change an expected value in
   `LoanServiceTest`. Push and open a pull request.
4. See the red cross and the blocked merge button.
5. Fix the test, push again, wait for the green check, and merge.

## Evidence

- Failing run: _add link_
- Passing run: _add link_
- Merged pull request: _add link_
