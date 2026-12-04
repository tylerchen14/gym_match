package tyler.gymmatch.gymmatch.messaging;

import jakarta.validation.Valid;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tyler.gymmatch.gymmatch.messaging.dto.ChatMessageRequest;
import tyler.gymmatch.gymmatch.messaging.dto.ChatMessageResponse;
import tyler.gymmatch.gymmatch.security.GymMatchPrincipal;

@RestController
@RequestMapping("/api/matches/{matchId}/messages")
public class ChatMessageController {

  private ChatMessageService service;
  private SimpMessagingTemplate messagingTemplate;

  public ChatMessageController(
      ChatMessageService service, SimpMessagingTemplate messagingTemplate) {
    this.service = service;
    this.messagingTemplate = messagingTemplate;
  }

  @GetMapping
  public List<ChatMessageResponse> search(
      @PathVariable("matchId") String matchId,
      @ParameterObject @ModelAttribute ChatMessageRequest.GET data) {
    return service.search(matchId, data);
  }

  @PostMapping
  public ChatMessageResponse create(
      @AuthenticationPrincipal GymMatchPrincipal currentUser,
      @PathVariable("matchId") String matchId,
      @Valid @RequestBody ChatMessageRequest.CREATE data) {

    ChatMessageResponse message = service.create(matchId, currentUser.getId(), data);
    messagingTemplate.convertAndSend("/topic/matches/" + matchId, message);

    return message;
  }
}
