FROM eclipse-temurin:21-jre-alpine

RUN apk upgrade --no-cache
RUN addgroup -S app && adduser -S app -G app \
    && mkdir -p /app/uploads \
    && chown -R app:app /app

WORKDIR /app
COPY target/notenest-0.0.1-SNAPSHOT.jar app.jar

USER app
ENV UPLOAD_DIR=/app/uploads \
    JAVA_OPTS="-XX:MaxRAMPercentage=70"
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]

