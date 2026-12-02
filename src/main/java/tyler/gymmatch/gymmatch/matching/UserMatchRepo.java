package tyler.gymmatch.gymmatch.matching;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserMatchRepo
    extends JpaRepository<UserMatch, String>, JpaSpecificationExecutor<UserMatch> {

  Optional<UserMatch> findByUserA_IdAndUserB_IdAndUnmatchedAtIsNull(String userAId, String userBId);

  Optional<UserMatch> findByUserA_IdAndUserB_Id(String userAId, String userBId);
}
