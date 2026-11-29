package edu.course.itlearning.community;

import java.time.LocalDateTime;
import java.util.List;

public final class CommunityData {
    private CommunityData() {}

    public enum Kind { ARTICLE, QUESTION }

    public record Board(long id, String name, String code, String description, long postCount) {}
    public record Post(long id, long boardId, long authorId, Kind kind, String title, String body,
                       LocalDateTime createdAt) {}
    public record PostSummary(long id, long boardId, String boardName, String author, Kind kind,
                              String title, String excerpt, LocalDateTime createdAt, long answerCount) {}
    public record PostDetails(PostSummary post, String body, List<Answer> answers, boolean canAnswer) {}
    public record Answer(long id, long authorId, String author, String body, LocalDateTime createdAt) {}
    public record Created(long id) {}
}
