# BloodMatch - Real-Time Emergency Blood Donation System

BloodMatch is an event-driven, microservices-style backend application designed to instantly connect hospitals with nearby eligible blood donors during critical emergencies. 

## Tech Stack
* **Backend:** Java, Spring Boot, Spring Security (JWT)
* **Database:** MySQL (Relational persistence & Pessimistic Locking)
* **Caching & Search:** Redis (Geo-Spatial Indexing)
* **Message Broker:** RabbitMQ (Asynchronous Event Queuing)
* **Real-Time Delivery:** WebSockets (STOMP Protocol)
* **Containerization:** Docker & Docker Compose
* **Frontend Dashboard:** HTML, Vanilla JS, Leaflet.js

---

## How to Run the Project Locally

**1. Start the Infrastructure**
Ensure Docker Desktop is running, then execute the following command in the root directory to spin up MySQL, Redis, RabbitMQ, MailHog, and the Spring Boot application:
```bash
docker-compose up -d --build
```

**2. Local Access Links**
Once the containers have successfully started, you can access the various components of the system using these links:

* 🟢 **Swagger UI (API Testing):** [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)
* 📧 **MailHog (Email Inbox):** [http://localhost:8025](http://localhost:8025)
* 🗺 **Hospital Dashboard (Live Tracking):** Open `hospital-dashboard.html` in your web browser.

---

## Testing the System
1. Open **Swagger UI** and register/login as a Hospital.
2. Register at least two Donors, set their blood groups via their profiles, and update their GPS locations.
3. Use the Hospital account to send a `POST` request to `/api/emergencies` requesting a specific blood type.
4. Open **MailHog** to view the dispatched HTML emails.
5. Open the **Hospital Dashboard** and connect using your Hospital ID.
6. Click the "Accept" button in the MailHog emails to trigger the one-click fulfillment process and watch the donor pins drop onto the live WebSocket map!

## Shutting Down
To safely stop the application and destroy the containers without draining your battery:
```bash
docker-compose down
```
