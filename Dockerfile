FROM maven:3.9-eclipse-temurin-25 as build
WORKDIR /build

COPY openapi openapi
COPY pom.xml .
COPY plantcare-chatbot-api/pom.xml plantcare-chatbot-api/
COPY plantcare-chatbot-services/pom.xml plantcare-chatbot-services/
COPY plantcare-chatbot-persistence/pom.xml plantcare-chatbot-persistence/

COPY plantcare-chatbot-api/src plantcare-chatbot-api/src
COPY plantcare-chatbot-services/src plantcare-chatbot-services/src
COPY plantcare-chatbot-persistence/src plantcare-chatbot-persistence/src

# testi se izvajajo v CI, tu jih preskočimo
RUN mvn -B package -DskipTests

# samo JRE in zgrajena aplikacija
FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /build/plantcare-chatbot-api/target/quarkus-app/lib/ lib/
COPY --from=build /build/plantcare-chatbot-api/target/quarkus-app/*.jar ./
COPY --from=build /build/plantcare-chatbot-api/target/quarkus-app/app/ app/
COPY --from=build /build/plantcare-chatbot-api/target/quarkus-app/quarkus/ quarkus/

USER 1000

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]