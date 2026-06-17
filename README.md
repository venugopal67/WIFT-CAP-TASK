# Quarkus Purchase Service

A Quarkus migration of the [SpringBootDataJpaTransaction](https://github.com/vivek075/SpringBootDataJpaTransaction)
sample. It demonstrates JTA transaction rollback: a customer purchase is rolled
back when the customer has insufficient funds.

See **[MIGRATION.md](./MIGRATION.md)** for the full Spring → Quarkus mapping,
the extensions used, and the technical challenges.

## Tech stack

- Java 17+
- Quarkus 3.15.x
- RESTEasy Reactive (JAX-RS)
- Hibernate ORM with Panache (Repository pattern)
- Jakarta Transactions (JTA)
- In-memory H2 database
- CDI (ArC)

## Run in development mode

```bash
./mvnw quarkus:dev      # Linux / macOS
mvnw.cmd quarkus:dev    # Windows
```

App starts on http://localhost:8085 with live reload enabled. The H2 schema is
created on boot and seeded with one customer ("Vivek Singh", balance 100) and
two products (Laptop 80, Phone 50).

## Endpoint

`POST /api/purchase/{customerId}/{productId}`

```bash
# Success: Laptop (80) on balance 100 -> 200 OK, balance becomes 20
curl -X POST http://localhost:8085/api/purchase/1/1

# Failure: Phone (50) on remaining 20 -> 400 Bad Request, transaction rolled back
curl -X POST http://localhost:8085/api/purchase/1/2
```

## Run the tests

```bash
./mvnw test
```

## Build a runnable jar

```bash
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar
```
