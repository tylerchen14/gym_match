package tyler.gymmatch.gymmatch.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;


public interface UserRepository
    extends JpaSpecificationExecutor<User>, JpaRepository<User, String> {

  boolean existsByAccount(String account);

  boolean existsByAccountAndIdNot(String account, String id);

  Optional<User> findByAccount(String account);

  

}
;
