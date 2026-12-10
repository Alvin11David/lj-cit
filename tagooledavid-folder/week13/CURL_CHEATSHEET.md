# curl Cheat Sheet – Library Management System

> Base URL: `http://localhost:8080`. All commands are for zsh/bash on macOS.

---

## 0. Run the app first

From the project root (the folder with `pom.xml` and `.env`):

```bash
cd "week13/Library Management System"
./mvnw spring-boot:run
```

- `./mvnw` is the **Maven Wrapper**. It downloads the right Maven version, so you don't need Maven installed.
- `spring-boot:run` compiles the code and starts the app. Wait for `Started LibraryManagementSystemApplication`.
- Run it **from the project root**, because `Dotenv` loads `.env` from the current folder.
- Stop it with `Ctrl + C`.
- Open a **second terminal tab** to run curl while the app keeps running.

Other ways to run it:

```bash
./mvnw clean package -DskipTests          # build the jar into target/
java -jar target/*.jar                    # run the jar (what the Dockerfile does)
docker compose up --build                 # run the app and Postgres in containers
```

---

## 1. What a curl command is made of

```
curl  -X POST  http://localhost:8080/auth/login  -H "Content-Type: application/json"  -d '{"email":"a@b.com"}'
 │      │                   │                             │                                   │
tool  method               URL                         header                            body (data)
```

An HTTP request is: **method + URL + headers + body (optional)**. curl has a flag for each part.

### The flags you need

| Flag | Meaning | Example |
|---|---|---|
| `-X METHOD` | HTTP method (GET is the default) | `-X POST`, `-X PUT`, `-X DELETE` |
| `-H "Key: Value"` | Add a header | `-H "Content-Type: application/json"` |
| `-d '...'` | Request body. **Sets the method to POST** if you don't use `-X` | `-d '{"title":"Dune"}'` |
| `-i` | Show response **headers and status code** too | see `HTTP/1.1 201` |
| `-s` | Silent: no progress bar | useful in scripts |
| `-v` | Verbose: shows everything sent and received (debugging) | |
| `-w "\n%{http_code}\n"` | Print only the status code at the end | |

**Quote rules (zsh):**
- Put the JSON body in **single quotes** `'...'`, so the double quotes inside are kept.
- Put any URL with `?` or `&` in **quotes**, or zsh will try to expand it: `"http://...?page=1&size=5"`.

---

## 2. The four basic requests (general form)

```bash
# GET: read. No body.
curl -i http://localhost:8080/some/path

# POST: create. Has a body.
curl -i -X POST http://localhost:8080/some/path \
  -H "Content-Type: application/json" \
  -d '{"field":"value"}'

# PUT: replace or update an existing resource. Has a body, and the ID goes in the URL.
curl -i -X PUT http://localhost:8080/some/path/1 \
  -H "Content-Type: application/json" \
  -d '{"field":"new value"}'

# DELETE: remove. No body.
curl -i -X DELETE http://localhost:8080/some/path/1
```

The `\` at the end of a line means "the command continues on the next line". Nothing can come after it, **not even a space**.

---

## 3. This project, step by step

### 3.1 Register (public)
```bash
curl -i -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"david","email":"david@test.com","password":"secret123"}'
```
Expect `201 Created`.

### 3.2 Login (public) and get a token
```bash
curl -i -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"david@test.com","password":"secret123"}'
```
Expect `200 OK` and `"data":{"token":"eyJ..."}`.

### 3.3 Save the token in a variable (so you don't copy-paste it every time)
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"david@test.com","password":"secret123"}' \
  | sed -E 's/.*"token":"([^"]+)".*/\1/')

echo $TOKEN      # check it worked
```
- `$( ... )` runs a command and captures its output.
- `sed` pulls out the token value from the JSON.
- The variable only exists in **this terminal tab**. Run it again in a new tab, or when the token expires.

Nicer option: install `jq` with `brew install jq`, then use `| jq -r '.data.token'` instead of the `sed` part.

### 3.4 Protected requests: send the token
Every request below needs this header:
```
-H "Authorization: Bearer $TOKEN"
```
Use **double quotes** here, so `$TOKEN` is replaced with its value. Single quotes would send the literal text `$TOKEN`.

---

### Books

```bash
# GET all (with pagination and sorting). Quote the URL because of ? and &.
curl -i "http://localhost:8080/api/v1/books?page=1&size=5&sortBy=title" \
  -H "Authorization: Bearer $TOKEN"

# GET one
curl -i http://localhost:8080/api/v1/books/1 \
  -H "Authorization: Bearer $TOKEN"

# POST: create
curl -i -X POST http://localhost:8080/api/v1/books \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code","author":"Robert Martin","isbn":"9780132350884","totalCopies":3}'

# PUT: update book 1 (send the WHOLE object, because PUT replaces it)
curl -i -X PUT http://localhost:8080/api/v1/books/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code (2nd ed)","author":"Robert Martin","isbn":"9780132350884","totalCopies":5}'

# DELETE
curl -i -X DELETE http://localhost:8080/api/v1/books/1 \
  -H "Authorization: Bearer $TOKEN"
```

### Members

```bash
curl -i http://localhost:8080/api/v1/members \
  -H "Authorization: Bearer $TOKEN"

curl -i http://localhost:8080/api/v1/members/1 \
  -H "Authorization: Bearer $TOKEN"
```

### Loans

```bash
# Borrow book 1 as member 1
curl -i -X POST http://localhost:8080/api/v1/loans \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"bookId":1,"memberId":1}'

# List loans
curl -i http://localhost:8080/api/v1/loans \
  -H "Authorization: Bearer $TOKEN"

# Return loan 1 (PUT with no body)
curl -i -X PUT http://localhost:8080/api/v1/loans/1/return \
  -H "Authorization: Bearer $TOKEN"
```

### Actuator (public)
```bash
curl -s http://localhost:8080/actuator/health
```

---

## 4. Reading the response

With `-i`, the first line is the status:

| Code | Meaning | In this project |
|---|---|---|
| `200 OK` | Success | GET, PUT, login |
| `201 Created` | Something was created | register, POST book or loan |
| `204 No Content` | Success, empty body | DELETE |
| `400 Bad Request` | Validation failed | blank title, bad email |
| `401 Unauthorized` | **Who are you?** No token, a bad one, or a wrong password | *(A2 will fix this)* |
| `403 Forbidden` | **I know who you are, but you're not allowed** | *(A3: a MEMBER deleting a book)* |
| `404 Not Found` | That ID doesn't exist | |
| `409 Conflict` | A clash, such as a duplicate email or no copies left | *(A2)* |
| `500 Internal Server Error` | An unhandled exception, so a bug | check the app's terminal for the stack trace |

---

## 5. Common mistakes

| What you see | Likely cause |
|---|---|
| `curl: (7) Failed to connect` | The app isn't running, or it's on a different port |
| `415 Unsupported Media Type` | You forgot `-H "Content-Type: application/json"` |
| `400` with a JSON parse error | Broken JSON: a missing quote or comma, or double quotes around the whole body |
| `403` on every protected request | Missing or wrong `Authorization` header, or `$TOKEN` is empty (`echo $TOKEN`) |
| `zsh: no matches found` | You didn't quote a URL that has `?` |
| The command hangs on `>` | An unclosed quote. Press `Ctrl + C` and check your quotes |

---

## 6. Practice exercises (do them yourself)

1. Register a user, log in, and save the token into `$TOKEN`.
2. Create 2 books and list them with `size=1`. What does the `meta` field show?
3. Update a book with PUT but **leave out** `isbn`. Which status code do you get, and why?
4. Log in with a **wrong password**. Which status code do you get *now*, and which *should* you get? (This is A2.)
5. Call `GET /api/v1/books` **without** the token. Is it 401 or 403? Which one is correct?
6. Create a book with `totalCopies: 1`, borrow it twice, and see what the second loan returns.
7. Run any request with `-v` instead of `-i` and find the `Authorization` header in the output.
