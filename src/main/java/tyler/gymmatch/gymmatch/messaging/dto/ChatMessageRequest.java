package tyler.gymmatch.gymmatch.messaging.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ChatMessageRequest {

  @Schema(name = "ChatMessageGetRequest")
  public record GET(
      String id,
      String sender_id,
      @Schema(defaultValue = "30") @Min(1) @Max(100) Integer limit,
      @Schema(defaultValue = "0") @Min(0) Integer offset) {

    public GET {
      if (limit == null) {
        limit = 30;
      }

      if (offset == null) {
        offset = 0;
      }
    }
  }

  @Schema(name = "ChatMessageCreateRequest")
  public record CREATE(@NotNull String sender_id, @NotNull String content) {}
}
