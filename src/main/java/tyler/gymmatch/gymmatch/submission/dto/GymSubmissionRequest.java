package tyler.gymmatch.gymmatch.submission.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tyler.gymmatch.gymmatch.submission.enums.GymSubmissionEnums;

public class GymSubmissionRequest {

  @Schema(name = "GymSubmissionGetRequest")
  public record GET(String id, String googlePlaceId, String name) {}

  @Schema(name = "GymSubmissionCreateRequest")
  public record CREATE(
      @NotBlank String googlePlaceId,
      @NotBlank String name,
      @NotBlank String address,
      @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
      @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude) {}

  @Schema(name = "GymSubmissionReviewRequest")
  public record REVIEW(GymSubmissionEnums.SubmissionStatus status) {}
}
