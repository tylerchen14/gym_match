package tyler.gymmatch.gymmatch.submission;

import jakarta.validation.Valid;
import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import tyler.gymmatch.gymmatch.submission.dto.GymSubmissionRequest;
import tyler.gymmatch.gymmatch.submission.dto.GymSubmissionResponse;
import tyler.gymmatch.gymmatch.security.GymMatchPrincipal;

@RestController
@RequestMapping("/api/submissions")
public class GymSubmissionController {

  private final GymSubmissionService service;

  public GymSubmissionController(GymSubmissionService service) {
    this.service = service;
  }

  @GetMapping
  public List<GymSubmissionResponse> search(
      @ParameterObject @ModelAttribute GymSubmissionRequest.GET data) {
    return service.search(data);
  }

  @PostMapping
  public GymSubmissionResponse create(
      @AuthenticationPrincipal GymMatchPrincipal currentUser,
      @Valid @RequestBody GymSubmissionRequest.CREATE data) {
    return service.create(currentUser.getId(), data);
  }

  @PatchMapping("/{submissionId}")
  public GymSubmissionResponse review(
      @AuthenticationPrincipal GymMatchPrincipal currentUser,
      @PathVariable("submissionId") String submissionId,
    @Valid @RequestBody GymSubmissionRequest.REVIEW data) {
    return service.review(currentUser.getId(), submissionId, data);
  }
}
