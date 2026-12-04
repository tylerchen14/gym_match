package tyler.gymmatch.gymmatch.matching;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import tyler.gymmatch.gymmatch.matching.dto.*;

@Service
public class UserMatchService {

  private final UserMatchRepo repo;
  private final UserMatchMapper mapper;

  public UserMatchService(UserMatchRepo repo, UserMatchMapper mapper) {
    this.repo = repo;
    this.mapper = mapper;
  }

  public List<UserMatchResponse> search(UserMatchRequest.GET data) {

    Specification<UserMatch> spec =
        (root, query, cb) -> {
          List<Predicate> conditions = new ArrayList<>();

          if (data.id() != null && !data.id().isBlank()) {
            conditions.add(cb.equal(root.get("id"), data.id()));
          }

          if (data.userId() != null && !data.userId().isBlank()) {
            conditions.add(
                cb.or(
                    cb.equal(root.get("userA").get("Id"), data.userId()),
                    cb.equal(root.get("userB").get("Id"), data.userId())));
          }

          if (data.is_matched() != null) {
            conditions.add(
                data.is_matched()
                    ? cb.isNull(root.get("unmatchedAt"))
                    : cb.isNotNull(root.get("unmatchedAt")));
          }

          return cb.and(conditions.toArray(new Predicate[0]));
        };
    return repo.findAll(spec).stream().map(mapper::toResponse).toList();
  }
}
