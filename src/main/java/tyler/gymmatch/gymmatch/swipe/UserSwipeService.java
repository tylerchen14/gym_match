package tyler.gymmatch.gymmatch.swipe;

import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tyler.gymmatch.gymmatch.swipe.dto.*;
import tyler.gymmatch.gymmatch.user.User;
import tyler.gymmatch.gymmatch.user.UserRepository;

@Service
public class UserSwipeService {

  private final UserSwipeRepo repo;
  private final UserSwipeMapper mapper;
  private final UserRepository user_repo;

  public UserSwipeService(UserSwipeRepo repo, UserSwipeMapper mapper, UserRepository user_repo) {
    this.repo = repo;
    this.mapper = mapper;
    this.user_repo = user_repo;
  }

  public List<UserSwipeResponse> search(UserSwipeRequest.GET data) {

    Specification<UserSwipe> spec =
        (root, query, cb) -> {
          List<Predicate> conditions = new ArrayList<>();

          if (data.id() != null && !data.id().isBlank()) {
            conditions.add(cb.equal(root.get("id"), data.id()));
          }

          if (data.swiper_id() != null && !data.swiper_id().isBlank()) {
            conditions.add(cb.equal(root.get("swiper").get("id"), data.swiper_id()));
          }

          if (data.decision() != null) {
            conditions.add(cb.equal(root.get("decision"), data.decision().name()));
          }

          return cb.and(conditions.toArray(new Predicate[0]));
        };

    return repo.findAll(spec).stream().map(mapper::toResponse).toList();
  }

  @Transactional
  public UserSwipeResponse update(String swiperId, String targetUserId, UserSwipeRequest.PUT data) {

    if (swiperId.equals(targetUserId)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不能對自己滑動");
    }

    String decision = data.decision().name();
    Instant swipedAt = data.swipedAt() == null ? Instant.now() : data.swipedAt();

    UserSwipe swipe =
        repo.findBySwiper_IdAndTargetUser_Id(swiperId, targetUserId)
            .orElseGet(() -> {
              User swiper =
                  user_repo
                      .findById(swiperId)
                      .orElseThrow(
                          () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到滑動者"));

              User targetUser =
                  user_repo
                      .findById(targetUserId)
                      .orElseThrow(
                          () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到目標使用者"));

              return new UserSwipe(swiper, targetUser, decision, swipedAt);
            });

    mapper.update(data, swipe);

    return mapper.toResponse(repo.saveAndFlush(swipe));
  }
}
