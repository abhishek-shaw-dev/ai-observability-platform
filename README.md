# OpsPilot AI

**AI-Powered Microservice Observability and Root Cause Analysis Platform**

OpsPilot AI is an intelligent observability platform designed to monitor distributed microservices, investigate production incidents, and identify potential root causes using AI.

## Project Vision

Connect application logs, distributed traces, metrics, deployment history, and source code to provide evidence-backed incident analysis.

The platform aims to answer:

- What went wrong?
- Which service is affected?
- Where did the exception occur?
- Which source file and method are involved?
- What is the likely root cause?
- What evidence supports the diagnosis?
- What should developers investigate next?

## Architecture Components

1. Business Microservices — Order, Inventory and Payment.
2. API Gateway — Centralized API routing.
3. Redis — Caching and performance optimization.
4. Kafka — Event-driven communication.
5. Observability — OpenTelemetry, OpenSearch, Jaeger, Prometheus and Grafana.
6. AI Agent — Python, FastAPI, LangGraph, RAG and Ollama.
7. MCP Servers — Source code, Git history and observability integrations.
8. Infrastructure — Docker, Kubernetes, Jenkins and Terraform.

## Technology Stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot, Maven |
| API Gateway | Spring Cloud Gateway |
| Database | PostgreSQL |
| Caching | Redis |
| Messaging | Apache Kafka |
| AI Backend | Python, FastAPI |
| LLM | Ollama |
| AI Orchestration | LangGraph |
| Retrieval | RAG, pgvector |
| Tool Integration | MCP |
| Observability | OpenTelemetry, OpenSearch, Jaeger |
| Metrics | Prometheus, Grafana |
| CI/CD | Jenkins, SonarQube |
| Containers | Docker |
| Orchestration | Kubernetes, kind |
| Cloud | AWS |
| Infrastructure as Code | Terraform |

## Repository Structure

```text
ai-observability-platform/
├── backend/
├── ai-agent/
├── mcp-servers/
├── infrastructure/
├── cicd/
├── observability/
├── knowledge-base/
├── documentation/
├── scripts/
├── README.md
└── .gitignore
```

## Development Strategy

The entire platform will first be developed and validated locally before migrating to AWS.

Development will follow a component-by-component approach, with automated testing, documentation, integration and validation at every stage.

## Project Status

**Phase 1: Local Development and Foundation**

Currently establishing the repository, development environment and architecture foundation.

## Long-Term Goal

Build a production-oriented AI observability assistant capable of performing revision-aware root cause analysis using real application evidence and the exact deployed source-code version.