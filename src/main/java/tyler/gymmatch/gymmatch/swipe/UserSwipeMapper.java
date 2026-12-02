package tyler.gymmatch.gymmatch.swipe;

import org.mapstruct.*;
import tyler.gymmatch.gymmatch.swipe.dto.UserSwipeRequest;
import tyler.gymmatch.gymmatch.swipe.dto.UserSwipeResponse;
import tyler.gymmatch.gymmatch.user.User;

@Mapper(componentModel = "spring")
public interface UserSwipeMapper {

  @Mapping(target = "created_at", source = "createdAt")
  @Mapping(target = "updated_at", source = "updatedAt")
  UserSwipeResponse toResponse(UserSwipe swipe);

  UserSwipeResponse.UserItem toUserItem(User user);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "swiper", ignore = true)
  @Mapping(target = "targetUser", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  void update(UserSwipeRequest.PUT data, @MappingTarget UserSwipe swipe);
}
