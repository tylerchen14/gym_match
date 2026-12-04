package tyler.gymmatch.gymmatch.security;

import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Parameter;
import tyler.gymmatch.gymmatch.user.UserMapper;
import tyler.gymmatch.gymmatch.user.UserRepository;
import tyler.gymmatch.gymmatch.user.dto.UserResponse;

@RestController
@RequestMapping("/api")
public class AuthController {

  private final UserRepository repo;
  private final UserMapper mapper;

  public AuthController(UserRepository repo, UserMapper mapper) {
    this.repo = repo;
    this.mapper = mapper;
  }

  @GetMapping("/me")
  public UserResponse me(Principal principal) {

    var user =
        repo.findByAccount(principal.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "登入帳號不存在"));

    return mapper.toResponse(user);
  }

  @GetMapping("/csrf")
  public CsrfToken csrf(@Parameter (hidden = true)  CsrfToken token) {
    return token;
  }
}
