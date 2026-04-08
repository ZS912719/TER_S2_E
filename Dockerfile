# ==========================================
# Stage 1: Build Phase
# ==========================================
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# ==========================================
# Stage 2: Render Runtime Phase
# ==========================================
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

RUN addgroup --system spring && adduser --system --group spring
USER spring:spring

# Expose port (Render will dynamically map this)
EXPOSE 8080

# Copy Fat JAR
COPY --from=builder /build/target/*.jar app.jar

# Render specific optimizations: Strict memory limits and fast startup
ENTRYPOINT ["sh", "-c", "java -Xms128m -Xmx350m -XX:+UseG1GC -XX:+UseStringDeduplication -jar app.jar"]