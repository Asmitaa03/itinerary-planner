# Itinerary Planner

A full-stack web application for planning trips with personalized tour package recommendations based on user preferences (budget, duration, accommodation, destination).

## Tech Stack

- **Backend:** Java 21, Spring Boot 3.4, Spring Security, Spring Data MongoDB
- **Frontend:** Vaadin 24 (Flow)
- **Database:** MongoDB
- **Build:** Maven

## Features

- **User authentication** — Registration and login with BCrypt password hashing; session-based auth
- **User preferences** — Set budget range, trip duration, accommodation type, and destination to get tailored recommendations
- **Tour package recommendations** — Filter packages by budget (with tolerance), duration, accommodation, and trip type
- **Place recommendations** — Cosine similarity on preference vectors over 40+ Indian destinations (beach, cultural, adventure, etc.)
- **Custom trip builder** — Select interests (beach, cultural, adventure, etc.) and get recommended places for a custom itinerary
- **AI Smart Suggest** — Describe your ideal trip in plain language; OpenAI suggests budget, duration, accommodation, and destination (optional; requires API key)
- **Explore live places** — OpenTripMap API integration: pick a destination and load real POIs (attractions, restaurants, etc.) with details (optional; requires free API key)

## Prerequisites

- **Java 21**
- **Maven 3.6+**
- **MongoDB** running locally on `localhost:27017` (or set `spring.data.mongodb.uri` in `application.properties`)

## How to Run

1. Start MongoDB (e.g. `mongod` or your local MongoDB service).
2. From the project root:

   ```bash
   ./mvnw spring-boot:run
   ```

   On Windows:

   ```bash
   mvnw.cmd spring-boot:run
   ```

3. Open [http://localhost:8080](http://localhost:8080) in a browser.

## Configuration

- **MongoDB:** Default URI is `mongodb://localhost:27017/itinerary_planner`. Override with `spring.data.mongodb.uri` or environment variables.
- **Port:** Default is 8080. Set `PORT` env var to change (e.g. `PORT=9090`).
- **AI Smart Suggest (optional):** Set `OPENAI_API_KEY` to your [OpenAI API key](https://platform.openai.com/api-keys). On the Preferences page, use "Describe your ideal trip" and click "Get AI suggestions" to fill preferences from natural language. If unset, the feature is disabled.
- **Explore live places (optional):** Set `OPENTRIPMAP_API_KEY` to your [OpenTripMap API key](https://opentripmap.io/product) (free). On the Custom Trip page, use "Explore live places (OpenTripMap)" to load real points of interest for a city (e.g. Goa, Manali). If unset, the feature is disabled.
- **API keys:** Use environment variables or `application.properties`; do not commit keys.

## Project Structure

- `src/main/java/.../views/` — Vaadin UI views (Login, Register, Dashboard, Preferences, Custom Trip, My Trips)
- `src/main/java/.../service/` — Business logic (Auth, User, TourPackage, Place, UserPreferences)
- `src/main/java/.../repositories/` — Spring Data MongoDB repositories
- `src/main/java/.../model/` — Domain entities (User, UserPreferences, TourPackage, Place)
- `src/main/java/.../config/` — Spring configuration (e.g. Security)
- `src/main/java/.../controllers/` — REST controllers (e.g. auth)

## License

This project is for portfolio/educational use.
