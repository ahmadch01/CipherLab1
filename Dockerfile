FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY src ./src
COPY web ./web
RUN mkdir out && javac -d out src/*.java
EXPOSE 9090
CMD ["java", "-cp", "out", "Main"]
