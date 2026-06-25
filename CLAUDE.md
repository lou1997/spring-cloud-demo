# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Spring Cloud microservices demo with standalone Spring Boot applications. Each service is in its own directory with its own `pom.xml`.

## Architecture

The demo implements core Spring Cloud components:

- **Eureka**: Service registry at `localhost:8000`
- **Spring Cloud Config Server**: Distributed configuration at `localhost:8001` (uses GitHub repo: `goodrain-apps/spring-cloud-demo`)
- **Feign**: Declarative REST client for service-to-service communication
- **Hystrix**: Circuit breaker pattern for resilience (consumer-Hystrix and consumer-Hystrix-dashboard)
- **Zuul**: API gateway at `localhost:8888` for routing requests

## Services

| Service | Port | Purpose |
|---------|------|---------|
| Eureka | 8000 | Service discovery registry |
| Config Server | 8001 | Centralized configuration management |
| Config Client | 8002 | Example client consuming remote config |
| Producer | 9000 | Service producer with REST API |
| Consumer | 9001 | Service consumer using Feign client |
| Consumer-Hystrix | 9001 | Consumer with Hystrix circuit breaker enabled |
| Consumer-Hystrix-Dashboard | 8084 | Hystrix monitoring dashboard |
| Zuul Gateway | 8888 | API gateway routing `/producer/**` to `http://localhost:9000/` |

## Configuration

- All services use Spring Cloud Dalston.RELEASE (Spring Boot 1.5.3)
- Config repository: `config-repo/` contains `neo-config-{profile}.properties` files
- Dev/prod/test profiles supported via `spring.cloud.config.profile`
- Each service connects to Eureka for service discovery

## Building and Running

Each service is independent. Build and run from its directory:

```bash
cd <service-directory>
mvn clean package
java -jar target/<artifact-id>-0.0.1-SNAPSHOT.jar
```

## Key Configuration Files

- `config-repo/neo-config-{profile}.properties`: Centralized configuration files
- `src/main/resources/application.properties`: Service-specific configuration
- `src/main/resources/bootstrap.properties`: Config client bootstrap (only for config-git-client)
- `src/main/resources/application.yml`: Spring Cloud Config server configuration

## Service Communication Patterns

- **Producer** (`spring-cloud-producer`): REST service on port 9000 with `/hello/{name}` endpoint
- **Consumer**: Uses Feign client (`HelloRemote`) to call producer by service name
- **Consumer-Hystrix**: Same as Consumer but with Hystrix fallback (`HelloRemoteHystrix`)
- **Config Client**: Reads `neo.hello` property from Config Server and exposes `/hello` endpoint
