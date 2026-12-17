
#!/bin/bash

set -e

# Load environment variables
set -a
source .env
set +a

# Start PostgreSQL if it is stopped
docker start opspilot-order-postgres 2>/dev/null || true

# Start Spring Boot
./mvnw spring-boot:run
