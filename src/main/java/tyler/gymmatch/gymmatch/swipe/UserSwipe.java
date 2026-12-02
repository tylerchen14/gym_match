package tyler.gymmatch.gymmatch.swipe;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import tyler.gymmatch.gymmatch.base.BaseEntity;
import tyler.gymmatch.gymmatch.user.User;

@Entity
@Table(
    name = "user_swipe",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_user_swipe_pair",
            columnNames = {"swiper_id", "target_user_id"}))
public class UserSwipe extends BaseEntity {

  @Id
  @Column(nullable = false, length = 50, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "swiper_id", nullable = false)
  private User swiper;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "target_user_id", nullable = false)
  private User targetUser;

  @Column(nullable = false)
  private String decision;

  @Column(nullable = false)
  private Instant swipedAt;

  protected UserSwipe() {}

  public UserSwipe(User swiper, User targetUser, String decision, Instant swipedAt) {
    this.id = "swipe_" + UUID.randomUUID();
    this.swiper = swiper;
    this.targetUser = targetUser;
    this.decision = decision;
    this.swipedAt = swipedAt;
  }

  public String getId() {
    return id;
  }

  public User getSwiper() {
    return swiper;
  }

  public String getSwiperId() {
    return swiper.getId();
  }

  public User getTargetUser() {
    return targetUser;
  }

  public String getTargetUserId() {
    return targetUser.getId();
  }

  public String getDecision() {
    return decision;
  }

  public Instant getSwipedAt() {
    return swipedAt;
  }

  public void setSwipedAt(Instant swipedAt) {
    this.swipedAt = swipedAt;
  }

  public void setDecision(String decision) {
    this.decision = decision;
  }
}
