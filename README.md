# microservices-training

`resource-service` and `song-service` are independent Maven projects. Use
Java 21 or later and Maven to build either service from the repository root.

```sh
mvn -f resource-service/pom.xml clean verify
mvn -f song-service/pom.xml clean verify
```

With Docker running, start the PostgreSQL databases and both services from
the repository root:

```sh
bash run-local.sh
```
