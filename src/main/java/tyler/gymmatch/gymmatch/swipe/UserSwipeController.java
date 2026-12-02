package tyler.gymmatch.gymmatch.swipe;

import jakarta.validation.Valid;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tyler.gymmatch.gymmatch.swipe.dto.*;

@RestController
@RequestMapping("/api/swipes")
public class UserSwipeController {

  private final UserSwipeService service;

  public UserSwipeController(UserSwipeService service) {
    this.service = service;
  }

  @GetMapping
  public List<UserSwipeResponse> getSwipe(
      @ParameterObject @ModelAttribute UserSwipeRequest.GET data) {

    return service.search(data);
  }

  @PutMapping("/{swiperId}/{targetUserId}")
  public UserSwipeResponse updateSwipe(
      @PathVariable String swiperId,
      @PathVariable String targetUserId,
      @Valid @RequestBody UserSwipeRequest.PUT data) {

    return service.update(swiperId, targetUserId, data);
  }
}
