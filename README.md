# RecipeHub – Spring Boot + MySQL

A full rewrite of the original Javalin / H2 / raw-JDBC project using:

| Original              | Replacement              |
|-----------------------|--------------------------|
| Javalin               | Spring Boot 3 (Tomcat)   |
| H2 (in-memory)        | MySQL 8                  |
| Raw JDBC              | Spring Data JPA          |
| Manual routing        | `@RestController`        |
| `AdminMiddleware`     | `AdminInterceptor` (fixed)|

---

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8 running locally

---

## Setup

### 1. Create the database

```sql
CREATE DATABASE recipehub;
```

### 2. Configure credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/recipehub?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD_HERE
```

### 3. Run the application

```bash
mvn spring-boot:run
```

The server starts on **http://localhost:8081**.

> On every start, `spring.jpa.hibernate.ddl-auto=create` drops and recreates
> all tables, and `data.sql` re-seeds them.  To keep data between restarts,
> change `ddl-auto` to `update` in `application.properties`.

---

## API Reference

### Authentication

| Method | Path        | Auth Required | Description                        |
|--------|-------------|---------------|------------------------------------|
| POST   | `/register` | None          | Register a new chef                |
| POST   | `/login`    | None          | Log in – returns Bearer token      |
| POST   | `/logout`   | Bearer token  | Invalidate current session         |

**Login example:**
```bash
curl -X POST http://localhost:8081/login \
  -H "Content-Type: application/json" \
  -d '{"username":"JoeCool","password":"redbarron"}'
```

### Recipes

| Method | Path            | Auth Required     | Description               |
|--------|-----------------|-------------------|---------------------------|
| GET    | `/recipes`      | None              | List / search recipes     |
| GET    | `/recipes/{id}` | None              | Get one recipe            |
| POST   | `/recipes`      | Bearer token      | Create recipe             |
| PUT    | `/recipes/{id}` | Bearer token      | Update recipe             |
| DELETE | `/recipes/{id}` | Admin Bearer token| Delete recipe             |

**Query params for GET /recipes:**

| Param         | Default | Description                         |
|---------------|---------|-------------------------------------|
| `name`        | –       | Non-paginated search (name/instructions) |
| `term`        | –       | Paginated search term               |
| `page`        | 1       | Page number (1-based)               |
| `pageSize`    | 10      | Items per page                      |
| `sortBy`      | name    | Field to sort by                    |
| `sortDirection`| asc   | `asc` or `desc`                     |

### Ingredients

| Method | Path                 | Auth Required      | Description                |
|--------|----------------------|--------------------|----------------------------|
| GET    | `/ingredients`       | None               | List / search ingredients  |
| GET    | `/ingredients/{id}`  | None               | Get one ingredient         |
| POST   | `/ingredients`       | Admin Bearer token | Create ingredient          |
| PUT    | `/ingredients/{id}`  | Admin Bearer token | Update ingredient          |
| DELETE | `/ingredients/{id}`  | Admin Bearer token | Delete ingredient          |

---

## Seed Data

| Chef (id) | Username      | Admin |
|-----------|---------------|-------|
| 1         | JoeCool       | No    |
| 2         | CharlieBrown  | No    |
| 3         | RevaBuddy     | No    |
| 4         | ChefTrevin    | **Yes** |

Admin credentials: `ChefTrevin` / `trevature`

---

## Bug Fixes vs Original

| Original bug | Fix applied here |
|---|---|
| `createRecipe` called `ps.setInt(3, null)` → NPE | Author loaded via `chefRepository.findById()` before save |
| `AdminMiddleware` joined all token keys into one string → broke with multiple sessions | `AdminInterceptor` reads the Authorization header token directly |
| `fetchRecipeById` had inverted token-check logic | Simplified: GET /recipes/{id} is public |
| Paginated search only matched `name`, not `instructions` | Both variants search `name OR instructions` uniformly |
| Original used "UPDATE"/"CREATE" as HTTP method names in admin check | Fixed to use correct "PUT"/"POST" HTTP method names |

---

## Project Structure

```
src/main/java/com/revature/
├── RecipeHubApplication.java
├── config/
│   └── WebConfig.java            ← CORS + interceptor registration
├── controller/
│   ├── AuthenticationController.java
│   ├── IngredientController.java
│   └── RecipeController.java
├── dto/
│   └── PageResponse.java         ← matches original Page<E> JSON shape
├── model/
│   ├── Chef.java
│   ├── Ingredient.java
│   ├── Recipe.java
│   └── RecipeIngredient.java
├── repository/
│   ├── ChefRepository.java
│   ├── IngredientRepository.java
│   ├── RecipeIngredientRepository.java
│   └── RecipeRepository.java
├── security/
│   └── AdminInterceptor.java     ← replaces AdminMiddleware
└── service/
    ├── AuthenticationService.java
    ├── ChefService.java
    ├── IngredientService.java
    └── RecipeService.java
```
