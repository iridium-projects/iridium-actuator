package cc.asylum.iridium.actuator.service;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class JvmMetricsServiceTest {

  @Test
  void reportsGeneralJvmStatistics() {
    final Map<String, Object> metrics = new JvmMetricsService().metrics();

    assertTrue(metrics.containsKey("uptime"));
    assertTrue(metrics.containsKey("processors"));
    assertTrue(metrics.containsKey("memory"));
    assertTrue(metrics.containsKey("threads"));
    assertTrue(metrics.containsKey("classes"));
    assertTrue(metrics.containsKey("gc"));
    assertTrue(metrics.containsKey("system"));
    assertTrue(metrics.containsKey("runtime"));

    @SuppressWarnings("unchecked")
    final Map<String, Object> memory = (Map<String, Object>) metrics.get("memory");
    assertNotNull(memory.get("heap"));
    assertNotNull(memory.get("nonHeap"));

    @SuppressWarnings("unchecked")
    final Map<String, Object> threads = (Map<String, Object>) metrics.get("threads");
    assertTrue((Integer) threads.get("count") > 0);
  }
}
