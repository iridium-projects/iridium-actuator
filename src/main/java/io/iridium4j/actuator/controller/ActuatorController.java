package io.iridium4j.actuator.controller;

import io.iridium4j.actuator.health.Health;
import io.iridium4j.actuator.service.HealthService;
import io.iridium4j.actuator.service.InfoService;
import io.iridium4j.actuator.service.JvmMetricsService;
import io.iridium4j.web.openapi.annotation.OpenApi;
import io.iridium4j.web.openapi.annotation.OpenApiOperation;
import io.iridium4j.web.openapi.annotation.OpenApiResponse;
import io.iridium4j.web.openapi.annotation.OpenApiTag;
import io.iridium4j.web.controller.RestController;
import io.iridium4j.web.controller.mapping.GET;
import io.iridium4j.web.response.Response;
import lombok.RequiredArgsConstructor;

import java.util.Map;

/**
 * Exposes actuator endpoints for application health, information and JVM
 * metrics.
 */
@OpenApiTag(
    name = "Actuator",
    description = "Actuator endpoints exposing application health, information and JVM metrics.")
@RestController("/actuator")
@RequiredArgsConstructor
public final class ActuatorController {

  private final HealthService healthService;
  private final InfoService infoService;
  private final JvmMetricsService jvmMetricsService;

  @OpenApi({
          @OpenApiOperation(
                  operationId = "actuatorHealth",
                  summary = "Application health",
                  description = "Reports the aggregated health status of the application and its registered "
                          + "health indicators. Component details are included when "
                          + "'iridium.actuator.health-details' is enabled.",
                  tags = {"Actuator"},
                  responses = {
                          @OpenApiResponse(
                                  code = "200",
                                  description = "The application is up.",
                                  example = "{\"status\":\"UP\"}",
                                  exampleName = "up"),
                          @OpenApiResponse(
                                  code = "503",
                                  description = "The application is down or out of service.",
                                  example = "{\"status\":\"DOWN\"}",
                                  exampleName = "down")
                  })
  })
  /**
   * Returns the aggregated health status of the application.
   *
   * @return the health response with an HTTP status matching the health
   */
  @GET("/health")
  public Response<Map<String, Object>> health() {
    final Health health = this.healthService.health();
    final var httpStatus = health.status().httpStatus();
    final var response = this.healthService.response(health);

    return Response.status(httpStatus).body(response);
  }

  @OpenApi({
          @OpenApiOperation(
                  operationId = "actuatorInfo",
                  summary = "Application information",
                  description = "Returns information about the application, the Java runtime and the host "
                          + "operating system.",
                  tags = {"Actuator"},
                  responses = @OpenApiResponse(
                          code = "200",
                          description = "The application information.",
                          example = "{\"app\":{\"name\":\"iridium-actuator\",\"version\":\"0.0.1\"},"
                                  + "\"runtime\":{\"name\":\"OpenJDK 64-Bit Server VM\",\"version\":\"25\","
                                  + "\"vendor\":\"Eclipse Adoptium\"},\"os\":{\"name\":\"Linux\","
                                  + "\"version\":\"6.8.0\",\"arch\":\"amd64\"}}",
                          exampleName = "application"))
  })
  /**
   * Returns application, runtime and operating system information.
   *
   * @return the information response
   */
  @GET("/info")
  public Response<Map<String, Object>> info() {
    return Response.ok(this.infoService.info());
  }

  @OpenApi({
          @OpenApiOperation(
                  operationId = "actuatorMetrics",
                  summary = "JVM metrics",
                  description = "Returns runtime metrics for the JVM, including memory usage, thread counts, "
                          + "class loading, garbage collection, system and runtime details.",
                  tags = {"Actuator"},
                  responses = @OpenApiResponse(
                          code = "200",
                          description = "The JVM metrics.",
                          example = "{\"uptime\":123456,\"startTime\":1700000000000,\"processors\":8,"
                                  + "\"memory\":{\"heap\":{\"used\":134217728,\"committed\":268435456,"
                                  + "\"max\":4294967296},\"nonHeap\":{\"used\":67108864,\"committed\":73400320,"
                                  + "\"max\":-1}},\"threads\":{\"count\":12,\"peak\":15,\"daemon\":8},"
                                  + "\"classes\":{\"loaded\":1234,\"total\":1300,\"unloaded\":66},"
                                  + "\"gc\":{\"count\":4,\"time\":120,\"collectors\":[{\"name\":"
                                  + "\"G1 Young Generation\",\"count\":4,\"time\":120}]},"
                                  + "\"system\":{\"name\":\"Linux\",\"version\":\"6.8.0\",\"arch\":\"amd64\","
                                  + "\"loadAverage\":0.42},\"runtime\":{\"java\":\"25\","
                                  + "\"vendor\":\"Eclipse Adoptium\",\"vm\":\"OpenJDK 64-Bit Server VM\","
                                  + "\"vmVersion\":\"25+36\"}}",
                          exampleName = "metrics"))
  })
  /**
   * Returns JVM runtime metrics.
   *
   * @return the metrics response
   */
  @GET("/metrics")
  public Response<Map<String, Object>> metrics() {
    return Response.ok(this.jvmMetricsService.metrics());
  }
}
