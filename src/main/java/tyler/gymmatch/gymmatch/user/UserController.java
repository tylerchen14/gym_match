package tyler.gymmatch.gymmatch.user;

import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tyler.gymmatch.gymmatch.membership.UserGymService;
import tyler.gymmatch.gymmatch.security.GymMatchPrincipal;
import tyler.gymmatch.gymmatch.user.dto.UserRequest;
import tyler.gymmatch.gymmatch.user.dto.UserResponse;
import tyler.gymmatch.gymmatch.user.enums.UserEnums;

@RestController
@RequestMapping("/api/users")
public class UserController {

  private final UserService userService;
  private final UserGymService userGymService;

  public UserController(UserService userService, UserGymService userGymService) {
    this.userService = userService;
    this.userGymService = userGymService;
  }

  @GetMapping
  public List<UserResponse> getUser(@ParameterObject @ModelAttribute UserRequest.GET data) {
    return userService.get(data);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public UserResponse createUser(@Valid @RequestBody UserRequest.POST data) {
    return userService.create(data);
  }

  @PostMapping("/{userId}/gyms/{gymId}")
  @ResponseStatus(HttpStatus.CREATED)
  public UserResponse addUserGym(
      @PathVariable("userId") String userId,
      @PathVariable("gymId") String gymId,
      @RequestParam(value = "joinedAt", required = false) Instant joinedAt) {

    return userService.add_user_gym(userId, gymId, joinedAt);
  }

  @PostMapping("/me/gyms/{gymId}")
  @ResponseStatus(HttpStatus.CREATED)
  public UserResponse addMeGym(
      @AuthenticationPrincipal GymMatchPrincipal currentUser,
      @PathVariable("gymId") String gymId,
      @RequestParam(value = "joinedAt", required = false) Instant joinedAt) {

    return userService.add_user_gym(currentUser.getId(), gymId, joinedAt);
  }

  @PatchMapping("/{userId}")
  public UserResponse patchUser(
      @Valid @RequestBody UserRequest.PATCH data, @PathVariable("userId") String userId) {
    return userService.update(userId, data);
  }

  @PatchMapping("/me")
  public UserResponse patchMe(
      @AuthenticationPrincipal GymMatchPrincipal currentUser,
      @Valid @RequestBody UserRequest.PATCH data) {
    return userService.update(currentUser.getId(), data);
  }

  @PatchMapping("/{userId}/role/{role}")
  public UserResponse updateUserRole(
      @PathVariable("userId") String userId, @PathVariable("role") UserEnums.Role role) {
    return userService.update_role(userId, role);
  }

  @DeleteMapping("/{userId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteUser(@PathVariable("userId") String userId) {
    userService.delete(userId);
  }

  @DeleteMapping("/{userId}/gyms/{gymId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void removeUserGym(
      @PathVariable("userId") String userId, @PathVariable("gymId") String gymId) {
    userGymService.delete_user_gym(userId, gymId);
  }

  @DeleteMapping("/me/gyms/{gymId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void removeUserGym(
      @AuthenticationPrincipal GymMatchPrincipal currentUser, @PathVariable("gymId") String gymId) {
    userGymService.delete_user_gym(currentUser.getId(), gymId);
  }
}
