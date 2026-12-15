package cc.asylum.iridium.actuator.service;

import cc.asylum.iridium.core.component.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Collects application, runtime and operating system information.
 */
@Component
public final class InfoService {

  /**
   * Returns the application information.
   *
   * @return the information mapped by section
   */
  public Map<String, Object> info() {
    final Map<String, Object> info = new LinkedHashMap<>();

    info.put("app", application());

    info.put("runtime", Map.of(
        "name", property("java.vm.name"),
        "version", property("java.version"),
        "vendor", property("java.vendor")));

    info.put("os", Map.of(
        "name", property("os.name"),
        "version", property("os.version"),
        "arch", property("os.arch")));

    return info;
  }

  private static Map<String, Object> application() {
    final Map<String, Object> app = new LinkedHashMap<>();
    app.put("name", "iridium-actuator");
    app.put("version", version());
    return app;
  }

  private static String version() {
    final Package pkg = InfoService.class.getPackage();
    final String version = pkg == null ? null : pkg.getImplementationVersion();

    return version == null || version.isBlank() ? "unknown" : version;
  }

  private static String property(final String name) {
    final String value = System.getProperty(name);
    return value == null ? "unknown" : value;
  }
}
