# microservices-training

`resource-service` and `song-service` are independent Maven projects. Use
Java 21 or later and Maven to build either service from the repository root.

```sh
mvn -f resource-service/pom.xml clean verify
mvn -f song-service/pom.xml clean verify
```

For the complete containerized environment, including Eureka and two Song
Service instances, run from this directory:

```sh
cp .env.example .env
docker compose up -d --build --scale song-service=2
```

Resource Service is available on `http://localhost:28081`, and Eureka is at
`http://localhost:8761`. Song Service gets host ports `28082` and `28083` for
the two instances. Database data is not persisted between container
recreations.

For local development, start only the database containers and run both services
on the host:

```sh
bash run-local.sh
```

The local database ports are `25433` and `25434`. The Postman collection is in
`postman/introduction_to_microservices.postman_collection.json`. Set
`resource_service_url` to `http://localhost:28081` and `song_service_url` to
either `http://localhost:28082` or `http://localhost:28083` for a Compose run.
For local runs, use `http://localhost:8081` and `http://localhost:8082`.
