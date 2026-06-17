# MIGRATION.md

Migration of the **Spring Boot Data JPA Transaction** sample
([vivek075/SpringBootDataJpaTransaction](https://github.com/vivek075/SpringBootDataJpaTransaction))
to a standard **Quarkus** application, preserving exact feature parity.

The application exposes a single purchase endpoint that debits a customer's
balance and records an order inside one transaction. If the customer cannot
afford the product, an `InsufficientFundsException` is thrown and the database
transaction is rolled back so no balance change or order is persisted.

---

## Quarkus extensions used

| Extension (Maven artifact)              | Purpose                                                                 | Replaces (Spring)                          |
| --------------------------------------- | ----------------------------------------------------------------------- | ------------------------------------------ |
| `quarkus-rest`                          | JAX-RS / RESTEasy Reactive REST layer                                   | `spring-boot-starter-web` (`@RestController`) |
| `quarkus-hibernate-orm-panache`         | Hibernate ORM with Panache (Repository pattern) + JTA transactions      | `spring-boot-starter-data-jpa`             |
| `quarkus-jdbc-h2`                       | In-memory H2 JDBC driver                                                | `com.h2database:h2`                        |
| `quarkus-arc`                           | CDI (ArC) dependency injection container                               | Spring DI (`@Service`, `@Autowired`)       |
| `quarkus-junit5` + `rest-assured` (test)| Integration testing of the REST endpoints                              | `spring-boot-starter-test`                 |

> Note: `quarkus-arc` and Jakarta Transactions (JTA) are pulled in transitively
> by the Panache extension; `quarkus-arc` is declared explicitly for clarity.

---

## Annotation / concept mapping

| Concern                | Spring Boot                                   | Quarkus (Jakarta EE / MicroProfile)                     |
| ---------------------- | --------------------------------------------- | ------------------------------------------------------- |
| Routing                | `@RestController`, `@RequestMapping`, `@PostMapping`, `@PathVariable` | `@Path`, `@POST`, `@PathParam` (JAX-RS)        |
| Response               | `ResponseEntity<String>`                      | `jakarta.ws.rs.core.Response`                           |
| DI scope               | `@Service`                                    | `@ApplicationScoped`                                    |
| Injection              | `@Autowired`                                  | `@Inject`                                               |
| Repositories           | `interface … extends JpaRepository<T, ID>`    | `class … implements PanacheRepository<T>` (`@ApplicationScoped`) |
| Lookup by id           | `repo.findById(id)` → `Optional`              | `repo.findByIdOptional(id)` → `Optional`                |
| Save                   | `repo.save(entity)` / `repo.saveAll(list)`    | `repo.persist(entity)`                                  |
| Transactions           | `org.springframework…@Transactional`          | `jakarta.transaction.Transactional` (JTA)               |
| Persistence annotations| `javax.persistence.*`                         | `jakarta.persistence.*`                                 |
| Startup data seeding   | `CommandLineRunner` bean                       | CDI observer of `StartupEvent`                          |
| Config                 | `application.properties` (`spring.*`)         | `application.properties` (`quarkus.*`, MicroProfile Config) |

---

## Most significant technical challenge

The most significant challenge was correctly preserving **transaction rollback
semantics** across two different transaction managers. In the original app,
Spring's `@Transactional` rolls back automatically on unchecked exceptions.
Quarkus uses Jakarta Transactions (JTA), where `jakarta.transaction.Transactional`
also rolls back on `RuntimeException` by default — but only if the transactional
boundary is actually a CDI-managed method invoked through a proxy. The subtlety
is that with Panache, simply mutating a managed entity (e.g. `customer.setBalance(...)`)
schedules an UPDATE that is flushed at commit; if the exception escapes the
`@Transactional` method *before* commit, that flush never happens and the debit
is discarded. Getting this right meant ensuring the balance check, the entity
mutation, and the order creation all live inside the *same* `@Transactional`
service method, and that `InsufficientFundsException` extends `RuntimeException`
so JTA treats it as a rollback trigger rather than a commit-and-continue case.

A secondary challenge was the ecosystem-wide `javax.*` → `jakarta.*` namespace
change (Jakarta EE 9+) and the move from Spring Data's *interface-only*
repositories to Panache's *concrete `@ApplicationScoped` classes*. The mapping is
clean once the pattern is clear, but it touches every persistence and DI import
in the codebase. The integration test (`PurchaseResourceTest`) was added to prove
parity: the first purchase (Laptop, 80) against a balance of 100 succeeds and
leaves 20; the second purchase (Phone, 50) fails with HTTP 400 and the rollback
guarantees the balance is untouched.

---

## Command to run in development mode

```bash
./mvnw quarkus:dev
```

On Windows:

```bash
mvnw.cmd quarkus:dev
```

The application starts on **http://localhost:8085** (matching the original
Spring `server.port=8085`).

### Try it

```bash
# Successful purchase (Laptop, price 80, balance 100 -> 20). Returns 200.
curl -X POST http://localhost:8085/api/purchase/1/1

# Insufficient funds (Phone, price 50, remaining balance 20). Returns 400, transaction rolled back.
curl -X POST http://localhost:8085/api/purchase/1/2
```
