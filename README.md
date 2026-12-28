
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

The whole project needs about 6 GB of RAM and the playground has 2 GB, so `moderation-service` is the only business service deployed there.

#### Alone (port 8082)

Its image starts alone by default (`h2` profile: in-memory database, no Keycloak, Eureka or RabbitMQ).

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

In the browser: Traffic / Ports > Custom port > 8082, then add `/swagger-ui.html` after `.com`.

#### Through the Gateway (port 5000)

Same service behind the Gateway, with Eureka and Keycloak (about 1.2 GB of RAM). Use a new session, and paste the blocks one at a time.

1. Prepare:

```bash
docker network create campus
mkdir -p keycloak
curl -s -o keycloak/campusshare-realm.json https://raw.githubusercontent.com/Intissar-Ferjani/compusshare-4SSA11-milabs/gateway-v3/Backend/user-service/keycloak/campusshare-realm.json
chmod -R a+rX keycloak
J="-Xmx128m -XX:+UseSerialGC -XX:TieredStopAtLevel=1"
```

2. Start Keycloak and Eureka (demo passwords only):

```bash
docker run -d --name keycloak --network campus -p 8180:8180 -v "$PWD/keycloak:/opt/keycloak/data/import:ro" -e KC_HTTP_PORT=8180 -e KC_HOSTNAME=http://localhost:8180 -e JAVA_OPTS_KC_HEAP="-Xms64m -Xmx256m" -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=demo-console -e KEYCLOAK_CLIENT_SECRET=demo-client -e INTERNAL_CLIENT_SECRET=demo-interne -e APP_ADMIN_EMAIL=admin@campusshare.tn -e APP_ADMIN_PASSWORD=demo-admin quay.io/keycloak/keycloak:26.4 start-dev --import-realm
docker run -d --name eureka-server --network campus -p 8761:8761 -e JAVA_TOOL_OPTIONS="$J" intissar2ferjani/eureka-server:1.0
```

3. Repeat until it prints `200` (about 2 minutes):

```bash
curl -s -o /dev/null -w '%{http_code}\n' http://localhost:8180/realms/campusshare
```

4. Start moderation and the Gateway:

```bash
docker run -d --name moderation --network campus -e JAVA_TOOL_OPTIONS="$J" -e EUREKA_CLIENT_ENABLED=true -e EUREKA_CLIENT_REGISTER_WITH_EUREKA=true -e EUREKA_CLIENT_FETCH_REGISTRY=true -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/ intissar2ferjani/moderation-service:1.0
docker run -d --name api-gateway --network campus -p 5000:5000 -e JAVA_TOOL_OPTIONS="$J" -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/ -e SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI=http://localhost:8180/realms/campusshare -e SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI=http://keycloak:8180/realms/campusshare/protocol/openid-connect/certs intissar2ferjani/api-gateway:1.0
```

5. Repeat until it prints `200` (1 to 2 minutes):

```bash
curl -s -o /dev/null -w '%{http_code}\n' http://localhost:5000/moderation/v3/api-docs
```

6. Test: 401 without a token, then create and read a badge with one (valid for 5 minutes):

```bash
curl http://localhost:5000/api/badges
TOKEN=$(curl -s -X POST http://localhost:8180/realms/campusshare/protocol/openid-connect/token -d grant_type=password -d client_id=user-service -d client_secret=demo-client -d username=admin@campusshare.tn -d password=demo-admin | grep -o '"access_token":"[^"]*' | cut -d'"' -f4)
curl -X POST http://localhost:5000/api/badges -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"name":"Expert","description":"Badge KillerCoda","threshold":10}'
curl http://localhost:5000/api/badges -H "Authorization: Bearer $TOKEN"
```

In the browser (Traffic / Ports): port 8761 shows Eureka. On port 5000, add `/swagger-ui.html` after `.com`, choose Moderation, and paste the token (`echo $TOKEN`) into Authorize.
