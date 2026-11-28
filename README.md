# Calm Connect

A mental wellness web app: mood tracker with history, an automated weekly summary,
and a supportive chatbot with crisis-keyword safeguards that show helpline information.

Java 17, Spring Boot 3.5, Spring Security (JWT + BCrypt), Spring Data JPA, PostgreSQL, HTML, CSS, JavaScript.

## Run
1. In pgAdmin create the database once:  `CREATE DATABASE calmconnect;`
2. Open `src/main/resources/application.properties` and replace `CHANGE_ME` with your PostgreSQL password.
3. In this folder run `mvn spring-boot:run` (leave the terminal open).
4. Ctrl+Click the link printed in the terminal, or open http://localhost:8081/index.html

Calm Connect uses port 8081, so it can run at the same time as the Event Management System (8080).

## Run the tests (optional)
`mvn test` runs unit tests for the crisis detector and the chatbot.

## Notes
- Chat messages are never saved. Only users, mood entries and weekly summaries go to the database.
- The weekly summary job runs every Monday at 08:00 (`app.summary.cron`) and once at startup.
- Check the helpline numbers in `service/Helplines.java` now and then, numbers can change.
