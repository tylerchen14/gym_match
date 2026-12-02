package tyler.gymmatch.gymmatch.matching;

import jakarta.persistence.*;
import java.time.Instant;
import tyler.gymmatch.gymmatch.base.BaseEntity;
import tyler.gymmatch.gymmatch.user.User;

@Entity
@Table(name = "user_match",
     uniqueConstraints = @UniqueConstraint(
        name = "uq_user_match_pair",
        columnNames = {"user_a_id", "user_b_id"}
    )
)
public class UserMatch extends BaseEntity {

  @Id
  @Column(nullable = false, length = 50, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_a_id", nullable = false)
  private User userA;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_b_id", nullable = false)
  private User userB;

  @Column(nullable = false)
  private Instant matchedAt;
}
