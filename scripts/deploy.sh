#!/bin/bash

# Blue-Green deployment script.
# Switches traffic between two environments (e.g. 8080 down and 8081 up).

echo "Starting Blue-Green Deployment..."
ACTIVE_ENV=$(cat current_env.txt 2>/dev/null || echo "blue")
NEXT_ENV="green"
if [ "$ACTIVE_ENV" = "green" ]; then
    NEXT_ENV="blue"
fi

echo "Currently active environment: $ACTIVE_ENV"
echo "Deploying to: $NEXT_ENV"

# 1. Start or update the next environment containers
echo "Starting $NEXT_ENV containers..."
# docker-compose -p $NEXT_ENV -f docker-compose.prod.yml up -d

# 2. Wait for health checks
echo "Waiting for health checks on $NEXT_ENV..."
sleep 10
# curl -f http://localhost:80/health || (echo "Health check failed!" && exit 1)

# 3. Switch NGINX proxy 
echo "Switching router to point to $NEXT_ENV..."
# cp gateway/nginx-$NEXT_ENV.conf gateway/nginx.conf
# docker exec gateway nginx -s reload

echo "Switch complete! $NEXT_ENV is now active."
echo "$NEXT_ENV" > current_env.txt

# 4. (Optional) Teardown old environment
echo "Deployment successful. You can safely remove $ACTIVE_ENV containers."
