# Exam Adaptation Guide

This project is intentionally generic. During the exam, first make the backend work with `Item`, then rename it to the required theme only if you have enough time.

## Core Rename Map

Generic template names:

- `Item` -> `Album`, `Game`, `Book`, `Movie`, `Product`, `Restaurant`, `Event`
- `Category` -> `Genre`, `Type`, `Brand`, `Cuisine`, `Location`
- `Comment` -> `Review` or keep `Comment`
- `Rating` -> usually keep `Rating`
- `Favorite` -> usually keep `Favorite`

## Music Album Review App

Rename:

- `Item` -> `Album`
- `Category` -> `Genre`
- `title` -> `albumTitle` if required
- `description` -> `description`
- add `artist` if the task asks who created the album
- add `releaseYear` if the task asks for year

Likely endpoint:

```text
/api/albums
```

Files usually renamed:

- `Item.java` -> `Album.java`
- `ItemRepository.java` -> `AlbumRepository.java`
- `ItemService.java` -> `AlbumService.java`
- `ItemController.java` -> `AlbumController.java`
- `ItemCreateRequest.java` -> `AlbumCreateRequest.java`
- `ItemUpdateRequest.java` -> `AlbumUpdateRequest.java`
- `ItemResponse.java` -> `AlbumResponse.java`
- `ItemFilterRequest.java` -> `AlbumFilterRequest.java`
- `ItemSpecification.java` -> `AlbumSpecification.java`

## Game Review App

Rename:

- `Item` -> `Game`
- `Category` -> `Genre`
- `title` -> `gameTitle` if required
- add `platform` if required
- add `releaseYear` if required

Likely endpoint:

```text
/api/games
```

Keep:

- user auth
- ratings
- favorites
- comments/reviews
- admin status logic

## Book Library App

Rename:

- `Item` -> `Book`
- `Category` -> `Genre`
- `title` -> `bookTitle` if required
- add `author`
- add `isbn` only if the task asks for it

Likely endpoint:

```text
/api/books
```

Book-specific example fields:

```java
private String author;
private Integer publicationYear;
```

## Movie Review App

Rename:

- `Item` -> `Movie`
- `Category` -> `Genre`
- `title` -> `movieTitle` if required
- add `director`
- add `releaseYear`

Likely endpoint:

```text
/api/movies
```

## Product Catalog App

Rename:

- `Item` -> `Product`
- `Category` -> `Category` or `Brand`
- `title` -> `name`
- add `price`
- add `stockQuantity` if required

Likely endpoint:

```text
/api/products
```

For price, use `BigDecimal`, not `double`:

```java
private BigDecimal price;
```

## Files Usually Need Renaming

Main domain files:

- `entity/Item.java`
- `repository/ItemRepository.java`
- `service/ItemService.java`
- `controller/ItemController.java`
- `dto/ItemCreateRequest.java`
- `dto/ItemUpdateRequest.java`
- `dto/ItemResponse.java`
- `dto/ItemFilterRequest.java`
- `specification/ItemSpecification.java`

Search for:

```text
Item
item
items
/api/items
```

Replace carefully:

```text
Album
album
albums
/api/albums
```

Do not blindly replace inside words. Use IDE rename when possible.

## Files Usually Do Not Need Much Change

These are generic and can almost always stay:

- `security/*`
- `exception/*`
- `entity/AppUser.java`
- `entity/Role.java`
- `enums/RoleName.java`
- `dto/RegisterRequest.java`
- `dto/LoginRequest.java`
- `dto/AuthResponse.java`
- `service/AuthService.java`
- `controller/AuthController.java`
- `entity/Rating.java`
- `entity/Favorite.java`
- `repository/RatingRepository.java`
- `repository/FavoriteRepository.java`
- `service/RatingService.java`
- `service/FavoriteService.java`

## Fast Exam Strategy

If you have very little time, do this first:

1. Create entities: `AppUser`, `Role`, `Item`, `Category`, `Comment`, `Rating`.
2. Create repositories for each entity.
3. Implement auth: register, login, JWT filter.
4. Implement item CRUD with owner check.
5. Implement rating rule: one rating per user and item.
6. Implement admin endpoints: block user, change item status.
7. Add `GlobalExceptionHandler`.
8. Add one service test for an important business rule.
9. Write README endpoint list.

Only after that, rename `Item` to the exam theme.

## What To Explain To The Teacher

Use this explanation:

```text
The backend is layered. Controllers only receive HTTP requests and return DTOs.
Services contain the business logic, for example owner/admin checks and duplicate rating checks.
Repositories only communicate with the database using Spring Data JPA.
Security uses JWT, so login returns a token and protected endpoints require Authorization: Bearer token.
The main entity is Item, which can be renamed to Album, Game, Book or another exam theme.
```

## Common Mistakes To Avoid

- Do not put password in response DTOs.
- Do not store plain text passwords.
- Do not check permissions only in frontend.
- Do not expose entity objects directly if DTOs are available.
- Do not let a normal user update another user's item.
- Do not let the same user rate the same item twice.
- Do not hardcode the JWT secret in Java code.
- Do not forget `@Valid` on controller request bodies.
- Do not forget `@NotBlank`, `@NotNull`, `@Min`, `@Max` in DTOs.
- Do not forget `ROLE_` prefix in Spring Security authorities.
