package cc.asylum.iridium.actuator.service;

import cc.asylum.iridium.actuator.config.ActuatorConfiguration;
import cc.asylum.iridium.actuator.health.Health;
import cc.asylum.iridium.actuator.health.HealthIndicator;
import cc.asylum.iridium.actuator.health.HealthStatus;
import cc.asylum.iridium.core.bean.BeanPool;
import cc.asylum.iridium.core.component.Component;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregates the registered health indicators into the actuator health
 * response.
 */
@Component
@RequiredArgsConstructor
public final class HealthService {

  private static final List<HealthStatus> SEVERITY = List.of(
      HealthStatus.DOWN,
      HealthStatus.OUT_OF_SERVICE,
      HealthStatus.UP,
      HealthStatus.UNKNOWN);

  private final ActuatorConfiguration configuration;

  /**
   * Checks every registered indicator and aggregates their status.
   *
   * @return the aggregated health
   */
  public Health health() {
    final List<HealthIndicator> indicators = BeanPool.instance().all(HealthIndicator.class);
    if (indicators.isEmpty()) {
      return Health.up();
    }

    final Map<String, Object> components = new LinkedHashMap<>();
    final List<HealthStatus> statuses = new ArrayList<>();

    for (int i = 0; i < indicators.size(); i++) {
      final HealthIndicator indicator = indicators.get(i);
      final Health health = check(indicator);
      statuses.add(health.status());
      components.put(componentName(indicator, i), component(health));
    }

    return new Health(aggregate(statuses), Map.of("components", components));
  }

  /**
   * Builds the response body for a health result.
   *
   * @param health the health to render
   * @return the response body
   */
  public Map<String, Object> response(final Health health) {
    final Map<String, Object> body = new LinkedHashMap<>();
    body.put("status", health.status().name());

    if (configuration.healthDetails() && !health.details().isEmpty()) {
      body.put("details", health.details());
    }

    return body;
  }

  private static HealthStatus aggregate(final Collection<HealthStatus> statuses) {
    for (final HealthStatus status : SEVERITY) {
      if (statuses.contains(status)) {
        return status;
      }
    }
    return HealthStatus.UNKNOWN;
  }

  private static Health check(final HealthIndicator indicator) {
    try {
      final Health health = indicator.health();
      return health == null ? Health.unknown() : health;
    } catch (final RuntimeException exception) {
      return Health.down().withException(exception);
    }
  }

  private static Map<String, Object> component(final Health health) {
    final Map<String, Object> component = new LinkedHashMap<>();
    component.put("status", health.status().name());

    if (!health.details().isEmpty()) {
      component.put("details", health.details());
    }

    return component;
  }

  private static String componentName(final HealthIndicator indicator, final int index) {
    final String simple = indicator.getClass().getSimpleName();

    if (simple.isEmpty()) {
      return "indicator" + index;
    }

    final String base = simple.endsWith("HealthIndicator")
        ? simple.substring(0, simple.length() - "HealthIndicator".length())
        : simple;

    if (base.isEmpty()) {
      return "indicator" + index;
    }

    return Character.toLowerCase(base.charAt(0)) + base.substring(1);
  }
}
