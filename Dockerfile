FROM node:22.23.2-bookworm-slim AS frontend
WORKDIR /ui
RUN npm install -g npm@10.9.8
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --legacy-peer-deps
COPY frontend/ ./
RUN npm run build

FROM eclipse-temurin:26-jdk-noble AS build
WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw
RUN ./mvnw -B dependency:go-offline
COPY src/ src/
COPY --from=frontend /ui/dist/ src/main/resources/static/
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:26-jre-noble AS runtime
WORKDIR /app
COPY --from=build /workspace/target/*.jar /app/application.jar
ENV SPRING_PROFILES_ACTIVE=render
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/application.jar"]