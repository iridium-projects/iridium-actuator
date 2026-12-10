package cc.asylum.iridium.actuator.service;

import cc.asylum.iridium.actuator.config.ActuatorConfiguration;
import cc.asylum.iridium.actuator.health.Health;
import cc.asylum.iridium.actuator.health.HealthIndicator;
import cc.asylum.iridium.actuator.health.HealthStatus;
import cc.asylum.iridium.core.bean.BeanPool;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class HealthServiceTest {

  @AfterEach
  void clearBeans() {
    BeanPool.instance().clear();
  }

  @Test
  void isUpWhenNoIndicatorsAreRegistered() {
    final HealthService service = new HealthService(new ActuatorConfiguration(false));

    final Health health = service.health();

    assertEquals(HealthStatus.UP, health.status());
    assertEquals(200, health.status().httpStatus());
    assertEquals(Map.of("status", "UP"), service.response(health));
  }

  @Test
  void aggregatesTheWorstStatus() {
    BeanPool.instance().put("up", (HealthIndicator) Health::up);
    BeanPool.instance().put("down", (HealthIndicator) Health::down);

    final HealthService service = new HealthService(new ActuatorConfiguration(false));
    final Health health = service.health();

    assertEquals(HealthStatus.DOWN, health.status());
    assertEquals(503, health.status().httpStatus());
  }

  @Test
  void includesDetailsOnlyWhenEnabled() {
    BeanPool.instance().put("disk", (HealthIndicator) () -> Health.up().withDetail("free", 42));

    final HealthService hiddenService = new HealthService(new ActuatorConfiguration(false));
    final HealthService shownService = new HealthService(new ActuatorConfiguration(true));
    final Map<String, Object> hidden = hiddenService.response(hiddenService.health());
    final Map<String, Object> shown = shownService.response(shownService.health());

    assertFalse(hidden.containsKey("details"));
    assertTrue(shown.containsKey("details"));
  }

  @Test
  void treatsAFailingIndicatorAsDown() {
    BeanPool.instance().put("broken", (HealthIndicator) () -> {
      throw new IllegalStateException("boom");
    });

    final HealthService service = new HealthService(new ActuatorConfiguration(true));
    final Health health = service.health();

    assertEquals(HealthStatus.DOWN, health.status());
    assertTrue(health.details().toString().contains("boom"));
  }
}
