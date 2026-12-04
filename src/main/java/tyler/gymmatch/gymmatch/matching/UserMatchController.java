package tyler.gymmatch.gymmatch.matching;

import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tyler.gymmatch.gymmatch.matching.dto.UserMatchRequest;
import tyler.gymmatch.gymmatch.matching.dto.UserMatchResponse;
import tyler.gymmatch.gymmatch.security.GymMatchPrincipal;

@RestController
@RequestMapping("/api/matches")
public class UserMatchController {

  private final UserMatchService service;

  public UserMatchController(UserMatchService service) {
    this.service = service;
  }

  @GetMapping
  public List<UserMatchResponse> search(
      @ParameterObject @ModelAttribute UserMatchRequest.GET data) {
    return service.search(data);
  }

  @GetMapping("/me")
  public List<UserMatchResponse> search(@AuthenticationPrincipal GymMatchPrincipal currentUser) {

    String userId = currentUser.getId();
    UserMatchRequest.GET data = new UserMatchRequest.GET(null, userId, null);

    return service.search(data);
  }
}
