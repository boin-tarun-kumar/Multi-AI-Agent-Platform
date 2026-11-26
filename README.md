# Multi AI Agent Refund Workflow

A Java-based multi-agent AI system built with **LangChain4j** that automates customer order lookups and refund evaluations using shared state management (`AgenticScope`) and tool execution.

<img width="1672" height="941" alt="Modern AI Agent Architecture Flowchart" src="https://github.com/user-attachments/assets/b600f1a5-3b27-4e5b-b427-e5ff60656526" />


<img width="1672" height="941" alt="LangChain4j Multi-Agent Workflow Diagram" src="https://github.com/user-attachments/assets/76d4aa68-e004-4ff0-b5e0-963300e33f54" />

## 📖 Overview

This project demonstrates how to orchestrate multiple specialized AI agents in Java to solve a multi-step business process:
1. **Retrieving order details** from a relational database.
2. **Evaluating refund eligibility** against company refund policies.
3. **Generating a final response** tailored to the user's request.

---

## 🏗️ Architecture

The system operates in two layers: the core **Agent-Tool Execution Loop** and the **Multi-Agent Orchestration Workflow**.

### 1. Core Agent-Tool Execution Flow
* **Application & Agent:** Receives the user prompt and passes it to LangChain4j.
* **LangChain4j & LLM:** Bundles the prompt with available **Tool Definitions** and sends them to the Large Language Model (LLM).
* **Tool Execution:** When the LLM decides an action is needed, it issues a **Tool Request**. The system executes the underlying business logic/database query and returns the result to the LLM to formulate a response.

### 2. Multi-Agent Workflow (`AgenticScope`)
All agents communicate and share context through a centralized state container called **`AgenticScope`**, which tracks:
* `request`: The initial user prompt.
* `orderDetails`: Order data fetched from MySQL.
* `refundDecision`: The eligibility outcome based on policy rules.
* `finalResponse`: The formatted message returned to the user.

#### Workflow Steps:
1. **User Prompt:** The user submits a refund request, which is stored as `request` in `AgenticScope`.
2. **OrderAgent:** Reads the request, invokes the **Order Tool** to query the **MySQL** database, and saves the retrieved `orderDetails` back into `AgenticScope`.
3. **RefundAgent:** Reads `orderDetails` from `AgenticScope`, calls the **Refund Tool** to check against the **Refund Policy DB**, and stores the resulting `refundDecision`.
4. **ResponseAgent:** Reads the accumulated context (`request`, `orderDetails`, `refundDecision`) from `AgenticScope`, crafts the `finalResponse`, and delivers it to the **User**.

---

## 🛠️ Tech Stack

* **Language:** Java 17+
* **AI Framework:** [LangChain4j](https://github.com)
* **Database:** MySQL (Order data) & Refund Policy DB
* **Architecture Pattern:** Multi-Agent System with Shared State (`AgenticScope`)

---

## 🚀 Getting Started

### Prerequisites
* JDK 17 or higher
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

## 💡 Example Usage

**Input (`request`):**
> "Hi, I'd like to request a refund for my order #1024. The item arrived damaged."

**Internal Execution:**
1. `OrderAgent` fetches Order `#1024` from MySQL -> saves `orderDetails`.
2. `RefundAgent` checks damage policy in Refund Policy DB -> approves refund -> saves `refundDecision`.
3. `ResponseAgent` compiles the final message.

**Output (`finalResponse`):**
> "Hello! I have reviewed your order #1024. Since the item arrived damaged, your request meets our refund policy criteria. Your refund has been approved and will be processed back to your original payment method within 3–5 business days."

---

