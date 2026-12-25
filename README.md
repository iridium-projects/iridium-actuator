# iridium-actuator

A small Spring Boot–style actuator for Iridium. It adds an operational HTTP
surface without pulling in a management framework: health, runtime info and a
snapshot of general JVM statistics.

## Install

```kotlin
dependencies {
    implementation("io.iridium4j:iridium-actuator:0.0.1")
}
```

The extension is picked up automatically. No Gradle plugin or bootstrap code is
needed.

## Endpoints

| Endpoint | Description |
|---|---|
| `GET /actuator/health` | Aggregate health. `200` while up, `503` when down or out of service. |
| `GET /actuator/info` | Application, runtime and operating system information. |
| `GET /actuator/metrics` | Snapshot of uptime, heap and non-heap memory, threads, classes, GC, processors, system and runtime data. |

Health responses are compact by default:

```json
{ "status": "UP" }
```

## Configuration

```yaml
iridium:
  actuator:
    health-details: false
```

Set `health-details` to `true` to include the per-indicator details in the
health response.

## Health indicators

Register a component implementing `HealthIndicator` to contribute a check. The
most severe status wins, and an indicator that throws is reported as `DOWN`.

```java
@Component
public final class DatabaseHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        return database.up()
            ? Health.up().withDetail("connections", database.connections())
            : Health.down().withDetail("reason", "connection refused");
    }
}
```

With `health-details` enabled the response contains the components:

```json
{
  "status": "UP",
  "details": {
    "components": {
      "database": {
        "status": "UP",
        "details": { "connections": 4 }
      }
    }
  }
}
```
