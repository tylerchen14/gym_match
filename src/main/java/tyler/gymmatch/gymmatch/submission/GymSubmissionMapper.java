package tyler.gymmatch.gymmatch.submission;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tyler.gymmatch.gymmatch.submission.dto.GymSubmissionResponse;

@Mapper(componentModel = "spring")
public interface GymSubmissionMapper {

  @Mapping(source = "createdAt", target = "created_at")
  @Mapping(source = "updatedAt", target = "updated_at")
  GymSubmissionResponse toResponse(GymSubmission submission);
}
