# CookBook

> A desktop recipe manager for households: browse and rate recipes, plan the week's dinners,
> generate a shopping list and share recipes with other users.

| Login with the recipe of the day | Home |
| --- | --- |
| ![Login page](docs/login.png) | ![Home page](docs/home.png) |

| Browse | Recipe |
| --- | --- |
| ![Browse page](docs/browse.png) | ![Recipe page](docs/recipe.png) |

CookBook is a JavaFX application backed by a MySQL database. The code base covers the full path from SQL schema to UI, with more than 30 screens.

## Features

**Recipes**

- Browse all recipes, search by name, filter by tag or ingredient, and sort
- Recipe page with ingredients, instructions, cooking time and tags
- Scale the ingredient amounts up and down for more portions
- Create recipes with ingredients, units, tags and an optional picture
- Rate recipes with one to five stars and see the average rating
- Comment on recipes; edit or delete your own comments
- Mark favourites and find them on a separate page

**Planning**

- Weekly dinner lists: assign a starter, main course and dessert to each day
- Shopping list generated from the ingredients of a selected week

**Social**

- Share a recipe with another user together with a message
- Inbox with conversation threads per recipe and unread indicators

**Other**

- A recipe of the day on the login page
- Admin panel for creating, editing and deleting users
- Built-in help pages

## Tech stack

Java 17 · JavaFX 21 (FXML, CSS) · MySQL 8 with JDBC · Gradle · JUnit 5

## Getting started

### Requirements

- JDK 17 or newer
- A running MySQL 8 (or MariaDB) server

Gradle and JavaFX are downloaded by the included Gradle wrapper.

### Database

The application creates its own schema (`cookbook`), tables and sample data on first start. It
only needs an account that is allowed to create a database. By default it connects to
`localhost:3306` as `root` with the password `root`; override this with environment variables:

| Variable | Default |
| --- | --- |
| `COOKBOOK_DB_URL` | `jdbc:mysql://localhost:3306/` |
| `COOKBOOK_DB_USER` | `root` |
| `COOKBOOK_DB_PASSWORD` | `root` |

A quick way to get a matching server is Docker:

```bash
docker run --name cookbook-db -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 -d mysql:8
```

### Run

```bash
./gradlew run
```

On Windows use `gradlew.bat run`. Press Enter to skip the start animation.

### Sample accounts

| Username | Password | Role |
| --- | --- | --- |
| `jackson1` | `password1` | user |
| `johnny1995` | `password2` | user |
| `Tarrent50` | `password4` | user |
| `jane35` | `password3` | admin |

### Tests

```bash
./gradlew test
```

## Architecture

```text
src/main/java/cookbook/
├── Cookbook.java            # entry point: prepares the database, starts JavaFX
├── SplashScreen.java        # start animation
├── ButtonEvents.java        # navigation between pages
├── Images.java              # loading of bundled and user-provided images
├── *Controller.java         # one controller per FXML view
└── backend/
    ├── Connect.java         # shared JDBC connection, configured from the environment
    ├── DataConnection.java  # prepared-statement helpers for queries and updates
    ├── Database.java        # schema and sample data, created idempotently
    ├── PasswordHasher.java  # PBKDF2 password hashing
    └── *.java               # data access per feature: recipes, users, ratings,
                             #   messages, weekly dinners, shopping list
src/main/resources/
├── cookbook/*.fxml          # views
├── css/style.css            # application stylesheet
└── images/                  # icons, help screenshots and sample recipe pictures
```

The UI follows the usual JavaFX split: an FXML file describes each view, a controller class
handles its events, and the controllers talk to the database only through the classes in
`backend`.

### Data model

```text
users ──< rating >── recipe ──< recipe_ingredients >── ingredient
  │                    │                 └──────────── measurement
  ├──< user_favs >─────┤
  ├──< comments >──────┤──< recipe_tags >── tags
  ├──< recipes_sent >──┤──  recipe_desc, recipe_img, daily_special
  └──< weekly_dinner ──< dinner (starter, main, dessert → recipe)
             └────────< shopping_list >── ingredient, measurement
```

### Security

- All SQL goes through prepared statements.
- Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes (210,000 iterations) and compared in
  constant time.
- Database credentials are read from the environment instead of being fixed in the code.

## Limitations

- The window has a fixed size of 1280×720 and the layout does not scale.
- Database calls run on the JavaFX application thread, so the UI waits for each query.
- The data access classes return JDBC result sets to the controllers; a domain model with a
  repository layer would decouple the two.
- Automated tests cover password hashing only; the UI was tested by hand.
