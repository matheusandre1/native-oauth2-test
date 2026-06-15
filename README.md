# OAuth2 Native Build Bug Reproduction

This project reproduces the issue: **Native build does not work with version > 2.11.0** when using OAuth2 authentication with `quarkus-openapi-generator`.

When the generator is on affected versions (>= 2.12.0), native compilation fails with:

```
Caused by: java.lang.NullPointerException: Unknown client
    at io.quarkus.oidc.client.runtime.AbstractTokensProducer.init(AbstractTokensProducer.java:47)
    at io.quarkiverse.openapi.generator.oidc.ReactiveOidcClientRequestFilterDelegate_Bean.doCreate(...)
```

## Prerequisites

- Java 21 (with Mandrel or GraalVM)
- Maven
- The `quarkus-openapi-generator` repository built locally (to use the SNAPSHOT version)

## How to Reproduce

1. In the `quarkus-openapi-generator` repository, check whether you are on the commit **before the fix** (which introduces the bug) or **after the fix**.
   - To test the bug: use a tag/commit from version 2.12.x or 2.13.x.
   - To test the fix: use the commit where `GeneratorProcessor.java` was modified (changing `@Record(STATIC_INIT)` to `@Record(RUNTIME_INIT)` and adding `.setRuntimeInit()`).

2. Build and install the generator locally:
   ```bash
   mvn clean install -DskipTests
   ```

3. In this directory (`native-oauth2-test`), build the native application:
   ```bash
   mvn clean package -Pnative
   ```

### Expected Result

- **With the bug (>=2.12):** Native build fails with `NullPointerException` in `AbstractTokensProducer.init()` during native code generation.
- **With the fix applied:** Native build completes successfully and the executable is generated at `target/native-oauth2-test-1.0-SNAPSHOT-runner`.

## Project Structure

- `src/main/openapi/api.yaml`: OpenAPI spec with OAuth2 securityScheme.
- `src/main/resources/application.properties`: OpenAPI generator and OIDC client configuration.
- `TestResource`: Simple endpoint to ensure the app starts.
- `SimpleIT`: Integration test to validate JVM execution.

## Technical Details

The bug was caused by the combination of:
- `produceCompositeProviders` using `STATIC_INIT` (creates `BaseCompositeAuthenticationProvider` in static init).
- All individual `AuthProvider` beans (including OAuth2) using `RUNTIME_INIT`.

In native image, during the build the `Instance<AuthProvider>` lookup in the composite provider does not find the providers (they are not created yet), leading to incorrect initialization of `ReactiveOidcClientRequestFilterDelegate` and NPE in `AbstractTokensProducer`.

The fix moves the composite to `RUNTIME_INIT` and adds `.setRuntimeInit()` to the `SyntheticBeanBuildItem`, aligning the lifecycles.
