# Exercise 4: Build, Run, Configure

## 5.1 Build the image

Build and tag the image from the Library API root folder (the folder that has the Dockerfile):

    docker build -t cit/library-api:1.0 .

What this means:
- docker build builds the image from the Dockerfile.
- -t cit/library-api:1.0 gives the image a name and version tag.
- The final dot (.) is the build context. It means "use this current folder", and this is the folder Docker is allowed to copy files from. It is easy to forget that dot.

After building, check the image size:

    docker images

Look for cit/library-api with tag 1.0 in the list.

## 5.2 Configure with environment variables

The same image should be able to run on my laptop, in testing, and in production, even if the database or password is different. That means I should not bake settings into the image. I pass them in when the container starts.

Spring Boot can read environment variables and map them to application properties. The rule is simple: write the property name in capitals and replace dots and dashes with underscores. Environment variables override application.yml.

Examples:
- spring.datasource.url becomes SPRING_DATASOURCE_URL
- spring.data.redis.host becomes SPRING_DATA_REDIS_HOST
- spring.kafka.bootstrap-servers becomes SPRING_KAFKA_BOOTSTRAP_SERVERS
- server.port becomes SERVER_PORT

## 5.3 Run the container

Example run command (uses env vars and a .env file for values you don't want to type in the command):

    docker run -d --name library-api -p 8080:8080 \
     -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/library \
     -e SPRING_DATASOURCE_USERNAME=library \
     --env-file .env \
     cit/library-api:1.0

What this means:
- -d runs the container in the background.
- --name library-api gives it a name.
- -p 8080:8080 maps my laptop port 8080 to the container port 8080.
- -e passes an environment variable.
- host.docker.internal lets the container reach services running on my own machine (like a local Postgres on my laptop).
- --env-file .env loads more environment variables from a local .env file (good place for passwords/secrets so they are not hardcoded in the command or image).
- cit/library-api:1.0 is the image to run.

Watch the app start:

    docker logs -f library-api

Check health:

    curl http://localhost:8080/actuator/health

You can also call /actuator/health from Postman.

## Exercise tasks

1. Build cit/library-api:1.0 and check its size with docker images.

   Commands:
       docker build -t cit/library-api:1.0 .
       docker images

2. Run it against your local Postgres with a .env file, and call /actuator/health from Postman.

   Example .env file (do not commit real secrets):
       SPRING_DATASOURCE_PASSWORD=your_password
       SPRING_KAFKA_BOOTSTRAP_SERVERS=host.docker.internal:9092

   Example run:
       docker run -d --name library-api -p 8080:8080 \
        -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/library \
        -e SPRING_DATASOURCE_USERNAME=library \
        --env-file .env \
        cit/library-api:1.0

   Then check:
       http://localhost:8080/actuator/health

3. Run a second container from the same image with -e SERVER_PORT=9090 -p 9090:9090. One image, two configurations.

   Example:
       docker run -d --name library-api-9090 -p 9090:9090 \
        -e SERVER_PORT=9090 \
        -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/library \
        -e SPRING_DATASOURCE_USERNAME=library \
        --env-file .env \
        cit/library-api:1.0

   This uses the same image (cit/library-api:1.0) but gives it a different port setting. The first container can run on 8080 and this one on 9090.
