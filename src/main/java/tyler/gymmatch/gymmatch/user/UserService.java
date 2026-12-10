package tyler.gymmatch.gymmatch.user;

import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tyler.gymmatch.gymmatch.gym.Gym;
import tyler.gymmatch.gymmatch.gym.GymMapper;
import tyler.gymmatch.gymmatch.gym.GymRepository;
import tyler.gymmatch.gymmatch.membership.UserGym;
import tyler.gymmatch.gymmatch.membership.UserGymRepository;
import tyler.gymmatch.gymmatch.membership.UserGymService;
import tyler.gymmatch.gymmatch.membership.dto.UserGymRequest;
import tyler.gymmatch.gymmatch.user.dto.UserRequest;
import tyler.gymmatch.gymmatch.user.dto.UserResponse;
import tyler.gymmatch.gymmatch.user.enums.UserEnums;

@Service
public class UserService {

  private final UserRepository repo;
  private final UserMapper mapper;
  private final PasswordEncoder passwordEncoder;
  private final GymRepository gymRepo;
  private final UserGymRepository userGymRepo;
  private final UserGymService userGymService;
  private final GymMapper gymMapper;

  public UserService(
      UserRepository repo,
      UserMapper mapper,
      PasswordEncoder passwordEncoder,
      GymRepository gymRepo,
      UserGymRepository userGymRepo,
      UserGymService userGymService,
      GymMapper gymMapper) {
    this.repo = repo;
    this.mapper = mapper;
    this.passwordEncoder = passwordEncoder;
    this.gymRepo = gymRepo;
    this.userGymRepo = userGymRepo;
    this.userGymService = userGymService;
    this.gymMapper = gymMapper;
  }

  public List<UserResponse> get(UserRequest.GET data) {

    Specification<User> spec =
        (root, query, cb) -> {
          List<Predicate> conditions = new ArrayList<>();

          if (data.id() != null && !data.id().isBlank()) {
            conditions.add(cb.equal(root.get("id"), data.id()));
          }

          if (data.name() != null && !data.name().isBlank()) {
            conditions.add(cb.like(root.get("name"), "%" + data.name() + "%"));
          }

          if (data.account() != null && !data.account().isBlank()) {
            conditions.add(cb.equal(root.get("account"), data.account()));
          }

          if (data.role() != null) {
            conditions.add(cb.equal(root.get("role"), data.role()));
          }

          return cb.and(conditions.toArray(new Predicate[0]));
        };

    return repo.findAll(spec).stream().map(this::toUserResponse).toList();
  }

  @Transactional
  public UserResponse create(UserRequest.POST data) {
    if (repo.existsByAccount(data.account())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "帳號已存在");
    }

    Set<String> gymIds = data.gymIds() == null ? new HashSet<>() : new HashSet<>(data.gymIds());

    List<Gym> gyms = gymRepo.findAllById(gymIds);

    Set<String> existingIds = gyms.stream().map(Gym::getId).collect(Collectors.toSet());

    Set<String> missingIds = new HashSet<>(gymIds);

    missingIds.removeAll(existingIds);

    if (!missingIds.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到健身房: " + missingIds);
    }

    User item =
        new User(
            data.account(),
            passwordEncoder.encode(data.password()),
            data.name(),
            data.gender(),
            data.birthday());

    User saved = repo.save(item);

    List<UserGym> userGyms = gyms.stream().map(saved::addGym).toList();

    userGymRepo.saveAll(userGyms);

    return toUserResponse(saved);
  }

  @Transactional
  public UserResponse user_join_gym(String userId, String gymId, UserRequest.JOIN_GYM data) {

    double latitude = data.latitude();
    double longitude = data.longitude();
    Instant joinedAt = data.joinedAt();

    if (!Double.isFinite(latitude)
        || latitude < -90
        || latitude > 90
        || !Double.isFinite(longitude)
        || longitude < -180
        || longitude > 180) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "經緯度超出有效範圍");
    }

    Gym gym =
        gymRepo
            .findById(gymId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到健身房"));

    double distance = distanceInMeters(latitude, longitude, gym.getLatitude(), gym.getLongitude());

    if (distance > 100) {
      throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "請到健身房 100 公尺內再加入");
    }

    UserGymRequest.POST item =
        new UserGymRequest.POST(
            userId, gymId, joinedAt != null ? joinedAt : Instant.now());

    userGymService.create(item);

    User user =
        repo.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到用戶"));

    return toUserResponse(user);
  }

  private double distanceInMeters(double lat1, double lon1, double lat2, double lon2) {

    double latDiff = Math.toRadians(lat2 - lat1);
    double lonDiff = Math.toRadians(lon2 - lon1);

    double sinLat = Math.sin(latDiff / 2);
    double sinLon = Math.sin(lonDiff / 2);

    double a =
        sinLat * sinLat
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * sinLon * sinLon;

    return 2 * 6_371_000 * Math.asin(Math.sqrt(Math.min(1.0, a)));
  }

  @Transactional
  public UserResponse update(String userId, UserRequest.PATCH data) {
    User user =
        repo.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到用戶"));

    if (data.account() != null && repo.existsByAccountAndIdNot(data.account(), userId)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "帳號已存在");
    }

    mapper.update(data, user);

    return toUserResponse(user);
  }

  @Transactional
  public UserResponse update_role(String userId, UserEnums.Role role) {
    User user =
        repo.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到用戶"));

    user.setRole(role);
    return toUserResponse(user);
  }

  @Transactional
  public void delete(String userId) {
    User user =
        repo.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到用戶"));

    repo.delete(user);
  }

  private UserResponse toUserResponse(User user) {
    List<UserResponse.GymItem> gyms =
        user.getUserGyms().stream()
            .map(userGym -> {
              Gym gym = userGym.getGym();
              long userCount = userGymRepo.countByGym_Id(gym.getId());

              return new UserResponse.GymItem(
                  userGym.getJoinedAt(), gymMapper.toResponse(gym, userCount));
            })
            .toList();

    return mapper.toResponse(user, gyms);
  }
}
