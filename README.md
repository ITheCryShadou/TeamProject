# Spring Boot Exam Backend Template

Universal Java Spring Boot backend template for exam projects. The main domain object is called `Item`, so the same code can be quickly adapted to a Music Album Review App, Game Review App, Book Library App, Movie Review App, Product Catalog App, Restaurant Review App, Event Review App, and similar themes.

The project intentionally has no frontend. It is a REST API backend with authentication, authorization, database relations, filtering, validation, exceptions, and tests.

## Technologies

- Java 17
- Spring Boot 3
- Maven
- Spring Web
- Spring Security
- JWT
- Spring Data JPA
- Bean Validation
- H2 database by default
- PostgreSQL profile example
- Lombok
- JUnit 5, Mockito, MockMvc

Lombok dependency used in `pom.xml`:

```xml
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

## Package Structure

```text
src/main/java/com/example/template/
  TemplateApplication.java
  config/
    DataInitializer.java
  controller/
    AdminCategoryController.java
    AdminController.java
    AuthController.java
    CategoryController.java
    CommentController.java
    FavoriteController.java
    ItemController.java
    RatingController.java
  dto/
  entity/
  enums/
  exception/
  repository/
  security/
  service/
  specification/
```

## Database Structure

Main tables:

- `users`: application users with `username`, `email`, hashed `password`, `blocked`
- `roles`: `USER`, `ADMIN`
- `user_roles`: many-to-many relation between users and roles
- `items`: main records created by users
- `categories`: item categories
- `comments`: comments written by users on items
- `ratings`: item ratings, unique per user and item
- `favorites`: favorite items, unique per user and item

Important relations:

- one user has many items
- one item belongs to one user
- one item belongs to one category
- one item has many comments
- one user has many comments
- one user can rate many items
- one user can favorite many items

Statuses:

- `ACTIVE`
- `HIDDEN`
- `ARCHIVED`

## Environment Variables

JWT secret is not hardcoded in Java code or committed as a real secret. Set it before running:

PowerShell:

```powershell
$env:JWT_SECRET="change-this-to-a-long-secret-with-at-least-32-characters"
$env:JWT_EXPIRATION="86400000"
```

Bash:

```bash
export JWT_SECRET="change-this-to-a-long-secret-with-at-least-32-characters"
export JWT_EXPIRATION="86400000"
```

Optional:

```bash
SEED_DEMO_USERS=true
```

When demo users are enabled, the app creates:

- admin: `admin@example.com` / `admin123`
- user: `user@example.com` / `user123`

These are for local H2 exam testing only.

## How To Run

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

H2 console:

```text
http://localhost:8080/h2-console
```

H2 JDBC URL:

```text
jdbc:h2:mem:template_db
```

## PostgreSQL Example

Run with the `postgres` profile:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/template_db"
export DB_USERNAME="postgres"
export DB_PASSWORD="postgres"
export JWT_SECRET="change-this-to-a-long-secret-with-at-least-32-characters"
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

Windows:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/template_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="postgres"
$env:JWT_SECRET="change-this-to-a-long-secret-with-at-least-32-characters"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

## How To Test

```bash
./mvnw test
```

Windows:

```powershell
.\mvnw.cmd test
```

Included tests:

- `RatingServiceTest`: user cannot rate the same item twice
- `ItemServiceTest`: user cannot update another user's item
- `AuthControllerTest`: register endpoint returns `201 Created` and token JSON

## Main Endpoints

Auth:

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`

Items:

- `GET /api/items`
- `GET /api/items/{id}`
- `POST /api/items`
- `PUT /api/items/{id}`
- `DELETE /api/items/{id}`
- `GET /api/items/my`

Filtering, sorting, pagination for `GET /api/items`:

- `page`
- `size`
- `sortBy`
- `sortDirection`
- `categoryId`
- `userId`
- `status`
- `keyword`
- `minRating`
- `createdAfter`
- `createdBefore`

Example:

```text
GET /api/items?page=0&size=5&sortBy=createdAt&sortDirection=desc&keyword=classic&minRating=4
```

Categories:

- `GET /api/categories`
- `POST /api/admin/categories`
- `PUT /api/admin/categories/{id}`
- `DELETE /api/admin/categories/{id}`

Comments:

- `POST /api/items/{itemId}/comments`
- `PUT /api/comments/{commentId}`
- `DELETE /api/comments/{commentId}`

Ratings:

- `POST /api/items/{itemId}/ratings`
- `PUT /api/items/{itemId}/ratings`
- `GET /api/items/{itemId}/ratings/average`

Favorites:

- `POST /api/items/{itemId}/favorites`
- `DELETE /api/items/{itemId}/favorites`
- `GET /api/favorites/my`

Admin:

- `GET /api/admin/users`
- `PUT /api/admin/users/{id}/block`
- `PUT /api/admin/users/{id}/activate`
- `DELETE /api/admin/items/{id}`
- `PUT /api/admin/items/{id}/status`
- `GET /api/admin/statistics`

## Security Rules

Public:

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/items`
- `GET /api/items/{id}`
- `GET /api/categories`

Authenticated:

- create, update, archive own items
- comment items
- rate items
- add and remove favorites
- view own items and favorites

Admin only:

- `/api/admin/**`

JWT config:

```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration: ${JWT_EXPIRATION:86400000}
```

## Business Logic

- duplicate email and username are rejected during registration
- passwords are hashed with BCrypt
- blocked users cannot create items, comment, rate, or favorite
- users can update or delete only their own items
- admin can update or delete any item
- users can edit or delete only their own comments
- admin can delete inappropriate comments
- rating value must be from 1 to 5
- one user can rate the same item only once
- one user can favorite the same item only once
- average item rating is calculated from all ratings
- category cannot be deleted while it has active items
- admin can block and activate users
- admin can change item status
- admin can see simple statistics

## Request Examples

Register:

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "student",
  "email": "student@example.com",
  "password": "password123"
}
```

Login:

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "student@example.com",
  "password": "password123"
}
```

Create item:

```http
POST /api/items
Authorization: Bearer YOUR_TOKEN
Content-Type: application/json

{
  "title": "Example title",
  "description": "Example description",
  "categoryId": 1
}
```

Rate item:

```http
POST /api/items/1/ratings
Authorization: Bearer YOUR_TOKEN
Content-Type: application/json

{
  "value": 5
}
```

Change status as admin:

```http
PUT /api/admin/items/1/status
Authorization: Bearer ADMIN_TOKEN
Content-Type: application/json

{
  "status": "HIDDEN"
}
```

## How To Adapt To Another Theme

The safest exam strategy is to keep most backend infrastructure unchanged and rename only the domain words.

Usually rename:

- `Item` -> `Album`, `Game`, `Book`, `Movie`, `Product`
- `Category` -> `Genre`, `Type`, `Brand`
- `Comment` -> `Review` or keep `Comment`
- endpoint `/api/items` -> `/api/albums`, `/api/games`, `/api/books`
- `title` -> `albumTitle`, `gameTitle`, `bookTitle` only if the task asks for a very specific field name

Usually keep almost unchanged:

- Auth
- JWT security
- User
- Role
- Exceptions
- Rating
- Favorite
- basic Comment/Review logic

See `EXAM_ADAPTATION_GUIDE.md` for a step-by-step rename guide.

## Final Exam Checklist

Memorize:

- Controller -> Service -> Repository flow
- DTOs protect your API from exposing entities directly
- `@ManyToOne` is used on the table that stores the foreign key
- `@OneToMany(mappedBy = "...")` points back to the field name in the child entity
- `@PrePersist` and `@PreUpdate` fill `createdAt` and `updatedAt`
- `@RestControllerAdvice` handles errors globally
- JWT filter reads `Authorization: Bearer token`
- owner/admin checks belong in the service layer

Can copy almost without changes:

- security package
- exception package
- auth DTOs and AuthService
- user and role entities
- rating/favorite duplicate logic
- pagination/filtering structure

Must rename depending on the theme:

- `Item` files and class names
- `Category` name if the assignment uses Genre, Type, Brand, etc.
- endpoint paths
- fields like `title`, `description`, or extra fields such as `author`, `artist`, `releaseYear`

Minimum version if time is short:

- Auth with JWT
- User and Role
- Item and Category
- Comment or Rating
- owner-only update/delete rule
- admin block/change status rule
- simple filtering by category and keyword
- one service test for business logic
