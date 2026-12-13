FROM eclipse-temurin:25-jdk
WORKDIR /app
COPY . .
RUN javac Translator.java Server.java
CMD ["java", "Server"]