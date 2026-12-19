# Exercise 6: Prove It Survives

## 8. Create a new book/loan through the API

I created a loan through the API (this project uses /loans):

    POST http://localhost:8080/loans
    Body: {"loanId":2,"memberId":"m2","bookId":99,"dueDate":"2026-12-31"}

Result:
- Response: Loan event published for 2
- GET /loans showed both loans:
  [{"loan_id":1,"member_id":"m1","book_id":10,"due_date":"2026-12-30"},{"loan_id":2,"member_id":"m2","book_id":99,"due_date":"2026-12-31"}]

## 9. docker compose down, then up again - is it still there? Then down -v

### docker compose down, then docker compose up -d

After bringing the stack back up, I checked:

    GET http://localhost:8080/loans
    Response: []

The loan was not still there.

Why: docker compose down removes the containers and network, but it keeps named volumes. The postgres data volume (pgdata) was kept. But this Library API currently stores loans in memory (a ConcurrentHashMap in LibraryFacade), not in Postgres. When the API container was recreated, the in-memory data was lost.

### docker compose down -v, then up again

I also checked the volume before and after:

    docker volume ls --filter name=cit-java-alvin
    Before down -v: cit-java-alvin_pgdata existed
    After down -v: no cit-java-alvin volume listed

Why: the -v flag removes named volumes too. So down -v deletes the postgres volume data as well as the containers/network. In this app the loan list was already lost because of in-memory storage, but down -v is the bigger reset because it also wipes database volume data.

## 10. Add the API health check

I added this healthcheck to the api service in compose.yml:

    healthcheck:
      test: ["CMD-SHELL", "curl -f http://localhost:8080/actuator/health || exit 1"]
      interval: 10s
      timeout: 5s
      retries: 10
      start_period: 30s

Then I ran docker compose up -d and watched docker compose ps:

At first:
    api ... Up 16 seconds (health: starting)

After the app finished starting:
    api ... Up 48 seconds (healthy)

This works because the image has curl installed and Spring Boot exposes /actuator/health.
