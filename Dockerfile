FROM maven:3.9.6-eclipse-temurin-17

WORKDIR /app
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

COPY pom.xml .
RUN apt-get update && apt-get install -y curl python3 && rm -rf /var/lib/apt/lists/*

COPY . .

CMD ["mvn", "test"]


