# 🏡 Real Estate Property Listings Portal

A full-stack web application for browsing, managing, and bookmarking real estate property listings. Developed as a collaborative university group project (**WD16**) at the Sri Lanka Institute of Information Technology (SLIIT).

---

## 🚀 Overview

The **Real Estate Property Listings Portal** provides a platform where users can register, manage their profiles, browse available properties, and save their favorite listings for quick access.

### 👤 My Contribution
As part of the development team, I was responsible for designing and implementing the **Favorite Management Backend Module**, including:
- **`Favorite` Entity** & **`FavoriteCategory` Enum** for data modeling.
- **`FavoriteRepository`** using Spring Data JPA for database operations.
- **`FavoriteService`** handling business logic for adding, retrieving, and removing saved properties.
- **`FavoriteController`** exposing endpoints to connect the frontend with the backend.

---

## 🛠️ Tech Stack

- **Backend:** Java, Spring Boot, Spring Data JPA, Spring Security
- **Frontend:** HTML5, Thymeleaf, CSS3
- **Database:** PostgreSQL
- **Build Tool:** Maven (`mvnw` wrapper included)

---

## ✨ Key Features

- **User Authentication & Profiles:** Registration, login, profile viewing/editing, password changes, and user management.
- **Property Listings:** Structured management and viewing of real estate properties.
- **Favorites System:** Users can save, categorize, and manage their favorite property listings.
- **Database Integration:** Persistent relational data storage powered by PostgreSQL.

---

## 📁 Project Structure

```text
├── db/                         # Database scripts / schemas
├── src/
│   ├── main/
│   │   ├── java/               # Spring Boot controllers, services, repositories & models
│   │   └── resources/
│   │       ├── templates/      # Thymeleaf HTML frontend pages (login, register, profile, etc.)
│   │       └── static/         # Static assets (CSS, JS, images)
│   └── test/                   # Unit and integration tests
├── DATABASE_SETUP.md           # Step-by-step PostgreSQL setup guide
└── pom.xml                     # Maven dependencies & project configuration
