package tyler.gymmatch.gymmatch.matching.dto;

import java.time.Instant;
import java.time.LocalDate;

import tyler.gymmatch.gymmatch.user.enums.UserEnums;

public record UserMatchResponse(
    String id,
    UserItem userA,
    UserItem userB,
    Instant matchedAt,
    Instant unmatchedAt,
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
