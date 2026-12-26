# Etapa 1: compila el proyecto con Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# Etapa 2: imagen liviana solo con Java 21 (JRE) para ejecutar el .war
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/pinturas.war app.war

# Por defecto arranca la demo pública con base de datos en memoria.
# Para usar MySQL, ejecuta el contenedor con SPRING_PROFILES_ACTIVE vacío y las variables de la base.
ENV SPRING_PROFILES_ACTIVE=demo
# Ajustes para arrancar rápido con poca memoria (Cloud Run: 512 MiB)
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:TieredStopAtLevel=1 -Xss512k"

# Cloud Run entrega el puerto en la variable PORT (por defecto 8080)
RUN useradd --system --uid 10001 galeria
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.war"]
