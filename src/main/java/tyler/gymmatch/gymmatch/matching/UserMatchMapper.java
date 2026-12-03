package tyler.gymmatch.gymmatch.matching;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tyler.gymmatch.gymmatch.matching.dto.UserMatchResponse;
import tyler.gymmatch.gymmatch.user.User;

@Mapper(componentModel = "spring")
public interface UserMatchMapper {

  @Mapping(target = "created_at", source = "createdAt")
  @Mapping(target = "updated_at", source = "updatedAt")
  UserMatchResponse toResponse(UserMatch match);

  UserMatchResponse.UserItem toUserItem(User user);
}
