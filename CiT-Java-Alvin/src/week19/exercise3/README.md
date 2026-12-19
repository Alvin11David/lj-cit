# Exercise 3: Your First Dockerfile

I added the Dockerfile and .dockerignore to the Library API root (CiT-Java-Alvin folder).

## Dockerfile, explained line by line

    # ---- Stage 1: build the jar ----
This is just a comment so I know this part is for building the app.

    FROM eclipse-temurin:25-jdk AS build
This starts the first stage. It uses a Java 25 JDK image (JDK because we need the compiler/tools to build). I name this stage "build" so I can copy from it later.

    WORKDIR /app
This sets the working folder inside the container to /app. After this, commands run from that folder.

    COPY . .
This copies everything from my project folder (on my machine) into the container's /app folder. The .dockerignore file controls what gets left out.

    RUN ./gradlew bootJar --no-daemon
This runs the Gradle wrapper inside the container to build the Spring Boot jar. --no-daemon stops Gradle from leaving a background process running, which we don't need in a container build.

    # ---- Stage 2: run the jar ----
Another comment. This second stage is only for running the app.

    FROM eclipse-temurin:25-jre
This starts a fresh, smaller image that only has the Java runtime (JRE). We don't need the full JDK anymore because the app is already built.

    WORKDIR /app
Same idea again: use /app as the working folder in this runtime container.

    # curl is used by the health check in Section 7
Comment explaining why curl is installed.

    RUN apt-get update && apt-get install -y --no-install-recommends curl \
     && rm -rf /var/lib/apt/lists/*
This installs curl inside the runtime image. We need curl for the container health check later. The cleanup at the end removes apt package lists so the image stays smaller.

    # create a normal user, so the app does not run as root
Comment explaining the next line.

    RUN groupadd --system spring && useradd --system --gid spring spring
This creates a system group and user called "spring". Running the app as a normal user is safer than running as root.

    COPY --from=build /app/build/libs/*.jar app.jar
This copies the built jar from the first stage ("build") into this runtime stage and names it app.jar. This is the main point of a multi-stage build: the final image gets the jar, not all the source code and build tools.

    USER spring
From here on, the container runs as the spring user, not root.

    EXPOSE 8080
This documents that the app listens on port 8080 inside the container. It doesn't actually publish the port by itself, but it tells people and tools which port to map.

    ENTRYPOINT ["java", "-jar", "app.jar"]
This is the command that runs when the container starts. It starts the Spring Boot app by running the jar.

## .dockerignore, explained line by line

    build/
Leave out local build output. The container builds its own jar.

    .gradle/
Leave out local Gradle cache files. They are machine-specific and not needed in the image.

    .idea/
Leave out IntelliJ IDEA project settings.

    .git
Leave out Git history. The app doesn't need it to run, and it would just make the copy bigger.

    *.iml
Leave out IntelliJ module files.

    .env
Leave out environment files because they can contain local config or secrets.

## Which line would change if the app listened on port 9090?

The Dockerfile line that would change is:

    EXPOSE 8080

It would become:

    EXPOSE 9090

I would also need to make sure the app itself is actually configured to listen on 9090 (for example with server.port=9090 in Spring Boot config). The EXPOSE line just declares the port; the real listening port comes from the app configuration.
