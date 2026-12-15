package cc.asylum.iridium.actuator.config;

import cc.asylum.iridium.config.ConfigurationProperties;
import cc.asylum.iridium.config.Default;

/**
 * Configuration for the actuator endpoints.
 *
 * @param healthDetails whether health responses include component details
 */
@ConfigurationProperties("iridium.actuator")
public record ActuatorConfiguration(
    @Default("false") boolean healthDetails) {
}
