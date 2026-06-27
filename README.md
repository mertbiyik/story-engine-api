# 🐉 Story Engine API (Text-Based RPG Backend)

A powerful, N-Tier architecture Spring Boot backend for creating and playing interactive text-based RPG stories. 

This project goes beyond simple "choose your own adventure" games by implementing a dynamic **Stat & Inventory System**. Choices can be locked behind stat requirements (e.g., "Sanity >= 50") or item requirements (e.g., "Needs a Key"), and making choices can dynamically alter the player's health, wealth, and inventory.

## 🚀 Features

- **JWT Authentication:** Secure stateless authentication with Spring Security.
- **Dynamic RPG Engine:**
  - **Player Stats:** Track Health, Sanity, Gold, etc., across sessions.
  - **Inventory System:** Loot, consume, or require items to progress.
  - **Choice Requirements & Consequences:** Complex branching narratives based on character state.
- **Admin Panel:** Complete CRUD API to design stories, nodes (scenes), choices, and their RPG effects.
- **Global Exception Handling:** Clean, uniform JSON error responses across the entire application using `@ControllerAdvice`.
- **Swagger Documentation:** Auto-generated interactive API docs via SpringDoc OpenAPI.

## 🛠️ Tech Stack

- **Java 17** & **Spring Boot 3**
- **Spring Data JPA** & **Hibernate**
- **Spring Security** & **JJWT** (JSON Web Tokens)
- **PostgreSQL** (Database)
- **Lombok** (Boilerplate reduction)
- **Maven** (Build Tool)

---

## 🗺️ Entity Relationship (ER) Diagram

```mermaid
erDiagram
    USER ||--o{ PLAYER_SESSION : has
    STORY ||--o{ PLAYER_SESSION : played_in
    STORY ||--o{ NODE : contains
    NODE ||--o{ CHOICE : has_choices
    NODE ||--o{ PLAYER_SESSION : current_scene
    CHOICE ||--o{ CHOICE_REQUIREMENT : restricted_by
    CHOICE ||--o{ CHOICE_CONSEQUENCE : results_in
    CHOICE }|--|| NODE : next_scene
    PLAYER_SESSION ||--o{ PLAYER_STAT : tracks
    PLAYER_SESSION ||--o{ PLAYER_INVENTORY : owns

    USER {
        Long id PK
        String username
        String email
        String password
        String role
    }
    STORY {
        Long id PK
        String title
        String description
    }
    NODE {
        Long id PK
        String sceneText
        Boolean isEnding
    }
    CHOICE {
        Long id PK
        String choiceText
    }
    CHOICE_REQUIREMENT {
        Long id PK
        String requiredStat
        Integer minimumValue
        String requiredItem
    }
    CHOICE_CONSEQUENCE {
        Long id PK
        String statToModify
        Integer modifierValue
        String itemToGive
        String itemToRemove
    }
    PLAYER_SESSION {
        Long id PK
        Boolean active
        LocalDateTime createdAt
    }
    PLAYER_STAT {
        Long id PK
        String statName
        Integer statValue
    }
    PLAYER_INVENTORY {
        Long id PK
        String itemName
        Integer quantity
    }
```

---

## 🏃‍♂️ Getting Started

### Prerequisites
- JDK 17+
- PostgreSQL Server running on `localhost:5432`

### Setup Database
Create a database in PostgreSQL named `story_engine`:
```sql
CREATE DATABASE story_engine;
```

Update `src/main/resources/application.properties` with your PostgreSQL credentials:
```properties
spring.datasource.username=postgres
spring.datasource.password=123456
```

### Run the Application
You can run the application directly via Maven:
```bash
./mvnw spring-boot:run
```

**Auto-Seeding:** If the database is empty on startup, the `DataSeeder` component will automatically inject a playable demo story ("Kayıp Tapınak Macerası") and two users (`admin`/`admin123` and `oyuncu`/`oyuncu123`).

---

## 📖 API Documentation (Swagger)

Once the application is running, you can explore and test all API endpoints via the Swagger UI:

👉 **[http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)**

### How to use Swagger with JWT:
1. Use the `/api/auth/login` endpoint to log in (e.g., as `oyuncu` / `oyuncu123`).
2. Copy the `token` from the response.
3. Click the **"Authorize"** button at the top of the Swagger UI.
4. Paste your token (just the token string, no need to type "Bearer") and click Authorize.
5. You can now test secured endpoints like `/api/story/start/{storyId}`!

---

## 🎮 Sample Game Flow

**1. Start the Story**
`POST /api/story/start/1`
```json
{
  "text": "Karanlık bir mağaranın girişindesin. Yerde bir meşale var.",
  "isEnding": false,
  "sessionId": 1,
  "playerStats": {
    "HEALTH": 100,
    "SANITY": 100,
    "GOLD": 0
  },
  "playerInventory": {},
  "availableChoices": [
    {
      "id": 1,
      "text": "Meşaleyi alıp mağaraya gir",
      "locked": false
    }
  ]
}
```

**2. Make a Choice**
`POST /api/story/choose/1?sessionId=1`
```json
{
  "text": "Meşaleyi aldın ve içeri girdin. Karşına iki kapı çıktı.",
  "isEnding": false,
  "sessionId": 1,
  "playerStats": {
    "HEALTH": 100,
    "SANITY": 100,
    "GOLD": 0
  },
  "playerInventory": {
    "MEŞALE": 1
  },
  "availableChoices": [
    {
      "id": 2,
      "text": "Sol kapıdan ilerle",
      "locked": false
    }
  ]
}
```
*Notice how the inventory now contains "MEŞALE".*

---

## 👨‍💻 Author

Developed as an advanced backend architecture portfolio project showcasing object-oriented game logic intertwined with standard web MVC and security patterns.
