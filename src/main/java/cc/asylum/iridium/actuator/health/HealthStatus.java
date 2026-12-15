package cc.asylum.iridium.actuator.health;

/**
 * Health status of the application together with the HTTP status it maps to.
 */
public enum HealthStatus {

  /**
   * The component is down.
   */
  DOWN(503),
  /**
   * The component is out of service.
   */
  OUT_OF_SERVICE(503),
  /**
   * The component is up.
   */
  UP(200),
  /**
   * The component health is unknown.
   */
  UNKNOWN(200);

  private final int httpStatus;

  HealthStatus(final int httpStatus) {
    this.httpStatus = httpStatus;
  }

  /**
   * Returns the HTTP status code for this health status.
   *
   * @return the HTTP status code
   */
  public int httpStatus() {
    return httpStatus;
  }
}
