# Healthcare Management System By Pranav Rustogi

This project implements a secure, scalable, and reactive microservice ecosystem designed to manage doctor and patient interactions, covering user authentication, role-based access control (RBAC), appointment management, and asynchronous notifications.

The system is built on a modern Java/Spring Boot stack on microservice architecture and utilizes Docker for containerization and deployment.

---

## 1. System Architecture

The ecosystem is comprised of 7 core microservices orchestrated by a central API Gateway. This architecture ensures high availability, scalability, and clear separation of concerns.

| Icon | Service Name | Description                                                                                                               |
| :--- | :--- |:--------------------------------------------------------------------------------------------------------------------------|
| 🔑 | **Authentication Service** | Handles client sign-up, login, and JWT generation (containing user role). Connects to PostgreSQL.                         |
| 🚪 | **Gateway Service** | Single entry point. Handles request routing, security, and enforces Role-Based Access Control (RBAC) based on JWT claims. |
| 🩺 | **Doctor Service** | Manages doctor profiles and related operations. Connects to PostgreSQL.                                                   |
| ❤️ | **Patient Service** | Manages patient profiles and related operations. Connects to PostgreSQL.                                                  |
| 🗓️ | **Appointment Service** | Handles appointment creation, modification, and publishes events to a Kafka Producer.                                     |
| 📨 | **Notification Service** | Subscribes to Kafka events as a Consumer to trigger notifications via mail.                                               |
| 📊 | **Admin Service** | Monitors the operational status and health of all other running services in the ecosystem via Actuator endpoints.         |

---

## 2. Access and Security Flow (RBAC)

Access to services is strictly controlled by user roles, enforced by the **Gateway Service** using JWT claims.

| Role | Description | Accessible Services |
| :--- | :--- | :--- |
| **ROLE\_ADMIN** | Grants access to **ALL** application services. This role is for system administrators who need full control and visibility. | Doctor, Patient, Appointment |
| **ROLE\_DOCTOR** | Grants access to the Doctor Service and the Appointment Service. This role allows doctors to manage their profile and interact with appointments. | Doctor, Appointment |
| **ROLE\_PATIENT** | Grants access to the Patient Service and the Appointment Service. This role allows patients to manage their profile and book appointments. | Patient, Appointment |

---

## 3. Technology Stack

The ecosystem relies on a modern, robust, and scalable set of technologies:

* **Core Framework:** Java / Spring Boot
* **API Gateway:** Spring Cloud Gateway
* **Database:** PostgreSQL
* **Asynchronous Messaging:** Apache Kafka
* **Security:** JWT (JSON Web Tokens)
* **Containerization:** Docker & Docker Compose
* **Build Tool:** Maven
* **Monitoring:** Spring Boot Admin

---

## 4. Prerequisites & Setup Guide

### Required Tools

* Java 17
* Maven
* Docker Desktop
* Docker Compose (if not bundled with Docker Desktop)

### Configure Email Functionality

To enable the Notification Service to send emails, update the following environment variables in your `docker-compose.yml` file with your mail server credentials:

* `MAIL_SERVER_USERNAME`
* `MAIL_SERVER_PASSWORD`

### Step 1: Start the System

Run the following command from the project's root directory to build and start all services using Docker Compose:

```bash
docker compose up --build