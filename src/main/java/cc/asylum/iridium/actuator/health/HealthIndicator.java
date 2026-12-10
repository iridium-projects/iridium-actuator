package cc.asylum.iridium.actuator.health;

@FunctionalInterface
public interface HealthIndicator {

  Health health();
}
