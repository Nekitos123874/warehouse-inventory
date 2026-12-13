FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY App.java .
RUN javac App.java
EXPOSE 8083
CMD ["java", "App"]