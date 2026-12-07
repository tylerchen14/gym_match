package tyler.gymmatch.gymmatch.swipe;

import jakarta.validation.Valid;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tyler.gymmatch.gymmatch.security.GymMatchPrincipal;
import tyler.gymmatch.gymmatch.swipe.dto.*;

@RestController
@RequestMapping("/api/swipes")
public class UserSwipeController {

  private final UserSwipeService service;

  public UserSwipeController(UserSwipeService service) {
    this.service = service;
  }

  @GetMapping("/candidates")
  public List<UserSwipeCandidateResponse> getCandidates(
      @AuthenticationPrincipal GymMatchPrincipal currentUser) {
    return service.getCandidates(currentUser.getId());
  }

  @GetMapping
  public List<UserSwipeResponse> getSwipe(
      @ParameterObject @ModelAttribute UserSwipeRequest.GET data) {

    return service.search(data);
  }

  @GetMapping("/me")
  public List<UserSwipeResponse> getSwipe(@AuthenticationPrincipal GymMatchPrincipal currentUser) {

    String swiper_id = currentUser.getId();

    UserSwipeRequest.GET data = new UserSwipeRequest.GET(null, swiper_id, null);

    return service.search(data);
  }

  @PutMapping("/me/{targetUserId}")
  public UserSwipeResponse updateSwipe(
      @AuthenticationPrincipal GymMatchPrincipal currentUser,
      @PathVariable String targetUserId,
      @Valid @RequestBody UserSwipeRequest.PUT data) {

    return service.update(currentUser.getId(), targetUserId, data);
  }
}
