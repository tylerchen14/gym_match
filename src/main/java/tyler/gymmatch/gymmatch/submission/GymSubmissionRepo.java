package tyler.gymmatch.gymmatch.submission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GymSubmissionRepo
    extends JpaRepository<GymSubmission, String>, JpaSpecificationExecutor<GymSubmission> {

  boolean existsByGooglePlaceId(String GooglePlaceId);
}
