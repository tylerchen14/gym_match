package tyler.gymmatch.gymmatch.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

public class GymMatchPrincipal extends User {
  private final String id;

  public GymMatchPrincipal(String id, UserDetails user_details) {
    super(user_details.getUsername(), user_details.getPassword(), user_details.getAuthorities());
    this.id = id;
  }

  public String getId() {
    return id;
  }
}
