# Pricing Service (Spring Boot)

A **time-based pricing service** built using **Spring Boot** that loads pricing data from a **TSV file**, stores it **in-memory**, and provides **fast price lookups** based on SKU and time-window validation.

---

## 📌 Problem Statement

You are given a **TSV (Tab-Separated Values)** file containing SKU-wise prices that are valid only within specific time windows.

```text
SkuID	      StartTime	EndTime	Price
u00006541	10:00	10:15	101
i00006111	10:02	10:05	100
u00006541	10:05	10:10	99
t12182868	14:00	15:00	92
```
### ✅ Requirements

* Upload and parse TSV files
* Store pricing data in-memory for fast access
* Provide an API to fetch price by SKU and optional time
* Detect active price windows
* Handle overlapping time windows
* Apply shortest window wins rule
* Return "NOT SET" when no valid price exists
* Follow TDD (Test Driven Development)
---
## 🧱 Tech Stack

- **Java 17**
- **Spring Boot 3.x**
- **JUnit 5**
- **Mockito**
- **Springdoc OpenAPI (Swagger)**
---
## 📂 Project Structure

```
src/
├── main/
│   ├── java/com/subha/pricingservice/
│   │   ├── PricingServiceApplication.java
│   │   ├── controller/
│   │   │   └── PricingController.java
│   │   ├── service/
│   │   │   └── PricingService.java
│   │   ├── repository/
│   │   │   └── PricingRepository.java
│   │   └── model/
│   │       └── PriceEntry.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/subha/pricingservice/
        ├── service/
        │   └── PricingServiceTest.java
        └── controller/
            └── PricingControllerTest.java

```
---
## 📖 Swagger UI

Swagger is enabled for easy API visibility and testing.

![Swagger UI Screenshot](images/pricingservice.png)

---

## ▶️ How to Run the Application

### Step 1: Build

```bash
mvn clean install
```

### Step 2: Run

```bash
mvn spring-boot:run
```

---

## 🧠 Key Learnings

* TSV file parsing in Spring Boot
* Efficient in-memory data modeling
* Time-window based business logic
* Conflict resolution using shortest-duration strategy
* Writing clean, testable Spring Boot services

---

## 👤 Author

**Suvodip Patra**  
B.Tech CSE | Java & Spring Boot  
GitHub: https://github.com/subha-idk

---
