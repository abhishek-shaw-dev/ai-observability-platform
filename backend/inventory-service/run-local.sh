
#!/bin/bash

set -e

# Load local environment variables
set -a
source .env
set +a

# Start Inventory PostgreSQL container if stopped
docker start opspilot-inventory-postgres 2>/dev/null || true

# Start Spring Boot application
./mvnw spring-boot:run
