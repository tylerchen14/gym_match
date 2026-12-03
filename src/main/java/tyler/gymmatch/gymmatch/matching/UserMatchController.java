package tyler.gymmatch.gymmatch.matching;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tyler.gymmatch.gymmatch.matching.dto.UserMatchRequest;
import tyler.gymmatch.gymmatch.matching.dto.UserMatchResponse;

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
}
