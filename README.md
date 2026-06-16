# nanoLink - URL Shortener & Analytics API

A clean, beginner-friendly, and high-performance URL shortener and click analytics REST API service built using **Java (Spring Boot)**, **JPA (Hibernate)**, and **PostgreSQL**.

---

## 🚀 Features
- **URL Shortening:** Converts long URLs into unique 6-character short codes (e.g., `7YrvxD`).
- **Instant Redirection:** Performs HTTP `302 Found` redirects to the original destination.
- **Click Tracking:** Records visitor metadata (click timestamp, IP address, User-Agent browser, and Referrer website) for every click.
- **Analytics API:** Fetches detailed usage statistics and click logs for any shortened URL.
- **Conflict Free Ports:** Configured to run on port `8085` (Server) and port `5433` (PostgreSQL) to avoid conflicts with other local projects.

---

## 🛠️ Tech Stack
- **Core Platform:** Java 17 + Spring Boot 4.x
- **Persistence:** Spring Data JPA (Hibernate ORM)
- **Database:** PostgreSQL 15
- **Local Environment:** Docker Compose

---

## ⚙️ How to Setup and Run Locally

### Prerequisites
Make sure you have the following installed:
- **Java 17** (or higher)
- **Docker & Docker Compose**

### Step 1: Start the PostgreSQL Database
Open a terminal in the root directory of the project and run:
```bash
docker compose up -d
```
*This starts a PostgreSQL database container mapping to port `5433` on your host machine.*

### Step 2: Run the Spring Boot App
Compile and start the Spring Boot web application:
```bash
./mvnw spring-boot:run
```
*The server will boot up and listen for requests at `http://localhost:8085`.*

---

## 📡 REST API Documentation & Examples

### 1. Shorten a URL
Generates a short code for a given long URL.

- **Endpoint:** `POST /api/shorten`
- **Content-Type:** `application/json`
- **Request Body:**
  ```json
  {
    "longUrl": "https://www.wikipedia.org"
  }
  ```
- **Example Command:**
  ```bash
  curl -X POST http://localhost:8085/api/shorten \
       -H "Content-Type: application/json" \
       -d '{"longUrl": "https://www.wikipedia.org"}'
  ```
- **Response (`200 OK`):**
  ```json
  {
    "id": 1,
    "longUrl": "https://www.wikipedia.org",
    "shortCode": "7YrvxD",
    "createdAt": "2026-06-16T12:01:10.159949",
    "expiresAt": null
  }
  ```

---

### 2. Redirect to Original URL
Resolves the short code and performs a redirection, logging the visit metadata.

- **Endpoint:** `GET /{shortCode}`
- **Example Command:**
  ```bash
  curl -i http://localhost:8085/7YrvxD
  ```
- **Response (`302 Found`):**
  ```http
  HTTP/1.1 302 Found
  Location: https://www.wikipedia.org
  Content-Length: 0
  ```

---

### 3. Retrieve Link Analytics
Fetches overall click counts and logs containing visitor details.

- **Endpoint:** `GET /api/analytics/{shortCode}`
- **Example Command:**
  ```bash
  curl http://localhost:8085/api/analytics/7YrvxD
  ```
- **Response (`200 OK`):**
  ```json
  {
    "totalClicks": 1,
    "clicks": [
      {
        "clickedAt": "2026-06-16T12:01:17.179",
        "ipAddress": "127.0.0.1",
        "userAgent": "curl/8.7.1",
        "referrer": null
      }
    ]
  }
  ```
