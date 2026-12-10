package cc.asylum.iridium.actuator.controller;

import cc.asylum.iridium.actuator.health.Health;
import cc.asylum.iridium.actuator.service.HealthService;
import cc.asylum.iridium.actuator.service.InfoService;
import cc.asylum.iridium.actuator.service.JvmMetricsService;
import cc.asylum.iridium.web.controller.RestController;
import cc.asylum.iridium.web.controller.mapping.GET;
import cc.asylum.iridium.web.response.Response;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RestController("/actuator")
@RequiredArgsConstructor
public final class ActuatorController {

  private final HealthService healthService;
  private final InfoService infoService;
  private final JvmMetricsService jvmMetricsService;

  @GET("/health")
  public Response<Map<String, Object>> health() {
    final Health health = this.healthService.health();
    final var httpStatus = health.status().httpStatus();
    final var response = this.healthService.response(health);

    return Response.status(httpStatus).body(response);
  }

  @GET("/info")
  public Response<Map<String, Object>> info() {
    return Response.ok(this.infoService.info());
  }

  @GET("/metrics")
  public Response<Map<String, Object>> metrics() {
    return Response.ok(this.jvmMetricsService.metrics());
  }
}
