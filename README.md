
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

The whole project needs about 6 GB of RAM and the playground has 2 GB, so only `moderation-service` runs there. Its image starts alone by default (`h2` profile: in-memory database, no Keycloak, Eureka or RabbitMQ).

```bash
docker pull intissar2ferjani/moderation-service:1.0
docker run -d -p 8082:8088 --name moderation1 intissar2ferjani/moderation-service:1.0
docker ps
```

Wait about 30 seconds, then test:

```bash
curl http://localhost:8082/api/badges
curl -X POST http://localhost:8082/api/badges -H "Content-Type: application/json" -d '{"name":"Expert","description":"Badge KillerCoda","threshold":10}'
curl http://localhost:8082/api/badges/1
```

In the browser: Traffic / Ports > Custom port > 8082, then add `/swagger-ui.html` to the URL.
