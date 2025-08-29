# Stage 1: Build the application
FROM gradle:8.4-jdk21 AS build
WORKDIR /app
COPY . .
RUN gradle clean build -x test

# Stage 2: Create the runtime image
FROM amazoncorretto:21
WORKDIR /app

# Copy the built JAR file
COPY --from=build /app/build/libs/*.jar app.jar

# Expose stdin/stdout for interactive use
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
