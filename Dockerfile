FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src/ src/
RUN mvn clean package -DskipTests -q

FROM eclipse-temurin:17-jre-jammy
RUN groupadd -r itsm && useradd -r -g itsm itsm
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
RUN chown -R itsm:itsm /app
USER itsm
EXPOSE 8081
ENV JAVA_OPTS="-Xms512m -Xmx1g -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
