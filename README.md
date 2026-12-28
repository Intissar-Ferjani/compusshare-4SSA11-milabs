
# compusshare-4SSA11-milabs


## Docker

One `Dockerfile` per service (`Backend/<service>/Dockerfile`) and a single `docker-compose.yml` at the root.

### Run locally

1. Copy `Backend/user-service/.env.example` to `.env` and fill it in. Set `DOCKER_USER` to your Docker Hub username.
2. Build the `.jar` of each service (`mvn clean install`): the Dockerfiles copy it from `target/`.
3. First time only: `docker volume create campusshare-user_user-db-data` and `docker volume create campusshare-user_keycloak-data`.
4. Stop Eureka and the Gateway in IntelliJ (ports 8761 and 5000), then from the root:

```
docker compose --env-file Backend/user-service/.env up -d --build
```

| URL | Content |
|---|---|
| http://localhost:8761 | Eureka |
| http://localhost:5000/swagger-ui.html | All APIs, through the Gateway |
| http://localhost:15673 | RabbitMQ (guest / guest) |
| http://localhost:8180 | Keycloak |

Just after startup the Gateway answers 503 until the services are registered in Eureka.

### Docker Hub

```
docker login
docker compose --env-file Backend/user-service/.env build
docker compose --env-file Backend/user-service/.env push
```

### KillerCoda (Playgrounds > Ubuntu)

1. On the PC, copy the compose file without its `build:` lines (PowerShell):

```
(Get-Content docker-compose.yml) -notmatch '^\s+build:' | Set-Clipboard
```

2. In KillerCoda, paste it with `cat > docker-compose.yml`, then Enter and Ctrl+D. Then:

```
cat > .env <<'EOF'
DOCKER_USER=<your Docker Hub username>
DB_USERNAME=postgres
DB_PASSWORD=demo-base
KEYCLOAK_ADMIN_USERNAME=admin
KEYCLOAK_ADMIN_PASSWORD=demo-console
KEYCLOAK_CLIENT_SECRET=demo-client
INTERNAL_CLIENT_SECRET=demo-interne
APP_ADMIN_EMAIL=admin@campusshare.tn
APP_ADMIN_PASSWORD=demo-admin
EOF
mkdir -p Backend/user-service/keycloak
curl -o Backend/user-service/keycloak/campusshare-realm.json https://raw.githubusercontent.com/Intissar-Ferjani/compusshare-4SSA11-milabs/gateway-v3/Backend/user-service/keycloak/campusshare-realm.json
docker volume create campusshare-user_user-db-data
docker volume create campusshare-user_keycloak-data
free -h
docker compose up -d api-gateway user-service
docker ps
```

The whole stack needs about 6 GB of RAM and this first group about 2 GB. Add the others one by one if `free -h` allows it, for example `docker compose up -d catalogue-service`.

3. Test (wait about a minute):

```
curl -X POST http://localhost:5000/api/auth/login -H "Content-Type: application/json" -d '{"email":"admin@campusshare.tn","password":"demo-admin"}'
```

Then Traffic / Ports > Custom port > 8761 to see the services registered in Eureka.
