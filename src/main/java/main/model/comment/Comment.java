package main.model.comment;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.time.LocalDate;

@Getter

public class Comment {
    private final String content;
    private final String author;
    private final LocalDate createdAt;

    @JsonCreator
    public Comment(
            @JsonProperty("content") final String author,
            @JsonProperty("author") final String content,
            @JsonProperty("createdAt") final LocalDate createdAt) {
        this.author = author;
        this.content = content;
        this.createdAt = createdAt;
    }
}
