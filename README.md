# Epicode | Backend Programming | Tommaso Cavini

# SportMatch SpringBoot Project

SportMatch is a backend application to find people to play sport with. A player looks for a match near them and joins it, or creates a new one and waits for others to join. Pitch managers publish their pitches and submit the results, and players climb the ranking by winning competitive matches.

**Stack:** Java 21, Spring Boot 4, Spring Security with JWT, Spring Data JPA, PostgreSQL, GraphQL, Maven.

## Features

- Registration and login with JWT, and three roles with different permissions
- User profile with an image stored on Cloudinary
- Sports and formats managed by the admin (for example tennis 1VS1, futsal 5VS5)
- Pitches with a real address, converted to coordinates
- Friendly and competitive matches: create, join, leave, cancel
- Search for the closest matches
- Results, points and player ranking by sport and distance
- Emails to all the players when a match is full or cancelled
- GraphQL API next to the REST API

## Entities and relationships

| Entity                 | What it is                                                            | Relationships                                                             |
| ---------------------- | --------------------------------------------------------------------- | ------------------------------------------------------------------------- |
| `User`                 | Abstract parent of every account                                      | Many users to one `Location`, many-to-many with `Role` through `UserRole` |
| `Player`               | A user who plays, with ranking points                                 | Extends `User`                                                            |
| `PitchManager`         | A user who owns pitches                                               | Extends `User`, one manager to many pitches                               |
| `Role`, `UserRole`     | `PLAYER`, `MANAGER`, `ADMIN` and who has them                         | `UserRole` joins users and roles                                          |
| `Location`             | City, address, latitude, longitude                                    | Shared by users and pitches                                               |
| `Sport`, `SportFormat` | A sport and its formats, with team size and whether draws are allowed | One sport to many formats                                                 |
| `Pitch`                | A place to play one sport                                             | Many pitches to one manager, one location, one sport                      |
| `Match`                | Abstract parent of `FriendlyMatch` and `CompetitiveMatch`             | Many matches to one pitch, one format, one creator                        |
| `MatchPlayer`          | A player in a match, with team and points earned                      | Joins matches and players                                                 |

There are two inheritance hierarchies, with two strategies:

- **Users: `JOINED`**, because players and managers have different fields
- **Matches: `SINGLE_TABLE`**, because the two types are almost the same and are always searched together

## Endpoints

Every endpoint needs a token in the `Authorization: Bearer` header, except register and login.

**Auth**

| Endpoint              | Access | Description                     |
| --------------------- | ------ | ------------------------------- |
| `POST /auth/register` | Public | Registers a player or a manager |
| `POST /auth/login`    | Public | Returns the token               |

**Users**

| Endpoint                        | Access    | Description                                  |
| ------------------------------- | --------- | -------------------------------------------- |
| `GET /users/me`                 | Logged in | My profile                                   |
| `PUT /users/me`                 | Logged in | Updates my profile                           |
| `PATCH /users/me/profile-image` | Logged in | Uploads my image (`form-data`, field `file`) |
| `PUT /users/me/location`        | Logged in | Sets my address                              |

**Sports and formats**

| Endpoint                                                | Access    | Description               |
| ------------------------------------------------------- | --------- | ------------------------- |
| `GET /sports`, `GET /sports/{sportId}`                  | Logged in | Sports with their formats |
| `POST /sports`, `PUT` and `DELETE /sports/{sportId}`    | ADMIN     | Manages the sports        |
| `POST /sports/{sportId}/formats`                        | ADMIN     | Adds a format             |
| `PUT` and `DELETE /sports/{sportId}/formats/{formatId}` | ADMIN     | Manages a format          |

**Pitches**

| Endpoint                              | Access             | Description                                 |
| ------------------------------------- | ------------------ | ------------------------------------------- |
| `GET /pitches`                        | Logged in          | Search with `sport`, `city`, `page`, `size` |
| `GET /pitches/{pitchId}`              | Logged in          | One pitch                                   |
| `POST /pitches`                       | MANAGER            | Creates a pitch                             |
| `PUT` and `DELETE /pitches/{pitchId}` | Its manager, ADMIN | Manages a pitch                             |

**Matches**

| Endpoint                                              | Access                                | Description                                                  |
| ----------------------------------------------------- | ------------------------------------- | ------------------------------------------------------------ |
| `GET /matches`                                        | Logged in                             | Open matches, with `page` and `size`                         |
| `GET /matches/nearby`                                 | PLAYER                                | Closest matches I can join, with `sport`, `radiusKm`, `size` |
| `GET /matches/{matchId}`                              | Logged in                             | One match with its players                                   |
| `POST /matches/friendly`, `POST /matches/competitive` | PLAYER                                | Creates a match                                              |
| `PUT /matches/{matchId}`                              | Its creator                           | Changes date and duration, until someone joins               |
| `DELETE /matches/{matchId}`                           | Its creator, the pitch manager, ADMIN | Cancels the match                                            |
| `POST /matches/{matchId}/participants/me`             | PLAYER                                | Joins, with an optional `team` (`A` or `B`)                  |
| `DELETE /matches/{matchId}/participants/me`           | PLAYER                                | Leaves                                                       |
| `PATCH /matches/{matchId}/result`                     | The pitch manager                     | Submits the score                                            |

**Players**

| Endpoint               | Access    | Description                                    |
| ---------------------- | --------- | ---------------------------------------------- |
| `GET /players/ranking` | Logged in | Best players, with `sport`, `radiusKm`, `size` |

**GraphQL**

| Operation on `POST /graphql`                    | Access    |
| ----------------------------------------------- | --------- |
| Queries `me`, `match`, `openMatches`, `ranking` | Logged in |
| Mutation `joinMatch`                            | PLAYER    |

## Main rules

- Points in competitive matches: 2 for a win, 1 for a draw, 0 for a defeat. Friendly matches give no points
- A competitive match can require a minimum number of points to join
- A draw is accepted only if the format allows it
- A pitch can't have two matches at the same time
- Two players can't take the same last place: joining locks the match row in the database

## How it works

- **Structure:** controllers receive the requests, services contain the logic, repositories read and write the data. Entities never leave the services: the API uses DTOs
- **Security:** passwords are hashed with BCrypt. A custom filter checks the JWT on every request, and `@PreAuthorize` checks the role
- **Errors:** incoming data is validated on the DTOs, and one global handler returns every REST error in the same format
- **Queries:** JPA query methods, JPQL (filters, pages, aggregations) and one native SQL update for the points

| Third-party API           | What it does here                                                 |
| ------------------------- | ----------------------------------------------------------------- |
| Cloudinary                | Stores the profile images, we save the URL                        |
| Mailgun                   | Sends the emails, after the database commit and in the background |
| Nominatim (OpenStreetMap) | Turns an address into coordinates, used for every distance        |

### Environment variables

| Variable                                                               | Value                                                                            |
| ---------------------------------------------------------------------- | -------------------------------------------------------------------------------- |
| `SERVER_PORT`                                                          | Port of the app, for example `8080`                                              |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`                                 | PostgreSQL connection                                                            |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_NAME`, `ADMIN_SURNAME`         | Admin account created at the first start                                         |
| `JWT_SECRET`                                                           | Random text of at least 32 characters                                            |
| `NOMINATIM_CONTACT_EMAIL`                                              | Your email, required by the Nominatim usage policy                               |
| `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` | From the Cloudinary dashboard                                                    |
| `MAILGUN_BASE_URL`, `MAILGUN_DOMAIN`, `MAILGUN_API_KEY`                | From the Mailgun dashboard. A sandbox domain only sends to authorized recipients |

Without real Cloudinary and Mailgun keys the app still starts: only the image upload and the emails don't work.

## Test it with Postman

Import [`docs/sportmatch.postman_collection.json`](docs/sportmatch.postman_collection.json). It has one folder per model and one request per endpoint.

A complete example, from registration to ranking:

1. Register two players and a manager (`role` is `PLAYER` or `MANAGER`)
2. Log in and copy the `accessToken` into **Authorization > Bearer Token** of the next requests. Each user has their own token, valid for one hour
3. Each player uploads a profile image, for example [`docs/sample-profile-image.png`](docs/sample-profile-image.png), and sets their location
4. Get the sports and copy the id of Tennis and of its `1VS1` format
5. The manager creates a tennis pitch
6. Player 1 creates a competitive match on that pitch (`dateTime` looks like `2027-01-15T18:00:00`)
7. Player 2 finds it in the closest matches and joins it: the match is full and both receive an email
8. The manager submits the result
9. Get the ranking: the winner has 2 more points
