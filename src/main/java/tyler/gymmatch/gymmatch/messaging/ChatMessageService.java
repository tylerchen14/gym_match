package tyler.gymmatch.gymmatch.messaging;

import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tyler.gymmatch.gymmatch.matching.UserMatch;
import tyler.gymmatch.gymmatch.matching.UserMatchRepo;
import tyler.gymmatch.gymmatch.messaging.dto.ChatMessageRequest;
import tyler.gymmatch.gymmatch.messaging.dto.ChatMessageResponse;
import tyler.gymmatch.gymmatch.user.User;
import tyler.gymmatch.gymmatch.user.UserRepository;

@Service
public class ChatMessageService {

  private final ChatMessageRepo repo;
  private final ChatMessageMapper mapper;
  private final UserMatchRepo match_repo;
  private final UserRepository user_repo;

  public ChatMessageService(
      ChatMessageRepo repo,
      ChatMessageMapper mapper,
      UserMatchRepo match_repo,
      UserRepository user_repo) {
    this.repo = repo;
    this.mapper = mapper;
    this.match_repo = match_repo;
    this.user_repo = user_repo;
  }

  public List<ChatMessageResponse> search(String matchId, ChatMessageRequest.GET data) {

    Specification<ChatMessage> spec =
        (root, query, cb) -> {
          List<Predicate> conditions = new ArrayList<>();

          conditions.add(cb.equal(root.get("match").get("id"), matchId));

          if (data.id() != null && !data.id().isBlank()) {
            conditions.add(cb.equal(root.get("id"), data.id()));
          }

          if (data.sender_id() != null && !data.sender_id().isBlank()) {
            conditions.add(cb.equal(root.get("sender").get("id"), data.sender_id()));
          }

          return cb.and(conditions.toArray(new Predicate[0]));
        };

    int offset = data.offset();
    int limit = data.limit();

    if (offset % limit != 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "offset 必須是 limit 的倍數");
    }

    Sort sort = Sort.by(Sort.Order.asc("createdAt"));
    PageRequest pageRequest = PageRequest.of(offset / limit, limit, sort);

    return repo.findAll(spec, pageRequest).stream().map(mapper::toResponse).toList();
  }

  @Transactional
  public ChatMessageResponse create(String matchId, ChatMessageRequest.CREATE data) {

    String sender_id = data.sender_id();

    User user =
        user_repo
            .findById(sender_id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到用戶"));

    UserMatch match =
        match_repo
            .findById(matchId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到配對"));

    boolean isParticipant =
        sender_id.equals(match.getUserAId()) || sender_id.equals(match.getUserBId());

    if (!isParticipant) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "發送者不在這筆配對中");
    }

    ChatMessage item = new ChatMessage(match, user, data.content());
    ChatMessage saved = repo.save(item);

    return mapper.toResponse(saved);
  }
}
