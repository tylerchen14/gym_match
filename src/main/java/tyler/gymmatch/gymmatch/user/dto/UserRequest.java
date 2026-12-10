package tyler.gymmatch.gymmatch.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import tyler.gymmatch.gymmatch.user.enums.UserEnums;

public class UserRequest {

  @Schema(name = "UserGetRequest")
  public record GET(String id, String account, String name, UserEnums.Role role) {}

  @Schema(name = "UserCreateRequest")
  public record POST(
      @Schema(example = "tyler") @NotBlank String account,
      @Schema(example = "0000") @NotBlank String password,
      @Schema(example = "小明") @NotBlank String name,
      @Schema(example = "MALE") @NotNull UserEnums.Gender gender,
      @Schema(example = "1998-05-20") @Past LocalDate birthday,
      @Schema(example = "[\"gym_001\", \"gym_002\"]") List<@NotBlank String> gymIds) {}

  @Schema(name = "UserUpdateRequest")
  public record PATCH(
      @Schema(example = "tyler_fixed") String account,
      @Schema(example = "阿多多") String name,
      @Schema(example = "OTHER") UserEnums.Gender gender,
      @Schema(example = "2018-02-20") @Past LocalDate birthday,
      @Schema(example = "[\"gym_001\", \"gym_002\"]") List<@NotBlank String> gymIds) {}

  @Schema(name = "UserJoinGymRequest")
  public record JOIN_GYM(
      @Schema(example = "2023-01-01T00:00:00Z") Instant joinedAt,
      @NotNull @Schema(example = "25.033964") Double latitude,
      @NotNull @Schema(example = "121.564468") Double longitude) {}
}
