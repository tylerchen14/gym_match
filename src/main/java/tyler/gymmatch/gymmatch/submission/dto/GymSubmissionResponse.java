package tyler.gymmatch.gymmatch.submission.dto;

import java.time.Instant;
import tyler.gymmatch.gymmatch.submission.enums.GymSubmissionEnums;

public record GymSubmissionResponse(
    String id,
    String googlePlaceId,
    String name,
    String address,
    GymSubmissionEnums.SubmissionStatus status,
    UserItem submittedBy,
    UserItem reviewedBy,
    GymItem gym,
    Instant created_at,
    Instant updated_at) {

  public record UserItem(String id, String account, String name) {}

  public record GymItem(String id, String name) {}
}
