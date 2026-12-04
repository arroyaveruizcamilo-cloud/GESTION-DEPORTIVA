FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY lib ./lib
COPY src ./src
COPY webroot ./webroot
COPY data ./data

RUN javac -cp "lib/*" -d out $(find src -name '*.java' -type f)

ENV PORT=8080
EXPOSE 8080

CMD ["sh", "-c", "exec java -cp 'out:lib/*' com.clubfutbol.WebMain ${PORT:-8080}"]
