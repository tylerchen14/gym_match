package tyler.gymmatch.gymmatch.matching.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public class UserMatchRequest {

  @Schema(name = "UserMatchGetRequest")
  public record GET(String id, String userId, Boolean is_matched) {}
}
