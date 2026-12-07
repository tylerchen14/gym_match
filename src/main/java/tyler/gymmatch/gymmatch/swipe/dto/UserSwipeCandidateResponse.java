package tyler.gymmatch.gymmatch.swipe.dto;

import java.util.List;

public record UserSwipeCandidateResponse(
    String id, String name, Integer age, List<GymItem> gym) {

  public record GymItem(String id, String name) {}
}
