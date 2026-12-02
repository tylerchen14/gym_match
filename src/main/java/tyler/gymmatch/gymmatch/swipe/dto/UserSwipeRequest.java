package tyler.gymmatch.gymmatch.swipe.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import tyler.gymmatch.gymmatch.swipe.enums.UserSwipeEnum;

public class UserSwipeRequest {

  @Schema(name = "UserSwipeGetRequest")
  public record GET(String id, String swiper_id, UserSwipeEnum.Decision decision) {}

  @Schema(name = "UserSwipePutRequest")
  public record PUT(
      @NotNull(message = "滑卡決定為必填") UserSwipeEnum.Decision decision, Instant swipedAt) {}
}
