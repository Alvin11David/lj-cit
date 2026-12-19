# Exercise 2: A Database in Thirty Seconds

## Steps

1. Start a Postgres container
   
   docker run -d --name pg-test -e POSTGRES_PASSWORD=practice -p 5433:5432 postgres:17
   
   - `-d` runs it in the background.
   - `--name pg-test` names the container.
   - `-e POSTGRES_PASSWORD=practice` sets the Postgres password.
   - `-p 5433:5432` maps host port `5433` to container port `5432`.
   - `postgres:17` uses the Postgres 17 image.

2. Confirm it is ready
   
   docker ps
   docker logs pg-test
  
   - `docker ps` shows the running container.
   - `docker logs pg-test` should show Postgres is ready to accept connections.

3. Open a SQL prompt, create a table, and insert a row
   
   docker exec -it pg-test psql -U postgres
   
   
   CREATE TABLE books (
       id SERIAL PRIMARY KEY,
       title VARCHAR(100) NOT NULL
   );

   INSERT INTO books (title) VALUES ('Clean Code');

   SELECT * FROM books;
  

4. Stop and remove the container
   
   docker stop pg-test
   docker rm pg-test
   


We map to host port `5433` to avoid a port conflict with any PostgreSQL instance already running on the host's default port `5432`. The container still listens on `5432` internally, but the host reaches it through `5433` (`host:container` = `5433:5432`). This lets both run at the same time without changing the container's configuration.
