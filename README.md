# OrderFlow

A food-ordering backend built with Spring Boot: customers browse the menu, order and track orders from a WeChat mini-program, and restaurant staff manage the menu, process orders and view reports from an admin web app.

## Features

**Customer (`/user/**`)**
- WeChat login, menu browsing by category, dish flavors and set meals
- Shopping cart, address book, order placement with a delivery-distance check (Baidu Maps)
- Order history, cancel, order again, "hurry up" reminders
- **AI customer-service assistant** that checks order status, lists recent orders, cancels orders and tells you whether the shop is open

**Admin (`/admin/**`)**
- Employee, category, dish and set-meal management, image upload to Aliyun OSS
- Order processing: accept, reject, cancel, deliver, complete
- Real-time new-order and reminder notifications over WebSocket
- Reports: turnover, users, orders, top-10 sellers, and Excel export

## Tech stack

| Area | Technology |
|---|---|
| Framework | Spring Boot 2.7, Spring MVC, Spring AOP |
| Persistence | MySQL 8 (InnoDB), MyBatis, PageHelper, Druid connection pool |
| Cache | Redis (shop status, menu cache, AI chat history) |
| Order lifecycle | State pattern + Spring Statemachine |
| Auth | JWT (separate admin and customer tokens), interceptors, `ThreadLocal` user context |
| Real-time | WebSocket |
| AI | Anthropic Claude API (tool use) |
| Other | Knife4j/Swagger API docs, Apache POI, Aliyun OSS, Baidu Maps API |
| DevOps | Docker (multi-stage build), GitHub Actions CI |

## Project structure

```
sky-common   utilities, constants, exceptions, configuration properties
sky-pojo     entities, DTOs (request objects), VOs (response objects)
sky-server   controllers (admin/ and user/), services, MyBatis mappers, config, scheduled tasks, WebSocket
```

Requests flow `Controller → Service → Mapper → MySQL`, with cross-cutting concerns handled by JWT interceptors, an AOP aspect that fills audit fields, and a global exception handler.


## Known limitations

- Payment and refunds are mocked (no merchant account); the real flow would use WeChat Pay callbacks.
- Order status updates are not yet protected against concurrent changes (planned: conditional `UPDATE … WHERE status = ?`).
- Scheduled jobs and WebSocket notifications assume a single server instance.

## Running locally

**Requirements:** JDK 8, Maven 3.8+, MySQL 8, Redis.

1. Create the database: run [`sky.sql`](sky.sql) in MySQL. It creates `sky_take_out` with sample data.
2. Copy `sky-server/src/main/resources/application-dev.yml.example` to `application-dev.yml` in the same folder and fill in your values. This file is git-ignored.
3. For the AI assistant, set the `ANTHROPIC_API_KEY` environment variable.
4. Build and run:
   ```bash
   mvn clean package -DskipTests
   java -jar sky-server/target/sky-server-1.0-SNAPSHOT.jar
   ```
5. Open the API docs at <http://localhost:8080/doc.html>. The sample admin account is `admin` / `123456`.

## Running with Docker

```bash
docker build -t orderflow .
docker run -p 8080:8080 \
  -v "$(pwd)/application-dev.yml:/app/config/application-dev.yml" \
  -e ANTHROPIC_API_KEY=your-key \
  orderflow
```

The config file is mounted at run time, so no secrets are built into the image. MySQL and Redis must be reachable from the container (use your host's address instead of `localhost`).
