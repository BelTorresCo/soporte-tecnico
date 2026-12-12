FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src src
# Las pruebas quedaron por error en src/main: se quitan antes de compilar la aplicación
RUN find src/main/java -name '*Test.java' -delete && \
    rm -f src/main/java/com/empresa/soporte/pregunta02/Escenario.java \
          src/main/java/com/empresa/soporte/pregunta02/NotificadorEnMemoria.java \
          src/main/java/com/empresa/soporte/pregunta02/NotificadorLegacyEspia.java \
          src/main/java/com/empresa/soporte/pregunta03/BaseIntegracion.java
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/soporte-tecnico-1.0.0.jar app.jar
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
