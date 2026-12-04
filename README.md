# Arkavidia Git Demo — Collaborative Workflow & Spring Boot Service

Sample repository for **Academya Arkavidia 11.0 (Software Engineer Path)** — *Cogito, Ergo Code: I Think, Therefore I Code*.

This project demonstrates how product requirements and Acceptance Criteria translate into a tested Java Spring Boot service, protected by **native Git hooks**, **Conventional Commits**, **Pull Request templates**, and **GitHub Actions CI**.

---

## Tech Stack

- **Java 21** & **Spring Boot 3.4.0** (`spring-boot-starter-web`, `spring-boot-starter-validation`)
- **JUnit 5 & Spring MockMvc** (`spring-boot-starter-test`)
- **Spotless Maven Plugin** (`2.44.1`) for automated Java formatting & lint checks
- **Native Git Hooks** (`.githooks/pre-commit`, `.githooks/commit-msg`) — zero external dependencies
- **GitHub Actions** (`.github/workflows/ci.yml`) for automated PR verification

---

## Getting Started

### 1. Prerequisites

- **JDK 21** (or JDK 17+)
- **Git**

### 2. Clone & Activate Native Git Hooks

This repository stores shareable, zero-dependency Git hooks inside `.githooks/`. Activate them once after cloning:

```bash
git clone <YOUR_GITHUB_REPO_URL>
cd arkavidia-git-demo

# Point Git to the tracked hooks directory
chmod +x .githooks/pre-commit .githooks/commit-msg mvnw
git config core.hooksPath .githooks
```

**What the hooks enforce locally:**
- `pre-commit`: Blocks accidental merge conflict markers (`<<<<<<<`, `=======`, `>>>>>>>`) and runs `./mvnw spotless:check` whenever `.java` files are staged.
- `commit-msg`: Enforces [Conventional Commits](https://www.conventionalcommits.org/) (`<type>(optional-scope): <description>`).

### 3. Build, Lint & Run Tests

```bash
# Auto-format Java files
./mvnw spotless:apply

# Verify formatting & lint rules
./mvnw spotless:check

# Run unit and MockMvc integration tests
./mvnw test

# Start the application on http://localhost:8080
./mvnw spring-boot:run
```

---

## API Endpoints

### Health Check

```bash
curl -i http://localhost:8080/api/v1/health
```

- **Response (`200 OK`):** `OK`

### Campus Email Registration (`feat/campus-register` — `ARK-103`)

Registers a student email ending with `.ac.id`.

```bash
curl -i -X POST http://localhost:8080/api/v1/register \
  -H "Content-Type: application/json" \
  -d '{"email": "budi@itb.ac.id"}'
```

| Scenario | HTTP Status | Response Body |
| :--- | :--- | :--- |
| Valid `.ac.id` email | `201 Created` | `{"email":"budi@itb.ac.id","status":"pending"}` |
| Non-`.ac.id` domain (e.g. `@gmail.com`) | `400 Bad Request` | `{"code":"INVALID_DOMAIN","message":"Email harus menggunakan domain kampus (.ac.id)"}` |
| Blank or malformed email | `400 Bad Request` | `{"code":"VALIDATION_ERROR","message":"..."}` |
| Duplicate `.ac.id` email | `409 Conflict` | `{"code":"EMAIL_ALREADY_REGISTERED","message":"Email kampus sudah terdaftar"}` |

### Generic Account Signup (`feat/generic-signup`)

Registers a general user account.

```bash
curl -i -X POST http://localhost:8080/api/v1/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"email": "guest@example.com"}'
```

| Scenario | HTTP Status | Response Body |
| :--- | :--- | :--- |
| Valid email | `200 OK` | `{"email":"guest@example.com","status":"active"}` |
| Blank or malformed email | `400 Bad Request` | `{"code":"VALIDATION_ERROR","message":"..."}` |

---

## Collaborative Git Workflow & Live Demo Guide

1. **Branch from `main`:**
   ```bash
   git checkout main && git pull origin main
   git checkout -b feat/campus-register
   ```
2. **Commit with Conventional Commits:**
   ```bash
   git commit -m "feat(auth): add campus email registration endpoint"
   ```
3. **Open a Pull Request:**
   - Fill out `.github/pull_request_template.md` with context, test steps, and author checklist.
   - Wait for the **GitHub Actions (`Lint & Test (Java 21)`)** status check to pass.
4. **Resolve Merge Conflicts Cleanly:**
   - When `feat/generic-signup` is merged into `main` first, `AuthController.java` will conflict in `feat/campus-register`.
   - Sync `main`, keep both `/api/v1/register` and `/api/v1/auth/signup`, run `./mvnw spotless:apply && ./mvnw test`, and push the resolution:
   ```bash
   git fetch origin
   git merge origin/main
   # Resolve conflict in AuthController.java, then:
   ./mvnw spotless:apply
   ./mvnw test
   git add src/main/java/id/arkavidia/demo/controller/AuthController.java
   git commit -m "chore(auth): resolve merge conflict between register and signup endpoints"
   git push origin feat/campus-register
   ```

---

## Project Structure

```text
arkavidia-git-demo/
├── .github/
│   ├── pull_request_template.md     # Standardized PR checklist & context template
│   └── workflows/
│       └── ci.yml                   # GitHub Actions PR verification (Spotless + JUnit)
├── .githooks/
│   ├── commit-msg                   # Conventional Commits validator
│   └── pre-commit                   # Conflict marker guard + Spotless check
├── pom.xml
└── src/
    ├── main/java/id/arkavidia/demo/
    │   ├── DemoApplication.java
    │   ├── controller/AuthController.java
    │   ├── dto/
    │   ├── exception/GlobalExceptionHandler.java
    │   └── service/AuthService.java
    └── test/java/id/arkavidia/demo/
        ├── AuthControllerTest.java
        └── service/AuthServiceTest.java
```