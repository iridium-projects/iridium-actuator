package cc.asylum.iridium.actuator.health;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Result of a health check. The details map is only exposed by the endpoint
 * when {@code iridium.actuator.health-details} is enabled.
 */
public record Health(HealthStatus status, Map<String, Object> details) {

  public Health {
    status = Objects.requireNonNull(status, "status");
    details = details == null || details.isEmpty()
        ? Map.of()
        : Collections.unmodifiableMap(new LinkedHashMap<>(details));
  }

  public static Health up() {
    return new Health(HealthStatus.UP, Map.of());
  }

  public static Health down() {
    return new Health(HealthStatus.DOWN, Map.of());
  }

  public static Health outOfService() {
    return new Health(HealthStatus.OUT_OF_SERVICE, Map.of());
  }

  public static Health unknown() {
    return new Health(HealthStatus.UNKNOWN, Map.of());
  }

  public static Health status(final HealthStatus status) {
    return new Health(status, Map.of());
  }

  public Health withDetail(final String name, final Object value) {
    Objects.requireNonNull(name, "name");
    final Map<String, Object> copy = new LinkedHashMap<>(details);
    copy.put(name, value);
    return new Health(status, copy);
  }

  public Health withException(final Throwable throwable) {
    Objects.requireNonNull(throwable, "throwable");
    return withDetail("error", throwable.getClass().getSimpleName())
        .withDetail("message", String.valueOf(throwable.getMessage()));
  }
}
