package tyler.gymmatch.gymmatch.swipe.dto;

import java.time.Instant;
import java.time.LocalDate;
import tyler.gymmatch.gymmatch.swipe.enums.UserSwipeEnum;
import tyler.gymmatch.gymmatch.user.enums.UserEnums;

public record UserSwipeResponse(
    String id,
    UserItem swiper,
    UserItem targetUser,
    UserSwipeEnum.Decision decision,
    Instant swipedAt,
    Instant created_at,
    Instant updated_at) {

  public record UserItem(
      String id,
      String name,
      String account,
      UserEnums.Gender gender,
      LocalDate birthday,
      UserEnums.Role role) {}
}
