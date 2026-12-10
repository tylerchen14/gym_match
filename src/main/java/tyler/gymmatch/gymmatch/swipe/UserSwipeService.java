package tyler.gymmatch.gymmatch.swipe;

import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tyler.gymmatch.gymmatch.config.AppConfig;
import tyler.gymmatch.gymmatch.matching.UserMatch;
import tyler.gymmatch.gymmatch.matching.UserMatchRepo;
import tyler.gymmatch.gymmatch.membership.UserGym;
import tyler.gymmatch.gymmatch.swipe.dto.*;
import tyler.gymmatch.gymmatch.swipe.enums.UserSwipeEnum;
import tyler.gymmatch.gymmatch.user.User;
import tyler.gymmatch.gymmatch.user.UserRepository;

@Service
public class UserSwipeService {

  private final UserSwipeRepo repo;
  private final UserSwipeMapper mapper;
  private final UserRepository user_repo;
  private final UserMatchRepo match_repo;
  private final AppConfig config;

  public UserSwipeService(
      UserSwipeRepo repo,
      UserSwipeMapper mapper,
      UserRepository user_repo,
      UserMatchRepo match_repo,
      AppConfig config) {
    this.repo = repo;
    this.mapper = mapper;
    this.user_repo = user_repo;
    this.match_repo = match_repo;
    this.config = config;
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

  @Transactional(readOnly = true)
  public List<UserSwipeCandidateResponse> getCandidates(String swiperId) {

    LocalDate today = LocalDate.now(config.getTimeZone());

    Specification<User> spec =
        (candidate, query, cb) -> {
          var candidateId = candidate.get("id");

          var sameGym = query.subquery(Integer.class);
          var myGym = sameGym.from(UserGym.class);
          var candidateGym = sameGym.from(UserGym.class);

          sameGym
              .select(cb.literal(1))
              .where(
                  cb.equal(myGym.get("user").get("id"), swiperId),
                  cb.equal(candidateGym.get("user").get("id"), candidateId),
                  cb.equal(myGym.get("gym").get("id"), candidateGym.get("gym").get("id")));

          var matchBefore = query.subquery(Integer.class);
          var match = matchBefore.from(UserMatch.class);
          var userAId = match.get("userA").get("id");
          var userBId = match.get("userB").get("id");

          matchBefore
              .select(cb.literal(1))
              .where(
                  cb.or(
                      cb.and(cb.equal(userAId, swiperId), cb.equal(userBId, candidateId)),
                      cb.and(cb.equal(userBId, swiperId), cb.equal(userAId, candidateId))));

          return cb.and(
              cb.notEqual(candidateId, swiperId),
              cb.exists(sameGym),
              cb.not(cb.exists(matchBefore)));
        };

    return user_repo.findAll(spec).stream()
        .map(candidate -> {
          LocalDate birthday = candidate.getBirthday();
          Integer age = birthday == null ? null : Period.between(birthday, today).getYears();

          var gyms =
              candidate.getUserGyms().stream()
                  .map(UserGym::getGym)
                  .map(gym -> new UserSwipeCandidateResponse.GymItem(gym.getId(), gym.getName()))
                  .toList();

          return new UserSwipeCandidateResponse(candidate.getId(), candidate.getName(), age, gyms);
        })
        .toList();
  }

  @Transactional
  public UserSwipeResponse update(String swiperId, String targetUserId, UserSwipeRequest.PUT data) {

    if (swiperId.equals(targetUserId)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不能對自己滑動");
    }

    boolean swiperFirst = swiperId.compareTo(targetUserId) < 0;
    String lockUserId = swiperFirst ? swiperId : targetUserId;
    String notFoundMessage = swiperFirst ? "找不到滑動者" : "找不到目標用戶";

    user_repo
        .findByIdForUpdate(lockUserId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, notFoundMessage));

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

    UserSwipe savedSwipe = repo.saveAndFlush(swipe);

    updateMatchStatus(savedSwipe);

    return mapper.toResponse(savedSwipe);
  }

  private void updateMatchStatus(UserSwipe swipe) {
    String swiperId = swipe.getSwiperId();
    String targetUserId = swipe.getTargetUserId();

    boolean swiperFirst = swiperId.compareTo(targetUserId) < 0;
    String userAId = swiperFirst ? swiperId : targetUserId;
    String userBId = swiperFirst ? targetUserId : swiperId;

    if (UserSwipeEnum.Decision.PASS.name().equals(swipe.getDecision())) {
      match_repo
          .findByUserA_IdAndUserB_IdAndUnmatchedAtIsNull(userAId, userBId)
          .ifPresent(match -> match.setUnmatchedAt(Instant.now()));

      return;
    }

    boolean likedBack =
        (repo.findBySwiper_IdAndTargetUser_Id(targetUserId, swiperId)
                .filter(reverseSwipe ->
                    UserSwipeEnum.Decision.LIKE.name().equals(reverseSwipe.getDecision())))
            .isPresent();

    if (!likedBack) {
      return;
    }

    match_repo
        .findByUserA_IdAndUserB_Id(userAId, userBId)
        .ifPresentOrElse(
            match -> match.setUnmatchedAt(null),
            () -> {
              User userA = swiperFirst ? swipe.getSwiper() : swipe.getTargetUser();
              User userB = swiperFirst ? swipe.getTargetUser() : swipe.getSwiper();

              match_repo.save(new UserMatch(userA, userB, Instant.now()));
            });
  }
}
