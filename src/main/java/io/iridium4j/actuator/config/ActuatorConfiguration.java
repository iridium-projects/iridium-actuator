package io.iridium4j.actuator.config;

import io.iridium4j.config.ConfigurationProperties;
import io.iridium4j.config.Default;

/**
 * Configuration for the actuator endpoints.
 *
 * @param healthDetails whether health responses include component details
 */
@ConfigurationProperties("iridium.actuator")
public record ActuatorConfiguration(
    @Default("false") boolean healthDetails) {
}
