package cc.asylum.iridium.actuator.controller;

import cc.asylum.iridium.actuator.config.ActuatorConfiguration;
import cc.asylum.iridium.actuator.service.HealthService;
import cc.asylum.iridium.actuator.service.InfoService;
import cc.asylum.iridium.actuator.service.JvmMetricsService;
import cc.asylum.iridium.web.response.Response;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ActuatorControllerTest {

  private final ActuatorController controller = new ActuatorController(
      new HealthService(new ActuatorConfiguration(false), List.of()),
      new InfoService(),
      new JvmMetricsService());

  @Test
  void exposesHealth() {
    final Response<Map<String, Object>> response = controller.health();

    assertEquals(200, response.status());
    assertEquals("UP", response.body().get("status"));
  }

  @Test
  void exposesInfo() {
    final Response<Map<String, Object>> response = controller.info();

    assertEquals(200, response.status());
    assertTrue(response.body().containsKey("app"));
    assertTrue(response.body().containsKey("runtime"));
    assertTrue(response.body().containsKey("os"));
  }

  @Test
  void exposesMetrics() {
    final Response<Map<String, Object>> response = controller.metrics();

    assertEquals(200, response.status());
    assertTrue(response.body().containsKey("memory"));
    assertTrue(response.body().containsKey("threads"));
  }
}
