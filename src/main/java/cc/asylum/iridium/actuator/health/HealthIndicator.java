package cc.asylum.iridium.actuator.health;

/**
 * Provides a health check for a component.
 */
@FunctionalInterface
public interface HealthIndicator {

  /**
   * Performs the health check.
   *
   * @return the health result
   */
  Health health();
}
