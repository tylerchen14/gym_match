package tyler.gymmatch.gymmatch.submission;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tyler.gymmatch.gymmatch.gym.Gym;
import tyler.gymmatch.gymmatch.gym.GymRepository;
import tyler.gymmatch.gymmatch.submission.dto.GymSubmissionRequest;
import tyler.gymmatch.gymmatch.submission.dto.GymSubmissionResponse;
import tyler.gymmatch.gymmatch.submission.enums.GymSubmissionEnums.SubmissionStatus;
import tyler.gymmatch.gymmatch.user.User;
import tyler.gymmatch.gymmatch.user.UserRepository;

@Service
public class GymSubmissionService {

  private final GymSubmissionRepo repo;
  private final GymSubmissionMapper mapper;
  private final UserRepository user_repo;
  private final GymRepository gym_repo;

  public GymSubmissionService(
      GymSubmissionRepo repo,
      GymSubmissionMapper mapper,
      UserRepository user_repo,
      GymRepository gym_repo) {
    this.repo = repo;
    this.mapper = mapper;
    this.user_repo = user_repo;
    this.gym_repo = gym_repo;
  }

  public List<GymSubmissionResponse> search(GymSubmissionRequest.GET data) {

    Specification<GymSubmission> spec =
        (root, query, cb) -> {
          List<Predicate> conditions = new ArrayList<>();

          if (data.id() != null && !data.id().isBlank()) {
            conditions.add(cb.equal(root.get("id"), data.id()));
          }

          if (data.googlePlaceId() != null && !data.googlePlaceId().isBlank()) {
            conditions.add(cb.equal(root.get("googlePlaceId"), data.googlePlaceId()));
          }

          if (data.name() != null && !data.name().isBlank()) {
            conditions.add(cb.equal(root.get("name"), "%" + data.name().trim() + "%"));
          }

          return cb.and(conditions.toArray(new Predicate[0]));
        };

    return repo.findAll(spec).stream().map(mapper::toResponse).toList();
  }

  @Transactional
  public GymSubmissionResponse create(String userId, GymSubmissionRequest.CREATE data) {

    if (repo.existsByGooglePlaceId(data.googlePlaceId())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "已有同樣的 GOOGLE PLACE ID");
    }

    User submittedBy =
        user_repo.findById(userId).orElseThrow(() -> new IllegalArgumentException("找不到使用者"));

    GymSubmission submission =
        new GymSubmission(
            data.googlePlaceId(),
            data.name(),
            data.address(),
            submittedBy,
            data.latitude(),
            data.longitude());

    GymSubmission saved = repo.save(submission);
    return mapper.toResponse(saved);
  }

  @Transactional
  public GymSubmissionResponse review(
      String userId, String submissionId, GymSubmissionRequest.REVIEW data) {

    SubmissionStatus status = data.status();

    if (status != SubmissionStatus.APPROVED && status != SubmissionStatus.REJECTED) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "審核結果只能是 APPROVED 或 REJECTED");
    }

    GymSubmission submission =
        repo.findById(submissionId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到提交紀錄"));

    if (!SubmissionStatus.PENDING.name().equals(submission.getStatus())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "這筆申請已經審核");
    }

    User reviewer =
        user_repo
            .findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到審核人"));

    if (status == SubmissionStatus.APPROVED) {

      Gym gym =
          gym_repo.save(
              new Gym(
                  submission.getName(),
                  submission.getAddress(),
                  submission.getLatitude(),
                  submission.getLongitude(),
                  null,
                  null,
                  null,
                  null));
      submission.setGym(gym);
      submission.approve(reviewer);

    } else {
      submission.reject(reviewer);
    }

    return mapper.toResponse(submission);
  }
}
