package main.fileio.input;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class FiltersInput {
    private String searchType;
    private String expertiseArea;
    private String seniority;
    private Double performanceScoreAbove;
    private Double performanceScoreBelow;
    private String type;
    private String createdAt;
    private String businessPriority;
    private String createdAfter;
    private String createdBefore;
    private List<String> keywords;
    private Boolean availableForAssignment;
}
