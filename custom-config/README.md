# Custom Config Service (Spring Boot)

A Spring Boot application that reads a **custom text-based configuration file**, stores configuration **section-wise in memory**, and exposes **REST APIs** to retrieve configuration details in **JSON format**.

---

## 📌 Problem Statement

You are provided with a configuration file in the following format:

```text
'''' START '''''

Gateway
endpoint = https://xyz.in
certurl = https://cloud.internalportal.com
download loc = /home/user/temp

CXO
endpoint = http://internal.cxo.com
redirect url =
broker = http://cxobroker.in
topic = test_cxo_topic, test_cxo_topic_1

Order Service
broker = https://orbroker.in
topic = test_os_topic_1, test_os_topic_2

'''' END ''''
```

### ✅ Requirements

- Read the configuration file from a given file path
- Store all section-wise configuration in memory for efficient retrieval
- Create a Spring Boot API that accepts a section name and returns details in JSON format
- If a key has multiple values (comma-separated), return them as a JSON array
- Follow TDD (Test Driven Development)
- Push the code to GitHub

---

## ✨ What This Project Does

- **Reads** custom configuration file from the file system
- **Parses** and stores configuration section-wise
- **Supports** both single-value and multi-value (comma-separated) properties
- **Exposes REST APIs** to:
  - Fetch configuration by section name
  - Fetch all available sections
  - Load configuration dynamically at runtime
- **Fully tested** using JUnit 5 & MockMvc
- **API documentation** available via Swagger UI

---

## 🔥 Extra Enhancements (Beyond Requirement)

- Clean layered architecture (Controller → Service → Loader)
- Thread-safe in-memory storage using `ConcurrentHashMap`
- Swagger / OpenAPI integration
- Auto-load configuration on application startup
- Graceful handling of invalid or missing files
- DTO-based API responses
- Comprehensive unit and controller tests

---

## 🧱 Tech Stack

- **Java 17**
- **Spring Boot 3.x**
- **JUnit 5**
- **Mockito**
- **MockMvc**
- **Lombok**
- **Springdoc OpenAPI (Swagger)**

---

## 📂 Project Structure

```
src/main/java
 └── com.subha.customconfig
     ├── controller/
     ├── service/
     ├── loader/
     ├── dto/
     └── CustomConfigApplication.java

src/test/java
 └── com.subha.customconfig
     ├── controller/
     ├── service/
     └── loader/
```

---


## 🧪 Testing (TDD)

Unit tests written following TDD principles

**Test coverage includes:**

- Configuration file parsing
- Section detection
- Multi-value key handling
- Invalid file scenarios
- Controller layer tests using MockMvc

**All tests pass successfully** ✅

---

## 📖 Swagger UI

Swagger is enabled for easy API visibility and testing.

![Swagger UI Screenshot](images/customConfig.png)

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

### Step 3: Optional Configuration

Add to `src/main/resources/application.properties`:

```properties
config.file.path=config.txt
```

---

## 🧠 Key Learnings

- Custom configuration file parsing without YAML/JSON
- Efficient in-memory data storage
- Test-driven development in Spring Boot

---

## 👤 Author

**Suvodip Patra**  
B.Tech CSE | Java & Spring Boot  
GitHub: https://github.com/subha-idk

---

