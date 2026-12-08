# Bank Debit Card Service

Reactive microservice for debit-card issuance, account association, purchases and movements.

## Features

- Debit-card issuance linked to a primary bank account.
- Purchases and movement history.
- Blocking of cards affected by overdue credit debt.
- JWT authorization and Redis catalog cache.
- Kafka events for purchases and overdue-debt consumption.
- RxJava 3 controllers, MongoDB reactive persistence and OpenAPI generation.

## Run

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```
