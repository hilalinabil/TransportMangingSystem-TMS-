# ---- Stage 1: Build ----
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# 1. Copy the Maven wrapper and pom.xml first for dependency caching
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline -q

# 2. Copy the source code and build the fat JAR
COPY src/ src/
RUN ./mvnw package -DskipTests -q

# 3. Safely find the main JAR and copy it as app.jar
RUN find target/ -name "*.jar" ! -name "*plain.jar" -exec cp {} app.jar \;

# 4. Extract layers (generates an optimized app.jar inside the 'application' layer)
RUN java -Djarmode=tools -jar app.jar extract --layers --destination extracted


# ---- Stage 2: Runtime ----
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

# 5. Create a non-root user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# 6. Copy the extracted layers in order of least-to-most frequently changed
COPY --from=builder /app/extracted/dependencies/ ./
COPY --from=builder /app/extracted/spring-boot-loader/ ./
COPY --from=builder /app/extracted/snapshot-dependencies/ ./
COPY --from=builder /app/extracted/application/ ./

EXPOSE 8080

# 7. Start the optimized app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]