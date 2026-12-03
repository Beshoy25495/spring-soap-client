# SOAP Client Core

A reusable Spring Boot SOAP client library for JAXB requests and complete SOAP XML envelope templates. It supports named clients, authentication, headers, retries, TLS, timeouts, and logging.

See the [core library guide](soap-client-core/README.md) for installation, configuration, API examples, and operational behavior. The guide is also included in the library JAR as `META-INF/README.md`.

For a runnable local demo of JAXB and XML-template calls, see the [example project](soap-client-example/README.md).

## Requirements

- Java 27
- Spring Boot 4.2.0
- Maven 3.6.3 or newer

## Build

```bash
mvn test
mvn package
```

The Maven artifact is `com.bwagih:soap-client-core:1.0.0-SNAPSHOT`. Configure named clients under `soap.client.clients`.

## License

Apache License 2.0. See [LICENSE](LICENSE).
