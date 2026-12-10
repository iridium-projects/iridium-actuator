package cc.asylum.iridium.actuator.config;

import cc.asylum.iridium.config.ConfigurationProperties;
import cc.asylum.iridium.config.Default;

@ConfigurationProperties("iridium.actuator")
public record ActuatorConfiguration(
    @Default("false") boolean healthDetails) {
}
