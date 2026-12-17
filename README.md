# microservices-training

`resource-service` and `song-service` are independent Maven projects. Use
Java 21 or later and Maven to build either service from the repository root.

```sh
mvn -f resource-service/pom.xml clean verify
mvn -f song-service/pom.xml clean verify
```

For a complete containerized environment (two PostgreSQL databases and both
microservices), run from this directory:

```sh
cp .env.example .env
docker compose up -d --build
```

The APIs are available on `http://localhost:28081` (Resource Service) and
`http://localhost:28082` (Song Service). Database data is not persisted between
container recreations.

For local development, start only the database containers and run both services
on the host:

```sh
bash run-local.sh
```

The local database ports are `25433` and `25434`. The Postman collection is in
`postman/introduction_to_microservices.postman_collection.json`; set its
`resource_service_url` and `song_service_url` variables to the API URLs above
when testing the containerized environment.
