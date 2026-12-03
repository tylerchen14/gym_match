package tyler.gymmatch.gymmatch.messaging;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tyler.gymmatch.gymmatch.matching.UserMatch;
import tyler.gymmatch.gymmatch.messaging.dto.ChatMessageResponse;
import tyler.gymmatch.gymmatch.user.User;

@Mapper(componentModel = "spring")
public interface ChatMessageMapper {

  @Mapping(target = "created_at", source = "createdAt")
  @Mapping(target = "updated_at", source = "updatedAt")
  ChatMessageResponse toResponse(ChatMessage message);

  ChatMessageResponse.UserItem toUserItem(User user);

  ChatMessageResponse.MatchItem toMatchItem(UserMatch match);
}
