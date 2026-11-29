package edu.course.itlearning.entity;

import java.time.LocalDateTime;
import java.util.List;

public final class CommunityData {
    private CommunityData() {}

    public enum Kind { ARTICLE, QUESTION }
    public enum PointEvent { REGISTER, ARTICLE, ANSWER, DOWNLOAD }

    public record Member(long id, String username, String displayName, int points) {}
    public record Credentials(long id, String passwordHash) {}
    public record Board(long id, String name, String code, String description, long postCount) {}
    public record Post(long id, long boardId, long authorId, Kind kind, String title, String body,
                       LocalDateTime createdAt) {}
    public record PostSummary(long id, long boardId, String boardName, String author, Kind kind,
                              String title, String excerpt, LocalDateTime createdAt, long answerCount) {}
    public record PostDetails(PostSummary post, String body, List<Answer> answers, boolean canAnswer) {}
    public record Answer(long id, long authorId, String author, String body, LocalDateTime createdAt) {}
    public record Resource(long id, long boardId, String boardName, String title, String description,
                           String filename, int cost, boolean unlocked) {}
    public record Download(String filename, String content) {}
    public record PointEntry(long id, PointEvent eventType, int delta, int balance, String description,
                             LocalDateTime createdAt) {}
    public record UnlockResult(int points, boolean alreadyUnlocked) {}
    public record Created(long id) {}

    public static final class GeneratedId {
        private long id;
        public long getId() { return id; }
        public void setId(long id) { this.id = id; }
    }
}
