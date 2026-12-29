# FakeStore Product Service

A Spring Boot REST API for managing products, with import from [FakeStore API](https://fakestoreapi.com).

Java 17, Spring Boot 3.5, Spring Data JPA, Bean Validation, H2 (default) or MySQL, Maven.

## Run

    mvn spring-boot:run

Needs JDK 17+ and Maven (or open the folder in IntelliJ and run `CatalogApplication`).

The API runs at http://localhost:8080. Data is saved in the `data/` folder.

To use MySQL instead, set `DB_PASSWORD` (and `DB_USERNAME` if it is not `root`), then:

    mvn spring-boot:run -Dspring-boot.run.profiles=mysql

## Endpoints

| Method | Path | Purpose | Success |
|---|---|---|---|
| POST | /api/v1/products | Create | 201 |
| GET | /api/v1/products | Get all, paginated | 200 |
| GET | /api/v1/products/{id} | Get by id | 200 |
| PUT | /api/v1/products/{id} | Update | 200 |
| DELETE | /api/v1/products/{id} | Delete | 204 |
| GET | /api/v1/fakestore/products | List FakeStore products | 200 |
| GET | /api/v1/fakestore/products/{id} | One FakeStore product | 200 |
| POST | /api/v1/fakestore/import/{id} | Save one into the database | 201 |
| POST | /api/v1/fakestore/import | Save all, skipping existing titles | 200 |

Pagination parameters: `pageNo` (default 0), `pageSize` (default 5, max 50), `sortBy`
(id, title, price, category, createdAt), `sortDir` (asc, desc), `category` (optional filter).

## Request body

    {
      "title": "Desk Lamp",
      "price": 899,
      "description": "LED lamp",
      "category": "home",
      "image": "https://example.com/lamp.png"
    }

`title`, `price` and `category` are required. Titles are unique.

## Errors

`GlobalExceptionHandler` returns RFC 9457 problem details:
400 invalid input, 404 not found, 405 wrong method, 409 duplicate title,
502 FakeStore unreachable, 500 unexpected error.

## Testing

- Automated: `mvn test`
- Postman: start the app, import `postman/catalog.postman_collection.json`, and run the collection.
