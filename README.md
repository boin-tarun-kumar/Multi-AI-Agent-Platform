# Multi AI Agent Platform

A Java 21 and Spring Boot multi-agent support system powered by **LangChain4j** (`langchain4j-agentic`). It routes customer queries through a `SupervisorAgent` and specialized sub-agents backed by shared state (`AgenticScope`) and MySQL tool integrations.

## Overview

The platform coordinates specialized AI agents under a central supervisor to automate customer service requests:
1. **Supervisor Orchestration:** Analyzes the user request and dynamically decides which specialized agents to invoke.
2. **Order Lookup:** Queries customer order records from MySQL.
3. **Refund Evaluation:** Checks order statuses against stored refund policy rules.
4. **Shipment Tracking:** Fetches live carrier, tracking number, and transit location updates.
5. **Response Synthesis:** Combines shared context into a single clear customer answer.


---

## 🏗️ Architecture

The system operates in two layers: the core **Agent-Tool Execution Loop** and the **Supervisor-Driven Multi-Agent Architecture**.

<img width="1672" height="941" alt="Modern AI Agent Architecture Flowchart" src="https://github.com/user-attachments/assets/b600f1a5-3b27-4e5b-b427-e5ff60656526" />


<img width="1672" height="941" alt="LangChain4j Multi-Agent Workflow Diagram" src="https://github.com/user-attachments/assets/bb4871b2-91e0-4ceb-9427-67db41f64058" />


### 1. Core Agent-Tool Execution Flow
* **Application & Agent:** Receives the user prompt and passes it to LangChain4j.
* **LangChain4j & LLM:** Bundles the prompt with available **Tool Definitions** and sends them to the Large Language Model (LLM).
* **Tool Execution:** When the LLM decides an action is needed, it issues a **Tool Request**. The system executes the underlying business logic/database query and returns the result to the LLM to formulate a response.

### 2. Supervisor Orchestration & Shared State (`AgenticScope`)
Instead of relying on a rigid sequential workflow, **`SupervisorAgent`** acts as an intelligent planner that inspects the incoming request and invokes only the required sub-agents. All agents communicate and share context through a centralized state container called **`AgenticScope`**, which tracks:
* `request`: The initial user prompt.
* `orderDetails`: Order data fetched from the `orders` table in MySQL.
* `refundDecision`: The eligibility outcome evaluated from `refund_policy`.
* `shippingDetails`: Carrier, tracking number, hub location, and estimated delivery fetched from `shipment_tracking`.
* `finalResponse`: The formatted message returned to the user.

#### Execution Steps:
1. **User Prompt:** The user submits a query to `/api/ai-support/supervisor`, which stores `request` in `AgenticScope`.
2. **SupervisorAgent (`SupervisorPlanner`):** Evaluates the intent of `request` and dynamically routes tasks to the relevant sub-agents (`OrderAgent`, `RefundAgent`, `ShippingAgent`, `ResponseAgent`).
3. **OrderAgent:** Invokes **`OrderTools`** to query the MySQL `orders` table and saves `orderDetails` into `AgenticScope`.
4. **RefundAgent:** Reads `orderDetails` from `AgenticScope`, invokes **`RefundTools`** to check the `refund_policy` table, and saves `refundDecision`.
5. **ShippingAgent:** Invokes **`ShippingTools`** to query the `shipment_tracking` table for live transit details and saves `shippingDetails`.
6. **ResponseAgent:** Reads the accumulated context (`request`, `orderDetails`, `refundDecision`, `shippingDetails`) from `AgenticScope`, crafts `finalResponse`, and returns it to the user.


---

## 🛠️ Tech Stack

* **Language:** Java 21
* **Framework:** Spring Boot & Spring Data JPA
* **AI Framework:** [LangChain4j](https://github.com)
* **Database:** MySQL (Order data) & Refund Policy DB
* **Architecture Pattern:** Multi-Agent System with Shared State (`AgenticScope`)

---

## 🚀 Getting Started

### Prerequisites
* JDK 21 or higher
* Maven or Gradle
* MySQL Server running locally or remotely
* An API key for your LLM provider (e.g., OpenAI, Gemini, Ollama)

### Setup & Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com
   cd langchain4j-multi-agent-refund
   ```

2. **Configure Environment Variables**
   Set your LLM API key and database credentials:
   ```bash
   export LLM_API_KEY="your-api-key"
   export DB_URL="jdbc:mysql://localhost:3306/orders_db"
   export DB_USER="root"
   export DB_PASSWORD="your-password"
   ```

3. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run # Or run your main application class
   ```

---

