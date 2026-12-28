package md.make.dto;

import java.util.List;

public record KiroSpecRequestDto(
    String featureSlug,
    String title,
    String description,
    List<String> acceptanceCriteria
) {
}