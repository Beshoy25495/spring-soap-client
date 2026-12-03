# SOAP Client Core

`soap-client-core` is a Spring Boot auto-configured SOAP client library. It supports generated JAXB request objects and complete SOAP XML envelope templates through the same named-client configuration, transport, authentication, retry, logging and timeout behavior.

This document is packaged in the published JAR as `META-INF/README.md` so its configuration and API reference remain available with the binary.

## Capabilities

- Multiple named SOAP clients and operations.
- JAXB request and response marshalling.
- Automatic `JAXBElement` wrapping when a generated request lacks `@XmlRootElement`.
- Complete SOAP 1.1 and SOAP 1.2 envelope templates.
- Typed JAXB responses for XML-template requests.
- Schema-valid XML template directives with UUID and timestamp generation.
- Static and per-request SOAP headers, HTTP headers, cookies and authentication.
- Basic, bearer and API-key authentication.
- Connection and read timeouts.
- Fixed-delay retry and optional JAXB-call fallback handlers.
- SOAP envelope, transport, fault and timing logs with sensitive-value masking.
- Spring Boot auto-configuration through `SoapClientAutoConfiguration`.

## Add the dependency

```xml
<dependency>
    <groupId>com.bwagih</groupId>
    <artifactId>soap-client-core</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

Spring Boot discovers the library auto-configuration from `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`. Inject `SoapClient` into a Spring component after adding at least one client under `soap.client.clients`.

## Complete configuration example

```yaml
soap:
  client:
    clients:
      customer-service:
        endpoint: ${CUSTOMER_SOAP_URL:https://example.test/customer}
        packages-to-scan:
          - com.example.customer.service
          - com.example.customer.types
          - com.example.common.header
        connection-timeout: ${CUSTOMER_CONNECT_TIMEOUT:10s}
        read-timeout: ${CUSTOMER_READ_TIMEOUT:30s}
        retry:
          enabled: ${CUSTOMER_RETRY_ENABLED:false}
          max-attempts: ${CUSTOMER_RETRY_ATTEMPTS:3}
          delay: ${CUSTOMER_RETRY_DELAY:1s}
        logging:
          enabled: true
          include-sensitive-data: false
        http-headers:
          X-Client-Id: customer-application
        cookies:
          SESSIONID: ${CUSTOMER_SESSION_ID:}
        authentication:
          type: ${CUSTOMER_AUTH_TYPE:NONE}
          username: ${CUSTOMER_USERNAME:}
          password: ${CUSTOMER_PASSWORD:}
          token: ${CUSTOMER_TOKEN:}
          header-name: ${CUSTOMER_API_KEY_HEADER:X-Api-Key}
        operations:
          create-customer:
            soap-action: https://example.test/actions/createCustomer
            root-element:
              name: CreateCustomerRequest
              namespace: https://example.test/customer/service
        headers:
          - name: MsgHdr
            namespace: https://example.test/common/header
            prefix: head
            children:
              - name: RequestId
                value: "{uuid}"
              - name: RequestTime
                value: "{timestamp}"
```

Spring property expressions use `${ENVIRONMENT_VARIABLE:default-value}`. Durations accept values such as `500ms`, `10s`, `2m` and `PT10S`.

## Configuration reference

### Client fields

| Property | Required | Applies to | Description |
| --- | --- | --- | --- |
| `soap.client.clients` | Yes | Both | Map containing every named SOAP client. |
| `clients.<name>` | Yes | Both | Logical name passed to `SoapClient`; it does not have to match the WSDL service name. |
| `endpoint` | Yes | Both | Upstream SOAP HTTP URL. |
| `packages-to-scan` | JAXB calls | JAXB | Packages used to create the cached Spring `Jaxb2Marshaller`. Include all referenced request, response and header packages. |
| `connection-timeout` | No | Both | Time allowed to establish the connection. Default: `10s`. |
| `read-timeout` | No | Both | Time waiting for response data. Default: `30s`. |
| `tls.trust-store` | No | Both | Trust store containing the upstream server CA. Accepts a file path, `file:` URL, or `classpath:` resource. |
| `tls.trust-store-password` | With trust store | Both | Password used to open the configured trust store. |
| `tls.trust-store-type` | No | Both | Java key-store format. Default: `PKCS12`; use `JKS` for a JKS file. |
| `tls.insecure-skip-verification` | No | Both | Trusts every certificate and hostname. Default: `false`; use only for local or controlled test environments. Cannot be combined with `trust-store`. |

“Both” means generated-JAXB and XML-template calls.

For an internal certificate authority, create a trust store and configure it on that client:

```bash
keytool -importcert -alias upstream-soap -file upstream-ca.crt \
  -keystore soap-truststore.p12 -storetype PKCS12
```

```yaml
tls:
  trust-store: file:/opt/app/certs/soap-truststore.p12
  trust-store-password: ${SOAP_TRUST_STORE_PASSWORD}
  trust-store-type: PKCS12
  insecure-skip-verification: false
```

For a short-lived local test where the CA file is unavailable, set `tls.insecure-skip-verification: true`. This disables certificate-chain and hostname validation for only that named SOAP client.

### Operation fields

| Property | Required | Applies to | Description |
| --- | --- | --- | --- |
| `operations.<name>` | Yes | Both | Logical operation passed as the second `SoapClient` argument. |
| `soap-action` | Yes | Both | SOAPAction value sent for this operation. |
| `root-element.name` | When needed | JAXB | Local request element name used when the generated request class has no `@XmlRootElement`. |
| `root-element.namespace` | When needed | JAXB | Namespace URI paired with `root-element.name`. |
| `root-element.prefix` | No | JAXB | Descriptive prefix metadata. JAXB may choose a different prefix without changing XML meaning. |

### Retry and logging

| Property | Default | Description |
| --- | --- | --- |
| `retry.enabled` | `false` | Enables retry after a call throws an exception. |
| `retry.max-attempts` | `1` | Total attempts, including the first. Values below one behave as one. |
| `retry.delay` | `0s` | Fixed wait between attempts. |
| `logging.enabled` | `true` | Logs SOAP envelopes, transport headers, status, faults, attempts and elapsed time. |
| `logging.include-sensitive-data` | `false` | Disables masking for recognized password, token, authorization and cookie data. Use only in controlled environments. |

### Transport fields

| Property | Description |
| --- | --- |
| `http-headers` | Static upstream HTTP headers. These are outside the SOAP envelope. |
| `cookies` | Name/value map joined into the upstream `Cookie` header. |
| `authentication.type` | `NONE`, `BASIC`, `BEARER`, or `API_KEY`. |
| `authentication.username` | Username for `BASIC`. |
| `authentication.password` | Password for `BASIC`; the core creates the Base64 Authorization value. |
| `authentication.token` | Token for `BEARER` or value for `API_KEY`. |
| `authentication.header-name` | Header used by `API_KEY`; default is `Authorization`. |

### Configured SOAP header fields

Configured `headers` are added to JAXB calls. A complete XML envelope already owns its `<soapenv:Header>`, so they are not added to XML-template calls.

| Property | Description |
| --- | --- |
| `headers[]` | List of top-level SOAP header elements. |
| `name` | Local element name. Required for every node. |
| `namespace` | Namespace URI. Required for a top-level header node. |
| `prefix` | Optional XML prefix; a prefix requires a namespace. |
| `value` | Leaf text. A node cannot have both `value` and `children`. |
| `children` | Recursive list of nested header elements. |
| `attributes` | XML attribute name/value map. |

Header values support `{uuid}` and `{timestamp}`. A runtime header override uses its full path, for example `MsgHdr.MsgRqHdr.ConsumerId`.

## JAXB API

Use generated request and response types:

```java
CreateCustomerRequestType request = new CreateCustomerRequestType();
request.setCustomerId("123");

CreateCustomerResponseType response = soapClient.call(
        "customer-service",
        "create-customer",
        request,
        CreateCustomerResponseType.class);
```

If the request type has no `@XmlRootElement`, the core creates a `JAXBElement` using the operation’s `root-element` configuration. Consumers do not need to call a generated `ObjectFactory`.

## XML-template API

Store a complete envelope on the classpath and request a typed JAXB response:

```java
CreateCustomerResponseType response = soapClient.callXmlResource(
        "customer-service",
        "create-customer",
        "classpath:soap/create-customer.xml",
        Map.of("customerId", "123"),
        CreateCustomerResponseType.class);
```

`callXml(...)` accepts the template text directly. Omit the response class when the caller needs the complete response envelope as a `String`.

Use schema-valid fallback values with comment directives:

```xml
<RequestId><!-- soap-template:$randomUUID -->00000000-0000-0000-0000-000000000000</RequestId>
<RequestTime><!-- soap-template:$timestamp -->1970-01-01T00:00:00Z</RequestTime>
<CustomerId><!-- soap-template:customerId -->000</CustomerId>
```

The fallback text keeps the stored XML valid against constrained XSD types. Before sending, the core removes the directive and fallback, then inserts:

| Directive | Runtime value |
| --- | --- |
| `$randomUUID` | A new UUID. |
| `$timestamp` or `$isoTimestamp` | Current ISO-8601 UTC timestamp. |
| Any other name | Value from the variables map. |

Inserted values are XML-escaped. A missing variable fails before any network request. Legacy `{{variable}}` placeholders remain supported, though XSD-aware editors may report them as invalid element values.

## Per-request overrides

```java
SoapRequestContext context = SoapRequestContext.builder()
        .soapHeader("MsgHdr.MsgRqHdr.ConsumerId", "MOBILE")
        .header("X-Correlation-Id", correlationId)
        .cookie("SESSIONID", sessionId)
        .bearerToken(token)
        .build();
```

Available authentication builders are `basicAuth(username, password)`, `bearerToken(token)` and `apiKey(headerName, token)`. Runtime HTTP headers, cookies and authentication override configured values for one call. SOAP-header path overrides apply to JAXB calls because XML-template calls define their header in the template.

## Fallback handler

JAXB calls can provide a fallback after all attempts fail:

```java
ResponseType response = soapClient.call(
        "customer-service",
        "create-customer",
        request,
        ResponseType.class,
        context,
        (client, operation, attempts, error) -> fallbackResponse());
```

## Request lifecycle diagrams

### Generated JAXB request cycle

```mermaid
flowchart TD
    A[Consumer creates JAXB request] --> B[SoapClient.call]
    B --> C[Resolve named client and operation]
    C --> D{Request has XmlRootElement?}
    D -- Yes --> E[Marshal request]
    D -- No --> F[Wrap using configured root QName]
    F --> E
    E --> G[Build configured SOAP header]
    G --> H[Apply HTTP headers, cookies and authentication]
    H --> I[Send SOAP request]
    I --> J{Response or fault?}
    J -- Response --> K[Unmarshal JAXB response]
    K --> L[Return typed result]
    J -- Failure --> M[Retry cycle]
```

### Complete XML-template cycle

```mermaid
flowchart TD
    A[Load classpath template or string] --> B[Resolve directives and variables]
    B --> C[Validate SOAP 1.1 or 1.2 Envelope]
    C --> D[Select matching SOAP message factory]
    D --> E[Apply HTTP headers, cookies and authentication]
    E --> F[Send complete envelope]
    F --> G{Requested result type?}
    G -- Raw String --> H[Return complete response envelope]
    G -- JAXB class --> I[Extract first SOAP Body payload]
    I --> J[Unmarshal into requested class]
    J --> K[Return typed result]
    F --> L{Failure?}
    L -- Yes --> M[Retry cycle]
```

### Retry cycle

```mermaid
stateDiagram-v2
    [*] --> Attempt
    Attempt --> Success: response received
    Success --> [*]
    Attempt --> CheckAttempts: exception or SOAP fault
    CheckAttempts --> Wait: attempts remain
    Wait --> Attempt: after retry.delay
    CheckAttempts --> Fallback: JAXB fallback configured
    Fallback --> [*]
    CheckAttempts --> Throw: no attempts and no fallback
    Throw --> [*]
```

### WSDL generation cycle in a consuming module

WSDL-to-Java generation belongs in the consuming service build because contracts and generated packages are service-specific:

```mermaid
flowchart LR
    A[src/main/resources/wsdl] --> B[Recursive **/*.wsdl scan]
    B --> C[CXF follows relative XSD imports]
    C --> D[target/generated-sources/cxf]
    D --> E[Compile generated JAXB and JAX-WS classes]
    E --> F[Use classes through SoapClient]
```

## Errors and operational behavior

- Unknown client or operation names fail before sending.
- Missing JAXB package configuration fails while creating the marshaller.
- Missing XML variables, malformed envelopes and unsupported SOAP namespaces fail before sending.
- SOAP faults are logged and passed through the retry flow.
- The JAXB marshaller is cached by client name; `ServiceCommunicationUtil.clearTemplateCache()` clears this cache when tests or dynamic reconfiguration require it.
- XML parsing disables DTDs and external entities.
- XML-template response conversion reads the first element inside the SOAP body and unmarshals it into the requested class.

## JAR contents

The built artifact includes:

```text
META-INF/README.md
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
com/bwagih/soap/...
```

Inspect it with:

```bash
jar tf soap-client-core-1.0.0-SNAPSHOT.jar
unzip -p soap-client-core-1.0.0-SNAPSHOT.jar META-INF/README.md
```
