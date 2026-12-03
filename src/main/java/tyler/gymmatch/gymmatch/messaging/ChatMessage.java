package tyler.gymmatch.gymmatch.messaging;

import jakarta.persistence.*;
import java.util.UUID;
import tyler.gymmatch.gymmatch.base.BaseEntity;
import tyler.gymmatch.gymmatch.matching.UserMatch;
import tyler.gymmatch.gymmatch.user.User;

@Entity
@Table(name = "chat_message")
public class ChatMessage extends BaseEntity {

  @Id
  @Column(nullable = false, length = 50, updatable = false)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "match_id", nullable = false)
  private UserMatch match;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "sender_id", nullable = false)
  private User sender;

  @Column(nullable = false, length = 2000)
  private String content;

  protected ChatMessage() {}

  public ChatMessage(UserMatch match, User sender, String content) {
    this.id = "msg_" + UUID.randomUUID();
    this.match = match;
    this.sender = sender;
    this.content = content;
  }

  public String getId() {
    return id;
  }

  public UserMatch getMatch() {
    return match;
  }

  public String getMatchId() {
    return match.getId();
  }

  public User getSender() {
    return sender;
  }

  public String getSenderId() {
    return sender.getId();
  }

  public String getContent() {
    return content;
  }
}
