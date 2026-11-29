# E-commerce Microservices — Training Project

A learning project: Spring Boot microservices with PostgreSQL, Kafka, RabbitMQ and CI/CD.
Each service is its own Spring Boot app with its own database.

| Service | Port | Database |
|---|---|---|
| product-service | 8181 | `product_db` |

## Requirements
- JDK 21+
- Docker (for Postgres and for the tests, which use Testcontainers)

## 1. Start the database
```bash
cp infra/.env.example infra/.env
docker compose -f infra/docker-compose.yml up -d
```
Postgres runs on `localhost:5433` (not 5432) and creates all service databases on its first start.

## 2. Run a service
The app needs `DB_USERNAME` and `DB_PASSWORD`, with the same values as `POSTGRES_USER` / `POSTGRES_PASSWORD` in `infra/.env`.

**IntelliJ:** run `ProductServiceApplication` and add the two variables under *Environment variables*.

**Terminal:**
```bash
export DB_USERNAME=postgres DB_PASSWORD=postgres
./mvnw -pl services/product-service spring-boot:run
```

Try it:
```bash
curl -i -X POST localhost:8181/products -H 'Content-Type: application/json' -d '{"name":"Laptop","price":1299.99}'
curl -i localhost:8181/products
```

## 3. Build and test
```bash
./mvnw verify                                        # everything
./mvnw -pl services/product-service -am verify       # one service
```
Docker must be running: the tests start their own throwaway Postgres container.

## 4. Look into the database
```bash
docker exec -it infra-db-1 psql -U postgres -d product_db
```
Inside `psql` (end SQL statements with `;`):

| Command | Does |
|---|---|
| `\dt` | List tables |
| `\d products` | Show a table's columns and constraints |
| `select * from products;` | Show the rows |
| `\c inventory_db` | Switch database |
| `\q` | Quit |

## 5. Stop
```bash
docker compose -f infra/docker-compose.yml stop    # stop, keep data
docker compose -f infra/docker-compose.yml down -v # remove container AND data
```
