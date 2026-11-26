package tyler.gymmatch.gymmatch.membership;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tyler.gymmatch.gymmatch.gym.Gym;
import tyler.gymmatch.gymmatch.gym.GymRepository;
import tyler.gymmatch.gymmatch.membership.dto.UserGymRequest;
import tyler.gymmatch.gymmatch.membership.dto.UserGymResponse;
import tyler.gymmatch.gymmatch.user.User;
import tyler.gymmatch.gymmatch.user.UserRepository;

@Service
public class UserGymService {

  private final UserGymRepository repo;
  private final UserGymMapper mapper;
  private final UserRepository userRepo;
  private final GymRepository gymRepo;

  public UserGymService(
      UserGymRepository repo,
      UserGymMapper mapper,
      UserRepository userRepo,
      GymRepository gymRepo) {
    this.repo = repo;
    this.mapper = mapper;
    this.userRepo = userRepo;
    this.gymRepo = gymRepo;
  }

  @Transactional
  public UserGymResponse create(UserGymRequest.POST data) {

    User user = userRepo
        .findById(data.userId())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到用戶"));

    Gym gym = gymRepo
        .findById(data.gymId())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到健身房"));

    if (repo.findByUser_IdAndGym_Id(data.userId(), data.gymId()).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "使用者已加入這間健身房");
    }

    UserGym item = user.addGym(gym);

    UserGym saved = repo.save(item);

    return mapper.toResponse(saved);
  };

  @Transactional
  public void delete_user_gym(
      String userId,
      String gymId) {

    UserGym item = repo.findByUser_IdAndGym_Id(userId, gymId).orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND, "找不到使用者與健身房的對應資料"));

    repo.delete(item);
  }

  @Transactional
  public void delete(
      String usergymId) {

    UserGym item = repo.findById(usergymId).orElseThrow(() -> new ResponseStatusException(
        HttpStatus.NOT_FOUND, "找不到關連資料"));

    repo.delete(item);
  }
}
