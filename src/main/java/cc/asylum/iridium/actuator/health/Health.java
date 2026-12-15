package cc.asylum.iridium.actuator.health;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Result of a health check. The details map is only exposed by the endpoint
 * when {@code iridium.actuator.health-details} is enabled.
 *
 * @param status the health status
 * @param details additional health details
 */
public record Health(HealthStatus status, Map<String, Object> details) {

  /**
   * Creates a health result with an immutable details map.
   *
   * @param status the health status
   * @param details additional health details
   */
  public Health {
    status = Objects.requireNonNull(status, "status");
    details = details == null || details.isEmpty()
        ? Map.of()
        : Collections.unmodifiableMap(new LinkedHashMap<>(details));
  }

  /**
   * Creates an {@link HealthStatus#UP} result.
   *
   * @return the up health
   */
  public static Health up() {
    return new Health(HealthStatus.UP, Map.of());
  }

  /**
   * Creates a {@link HealthStatus#DOWN} result.
   *
   * @return the down health
   */
  public static Health down() {
    return new Health(HealthStatus.DOWN, Map.of());
  }

  /**
   * Creates an {@link HealthStatus#OUT_OF_SERVICE} result.
   *
   * @return the out-of-service health
   */
  public static Health outOfService() {
    return new Health(HealthStatus.OUT_OF_SERVICE, Map.of());
  }

  /**
   * Creates an {@link HealthStatus#UNKNOWN} result.
   *
   * @return the unknown health
   */
  public static Health unknown() {
    return new Health(HealthStatus.UNKNOWN, Map.of());
  }

  /**
   * Creates a result with the given status and no details.
   *
   * @param status the health status
   * @return the health
   */
  public static Health status(final HealthStatus status) {
    return new Health(status, Map.of());
  }

  /**
   * Returns a copy of this health with an additional detail.
   *
   * @param name the detail name
   * @param value the detail value
   * @return the health with the detail added
   */
  public Health withDetail(final String name, final Object value) {
    Objects.requireNonNull(name, "name");
    final Map<String, Object> copy = new LinkedHashMap<>(details);
    copy.put(name, value);
    return new Health(status, copy);
  }

  /**
   * Returns a copy of this health describing the given exception.
   *
   * @param throwable the failure to record
   * @return the health with error details added
   */
  public Health withException(final Throwable throwable) {
    Objects.requireNonNull(throwable, "throwable");
    return withDetail("error", throwable.getClass().getSimpleName())
        .withDetail("message", String.valueOf(throwable.getMessage()));
  }
}
