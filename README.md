# Mini CRM: Lead & Pipeline Management System

A CRM for managing accounts, contacts and deals through a sales pipeline
(Lead, Qualified, Won/Lost), with role-based access for admins and sales reps.

**Status:** in progress (database schema and backend skeleton done).

## Tech Stack

React, Java 21, Spring Boot, Spring Security (JWT), PostgreSQL

## Database Design

```mermaid
erDiagram
    USERS ||--o{ ACCOUNTS : owns
    USERS ||--o{ DEALS : owns
    USERS ||--o{ ACTIVITIES : logs
    ACCOUNTS ||--o{ CONTACTS : has
    ACCOUNTS ||--o{ DEALS : has
    CONTACTS |o--o{ DEALS : "primary contact"
    DEALS ||--o{ ACTIVITIES : has
```

Schema: [`db/schema.sql`](db/schema.sql). Foreign keys are indexed for joins, and
`(owner_id, stage)` and `LOWER(name)` indexes support the pipeline view and search.

## Running Locally

Requirements: JDK 21+, Maven 3.9+, PostgreSQL 16+

```bash
psql -U postgres -c "CREATE USER crm_user WITH PASSWORD 'crm_pass';"
psql -U postgres -c "CREATE DATABASE minicrm OWNER crm_user;"
psql -U crm_user -d minicrm -f db/schema.sql

cd backend
# copy application-local.properties.example to application-local.properties
mvn spring-boot:run
```