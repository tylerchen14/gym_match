package tyler.gymmatch.gymmatch.swipe;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserSwipeRepo
    extends JpaRepository<UserSwipe, String>, JpaSpecificationExecutor<UserSwipe> {

  Optional<UserSwipe> findBySwiper_IdAndTargetUser_Id(String swiperId, String targetUserId);

  
}
