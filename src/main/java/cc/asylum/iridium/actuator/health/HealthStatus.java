package cc.asylum.iridium.actuator.health;

public enum HealthStatus {

  DOWN(503),
  OUT_OF_SERVICE(503),
  UP(200),
  UNKNOWN(200);

  private final int httpStatus;

  HealthStatus(final int httpStatus) {
    this.httpStatus = httpStatus;
  }

  public int httpStatus() {
    return httpStatus;
  }
}
