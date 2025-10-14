# 🏦 Forage: JP Morgan Software Engineering Job Simulation

This project implements the **Midas Core System** — a Spring Boot–based financial transaction processor that integrates with **Kafka**, an **H2 Database**, and an **Incentive REST API** to simulate enterprise-level transaction workflows at JP Morgan.

---

## ⚙️ Overview

**Midas Core** is the central component that:
- Receives, validates, and records financial transactions
- Integrates with:
  - **Kafka** for event streaming  
  - **H2 Database** for persistence  
  - **REST API** for incentives  

**Tech Stack:**  
`Spring Boot` • `Kafka` • `H2 Database (JPA)` • `RestTemplate` • `Java`

---

## 🧩 Key Tasks

### **1️⃣ Kafka Integration**
- Implemented a `TransactionListener` to consume and deserialize `Transaction` events from a Kafka topic.
- Enabled asynchronous, decoupled communication between frontend and backend services.

### **2️⃣ H2 Database Integration**
- Configured **H2 in-memory database** with JPA.
- Validated and recorded transactions ensuring:
  - Sender and recipient exist
  - Sender has sufficient balance  
- Designed `TransactionRecord` entity with many-to-one relationships to `UserRecord`.

### **3️⃣ Incentive REST API Integration**
- Integrated **Incentive API** (`http://localhost:8080/incentive`) to calculate and apply rewards for valid transactions.
- Used `RestTemplate` to post serialized `Transaction` objects and process the JSON response.
- Updated recipient balances with incentive amounts while keeping sender balances unchanged.

### **4️⃣ REST Controller**
- Exposed a `/balance` endpoint that:
  - Responds to GET requests  
  - Accepts `userId` as a query parameter  
  - Returns a serialized `Balance` object  
- Runs alongside Kafka listener and database services on port **33400**.

---

## 🚀 How to Run

1. **Clone the repository**
   ```bash
   git clone https://github.com/vagabond-systems/forage-midas
   cd forage-midas