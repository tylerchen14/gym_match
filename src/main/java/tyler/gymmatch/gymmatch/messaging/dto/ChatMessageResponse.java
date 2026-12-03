package tyler.gymmatch.gymmatch.messaging.dto;

import java.time.Instant;
import java.time.LocalDate;

import tyler.gymmatch.gymmatch.user.enums.UserEnums;

public record ChatMessageResponse(
    String id,
    MatchItem match,
    UserItem sender,
    String content,
    Instant created_at,
    Instant updated_at) {

  public record UserItem(
      String id,
      String name,
      String account,
      UserEnums.Gender gender,
      LocalDate birthday,
      UserEnums.Role role) {}

  public record MatchItem(String id) {}
}
