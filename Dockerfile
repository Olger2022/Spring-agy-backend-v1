# Etapa 1: Compilación y empaquetado con JDK 25
FROM eclipse-temurin:25-jdk AS build

WORKDIR /workspace

# Copiar Maven Wrapper y pom.xml primero para aprovechar la caché de capas
COPY mvnw pom.xml ./
COPY .mvn .mvn

# Normalizar saltos de línea (compatibilidad Windows/Linux) y descargar dependencias
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -B dependency:go-offline

# Copiar código fuente y generar el JAR ejecutable
COPY src src
RUN ./mvnw -B -DskipTests clean package && cp target/*.jar app.jar

# Etapa 2: Imagen liviana de ejecución con JRE 25
FROM eclipse-temurin:25-jre

WORKDIR /app

# Crear usuario sin privilegios de root
RUN groupadd --system spring && useradd --system --gid spring spring

COPY --from=build --chown=spring:spring /workspace/app.jar app.jar

USER spring:spring

EXPOSE 8080

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
