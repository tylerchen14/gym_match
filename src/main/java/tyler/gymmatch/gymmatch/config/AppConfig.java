package tyler.gymmatch.gymmatch.config;

import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AppConfig {

  private final ZoneId timezone;

  public AppConfig(@Value("${TIMEZONE}") String timezone) {
    this.timezone = ZoneId.of(timezone);
  }

  public ZoneId getTimeZone() {
    return timezone;
  }
}
