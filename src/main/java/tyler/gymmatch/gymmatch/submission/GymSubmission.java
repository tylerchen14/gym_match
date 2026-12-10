package tyler.gymmatch.gymmatch.submission;

import jakarta.persistence.*;
import java.util.Objects;
import java.util.UUID;
import tyler.gymmatch.gymmatch.base.BaseEntity;
import tyler.gymmatch.gymmatch.gym.Gym;
import tyler.gymmatch.gymmatch.submission.enums.GymSubmissionEnums;
import tyler.gymmatch.gymmatch.submission.enums.GymSubmissionEnums.SubmissionStatus;
import tyler.gymmatch.gymmatch.user.User;

@Entity
@Table(name = "gym_submission")
public class GymSubmission extends BaseEntity {

  @Id
  @Column(nullable = false, length = 50, updatable = false)
  private String id;

  @Column(nullable = false)
  private String googlePlaceId;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String address;

  @Column(nullable = false)
  private Double latitude;

  @Column(nullable = false)
  private Double longitude;

  @Column(nullable = false)
  private String status = SubmissionStatus.PENDING.name();

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "submitted_by", nullable = false)
  private User submittedBy;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reviewed_by")
  private User reviewedBy;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "gym_id")
  private Gym gym;

  protected GymSubmission() {}

  public GymSubmission(
      String googlePlaceId,
      String name,
      String address,
      User submittedBy,
      Double latitude,
      Double longitude) {

    this.id = "sub_" + UUID.randomUUID();
    this.googlePlaceId = googlePlaceId;
    this.name = name;
    this.address = address;
    this.latitude = latitude;
    this.longitude = longitude;

    this.submittedBy = submittedBy;
  }

  public String getId() {
    return id;
  }

  public String getGooglePlaceId() {
    return googlePlaceId;
  }

  public String getName() {
    return name;
  }

  public String getAddress() {
    return address;
  }

  public String getStatus() {
    return status;
  }

  public User getSubmittedBy() {
    return submittedBy;
  }

  public Double getLatitude() {
    return latitude;
  }

  public Double getLongitude() {
    return longitude;
  }

  public User getReviewedBy() {
    return reviewedBy;
  }

  public Gym getGym() {
    return gym;
  }

  public void approve(User reviewer) {
    this.status = SubmissionStatus.APPROVED.name();
    this.reviewedBy = Objects.requireNonNull(reviewer);
  }

  public void reject(User reviewer) {
    this.status = GymSubmissionEnums.SubmissionStatus.REJECTED.name();
    this.reviewedBy = Objects.requireNonNull(reviewer);
  }

  public void setGym(Gym gym) {
    this.gym = gym;
  }
}
