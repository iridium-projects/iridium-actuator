package cc.asylum.iridium.actuator;

import cc.asylum.iridium.core.bean.BeanPool;
import cc.asylum.iridium.web.response.Response;
import cc.asylum.iridium.web.router.Request;
import cc.asylum.iridium.web.router.Router;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ActuatorWiringTest {

  @Test
  void servesHealthThroughTheGeneratedRouter() throws Exception {
    final Response<?> response = dispatch("/actuator/health");

    assertEquals(200, response.status());
    assertEquals("UP", body(response).get("status"));
  }

  @Test
  void servesMetricsThroughTheGeneratedRouter() throws Exception {
    final Response<?> response = dispatch("/actuator/metrics");

    assertEquals(200, response.status());
    assertTrue(body(response).containsKey("memory"));
  }

  private static Response<?> dispatch(final String path) throws Exception {
    BeanPool.initialize();
    return Router.load().dispatch(new Request("GET", path, Map.of(), Map.of(), Map.of(), null));
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> body(final Response<?> response) {
    return (Map<String, Object>) response.body();
  }
}
