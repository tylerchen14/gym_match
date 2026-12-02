package tyler.gymmatch.gymmatch.matching;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import tyler.gymmatch.gymmatch.base.BaseEntity;
import tyler.gymmatch.gymmatch.user.User;

@Entity
@Table(
    name = "user_match",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_user_match_pair",
            columnNames = {"user_a_id", "user_b_id"}))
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

  private Instant unmatchedAt;

  protected UserMatch() {}

  public UserMatch(User userA, User userB, Instant matchedAt) {
    this.id = "match_" + UUID.randomUUID();
    this.userA = userA;
    this.userB = userB;
    this.matchedAt = matchedAt;
  }

  public String getId() {
    return id;
  }

  public User getUserA() {
    return userA;
  }

  public String getUserAId() {
    return userA.getId();
  }

  public User getUserB() {
    return userB;
  }

  public String getUserBId() {
    return userB.getId();
  }

  public Instant getMatchedAt() {
    return matchedAt;
  }

  public Instant getUnmatchedAt() {
    return unmatchedAt;
  }

  public void setUnmatchedAt(Instant unmatchedAt) {
    this.unmatchedAt = unmatchedAt;
  }
}
