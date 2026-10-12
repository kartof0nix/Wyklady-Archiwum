FROM maven:3.9-eclipse-temurin-21

# Avoid interactive prompts
ENV DEBIAN_FRONTEND=noninteractive


WORKDIR /app

# Copy project
COPY pom.xml .

RUN ["mvn", "dependency:go-offline"]

# now copy source
COPY src ./src

# Build project
RUN mvn clean compile -DskipTests

CMD ["mvn", "spring-boot:run"]
# CMD ["mvn", "spring-boot:run", "-Dspring-boot.run.arguments=\"--import-pl-schedule\""]