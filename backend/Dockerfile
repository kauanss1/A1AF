FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
# CAs locais (ex.: inspeção HTTPS do Avast). Sem ficheiros .crt, o passo não altera nada.
COPY certs/ /tmp/extra-certs/
RUN set -e; \
    for f in /tmp/extra-certs/*.crt; do \
      if [ -f "$f" ]; then \
        keytool -importcert -noprompt \
          -alias "extra-$(basename "$f" .crt)" \
          -keystore "$JAVA_HOME/lib/security/cacerts" \
          -storepass changeit \
          -file "$f"; \
      fi; \
    done
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/target/a1a-car-wash-0.1.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
