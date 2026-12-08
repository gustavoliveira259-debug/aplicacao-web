# Etapa 1 - build do jar
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copia primeiro o pom para aproveitar o cache de dependencias do Docker
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# Etapa 2 - imagem final, apenas com o runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

# A clinica opera no horario de Brasilia. Sem isso o container sobe em UTC e as
# regras de antecedencia (30 min para agendar, 24 h para cancelar) ficariam
# deslocadas em 3 horas.
ENV TZ=America/Sao_Paulo

EXPOSE 8080

ENTRYPOINT ["java", "-Duser.timezone=America/Sao_Paulo", "-jar", "app.jar"]
