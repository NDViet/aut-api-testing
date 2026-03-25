FROM eclipse-temurin:21-jre

WORKDIR /opt/app

COPY backend-app/build/libs/backend-app.jar app.jar
COPY backend-app/build/jacoco-agent/jacocoagent.jar jacocoagent.jar
COPY backend-app/docker/entrypoint.sh entrypoint.sh

RUN chmod +x /opt/app/entrypoint.sh

EXPOSE 8080 6300

ENTRYPOINT ["./entrypoint.sh"]
