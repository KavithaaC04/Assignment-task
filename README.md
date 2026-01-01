High-Throughput Request Ingestion & Metrics Service
1. Overview

This application is a Java + Spring Boot REST service designed to:

Ingest a high volume of requests

Deduplicate IDs per calendar minute

Optionally call external HTTP endpoints

Aggregate per-minute unique ID counts

Persist aggregated metrics to a database

The system is designed with correctness, scalability, and resilience in mind.

2. Tech Stack

Java: 17

Spring Boot

Build Tool: Maven

Database: MySQL

HTTP Client: Spring WebClient (non-blocking)

Scheduler: Spring @Scheduled

3. How to Build and Run
   3.1 Prerequisites

Java 17+

Maven

MySQL running locally

Create database:

CREATE DATABASE ingestion_db;

3.2 Application Configuration

Update application.yml or application.properties:

spring.datasource.url=jdbc:mysql://localhost:3306/ingestion_db
spring.datasource.username=root
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

3.3 Build and Run
mvn clean install
mvn spring-boot:run


Application starts on:

http://localhost:8080

4. API Usage
   4.1 Accept Request

Endpoint

GET /api/space/accept


Query Parameters

id (required): String or numeric ID

endpoint (optional): HTTP URL

4.2 Example API Calls
Basic request
curl "http://localhost:8080/api/space/accept?id=123"


Response:

ok

Deduplication test (same minute)
curl "http://localhost:8080/api/space/accept?id=123"
curl "http://localhost:8080/api/space/accept?id=123"
curl "http://localhost:8080/api/space/accept?id=456"


After one minute, logs show:

2025-12-31T12:34:00Z -> 2 unique ids

With external endpoint
curl "http://localhost:8080/api/space/accept?id=789&endpoint=https://example.com"

5. Design & Implementation Details
   5.1 Concurrency & High Throughput Handling

The ingestion endpoint is lightweight and performs minimal work.

Deduplication uses thread-safe data structures (ConcurrentHashMap / Redis SET).

External HTTP calls are executed asynchronously using WebClient.

Request threads are never blocked by slow external calls.

Aggregation runs outside the request path using a scheduled job.

This design allows the service to theoretically scale to ~10K requests/sec.

5.2 Per-Minute Deduplication Logic

Time is bucketed using calendar minutes (e.g. 12:34:00–12:34:59).

Each request is mapped to:

Instant.now().truncatedTo(ChronoUnit.MINUTES)


IDs are stored in a Set per minute.

Duplicate IDs within the same minute are ignored.

The same ID appearing in a new minute is counted again.

✔ Ensures correctness
✔ Simple and efficient

5.3 Periodic Aggregation

A scheduled task runs every 60 seconds.

For the previous minute, it computes:

minute_start_timestamp

unique_id_count

Results are:

Logged to application logs

Persisted to the database (minute_stats table)

After aggregation, in-memory data for that minute is cleared.

5.4 Multi-Instance Deduplication (Extension)

When deployed behind a load balancer with multiple instances:

In-memory deduplication is not sufficient.

Redis is used as a shared deduplication store.

Redis Design

Key: minute:{timestamp}

Value: Redis SET of IDs

SADD operation ensures atomic global deduplication.

TTL is applied to prevent stale data accumulation.

5.5 Error Handling (External HTTP Calls)

Input validation errors result in "failed" response.

External HTTP calls:

Use configured timeouts

Are executed asynchronously

Failures are logged with endpoint and error details

No infinite retries are performed.

Failures do not block request ingestion.

6. Data Persistence

Aggregated metrics are stored in MySQL:

Table: minute_stats

Column	Type
minute_start	TIMESTAMP
unique_id_count	INT
7. Assumptions & Trade-Offs

Requests are assumed to be idempotent within a minute.

Aggregation delay of up to one minute is acceptable.

External endpoint failures should not impact ingestion throughput.

Redis is preferred for global deduplication in distributed setups.

8. Future Enhancements

Kafka streaming for downstream analytics

Prometheus metrics

Rate limiting and back-pressure

Distributed tracing

9. Summary

This system demonstrates:

High-throughput request ingestion

Correct per-minute deduplication

Scalable aggregation

Clean, maintainable Spring Boot design

Production-ready error handling

API documentation: http://localhost:8080/swagger-ui.html

