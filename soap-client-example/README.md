# SOAP Client Example

This Spring Boot application calls its own local SOAP echo endpoint through `soap-client-core`. The demo uses synthetic data and needs no external credentials or services.

## Run

If IntelliJ reports that a JDK is not specified for a module, register a JDK 27 installation in **Project Structure → SDKs**, select it as the **Project SDK**, and set both Maven modules to inherit that SDK. Reload the Maven project afterward. With SDKMAN, the local JDK path may be `~/.sdkman/candidates/java/27.0.1.1+4-tem`. Also set Maven's runner JRE to the project JDK when running Maven from IntelliJ.

With JDK 27, run these commands from the repository root:

```bash
mvn -pl soap-client-example -am package
java -jar soap-client-example/target/soap-client-example-1.0.0-SNAPSHOT.jar
```

Open [Swagger UI](http://localhost:8080/swagger-ui/index.html) to try both routes. The OpenAPI JSON is at [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

Both `POST /demo/jaxb` and `POST /demo/xml` accept `{"message":"Hello"}` and return the same JSON. The first uses annotated JAXB request and response classes; the second renders `src/main/resources/soap/echo-request.xml` and converts the SOAP response to a typed class. Both call the local SOAP endpoint at `/mock/soap`.

```bash
curl -sS http://localhost:8080/demo/jaxb -H 'Content-Type: application/json' -d '{"message":"Hello"}'
curl -sS http://localhost:8080/demo/xml -H 'Content-Type: application/json' -d '{"message":"Hello"}'
```

The endpoint and operation are configured in `src/main/resources/application.yml` under `soap.client.clients.echo`. Change `server.port` there if port 8080 is occupied; the SOAP endpoint URL follows that setting.
