FROM eclipse-temurin

WORKDIR /app

COPY target/match-service-1.0.0.jar match-service.jar

EXPOSE 50431

ENTRYPOINT [ "java","-jar","match-service.jar" ]