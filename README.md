# Multi AI Agent Platform

A Java 21 and Spring Boot customer support system built with **LangChain4j** (`langchain4j-agentic`). It coordinates specialized sub-agents under a central `SupervisorAgent`, sharing context through `AgenticScope`, querying MySQL via `@Tool` methods, and pausing high-risk actions for **Human-in-the-Loop (HITL)** approval.

## Overview

The platform automates multi-step support workflows with built-in human oversight:
1. **Supervisor Routing:** Inspects incoming user prompts and delegates tasks dynamically.
2. **Order Lookup:** Retrieves customer order records from MySQL.
3. **Refund Policy Check:** Evaluates eligibility against stored policy rules.
4. **Shipment Tracking:** Fetches live carrier, tracking ID, and hub location updates.
5. **Human-in-the-Loop (HITL) Governance:** Pauses execution for manual approval on high-value refunds, policy exceptions, or ambiguous escalations before resuming.
6. **Response Synthesis:** Compiles shared context into a clear customer reply.

---

## 🏗️ Architecture

The platform combines a core **Agent-Tool Execution Loop** with **Supervisor-Driven Orchestration** and **Human-in-the-Loop** checkpoints.

<img width="1672" height="941" alt="Modern AI Agent Architecture Flowchart" src="https://github.com/user-attachments/assets/b600f1a5-3b27-4e5b-b427-e5ff60656526" />

<img width="1672" height="941" alt="LangChain4j Multi-Agent Workflow Diagram" src="https://github.com/user-attachments/assets/bb4871b2-91e0-4ceb-9427-67db41f64058" />

<img width="1937" height="812" alt="AgenticScope Refund Workflow Infographic" src="https://github.com/user-attachments/assets/4de57057-9b28-470f-90c2-fbae4cfe2bed" />

### 1. Core Agent-Tool Execution Loop
* **Application & Agent:** Accepts the user prompt and passes it into LangChain4j.
* **LangChain4j & LLM:** Sends the prompt alongside `@Tool` schemas to the model.
* **Tool Execution & Approval:** Executes database queries or pauses for human sign-off when a guarded tool requires approval, then returns the outcome to the model.

### 2. Supervisor Orchestration, `AgenticScope` & Human-in-the-Loop
`SupervisorAgent` dynamically plans which sub-agents to run while reading and updating shared keys inside **`AgenticScope`**:
* `request`: Initial customer prompt.
* `orderDetails`: Order record queried from `orders`.
* `refundDecision`: Policy evaluation result from `refund_policy`.
* `shippingDetails`: Carrier, tracking number, hub location, and delivery estimate from `shipment_tracking`.
* `humanApprovalStatus`: Reviewer decision (`PENDING`, `APPROVED`, or `REJECTED`) and reviewer notes for escalated actions.
* `finalResponse`: Final message returned to the user.

#### Execution Steps:
1. **User Prompt:** A query arrives at `/api/ai-support/supervisor` and initializes `request` in `AgenticScope`.
2. **Supervisor Planning:** `SupervisorAgent` analyzes intent and invokes only the required sub-agents.
3. **Order Lookup (`OrderAgent`):** Calls `OrderTools` to read `orders` in MySQL and stores `orderDetails`.
4. **Refund Check (`RefundAgent`):** Calls `RefundTools` against `refund_policy` and writes `refundDecision`.
5. **Shipment Tracking (`ShippingAgent`):** Calls `ShippingTools` against `shipment_tracking` and writes `shippingDetails`.
6. **Human-in-the-Loop Checkpoint:** When a refund exceeds threshold limits, hits an exception rule, or triggers `@Tool(requiresApproval = true)`, execution suspends and awaits human review; once approved or rejected, `humanApprovalStatus` updates in `AgenticScope` and the workflow resumes.
7. **Response Generation (`ResponseAgent`):** Combines all accumulated state keys—including any human reviewer outcome—into `finalResponse`.

---

## 🛠️ Tech Stack

* **Language:** Java 21
* **Framework:** Spring Boot & Spring Data JPA
* **AI Framework:** [LangChain4j](https://github.com) (`langchain4j-open-ai`, `langchain4j-agentic`)
* **Database:** MySQL 8 (`orders`, `refund_policy`, `shipment_tracking`)
* **Governance & Patterns:** `SupervisorAgent`, `AgenticScope` shared state, and Human-in-the-Loop (`requiresApproval` / approval callbacks)

---

## 🚀 Getting Started

### Prerequisites
* JDK 21 or higher
* Maven
* Running MySQL Server (`agentic` database)
* API key for an OpenAI-compatible provider (e.g., Groq, OpenAI, Gemini, or local Ollama)

### Setup & Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com
   cd Multi-AI-Agent-Platform
