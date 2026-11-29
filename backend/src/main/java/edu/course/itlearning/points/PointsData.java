package edu.course.itlearning.points;

import java.time.LocalDateTime;

public final class PointsData {
    private PointsData() {}

    public enum PointEvent { REGISTER, ARTICLE, ANSWER, DOWNLOAD }

    public record PointEntry(long id, PointEvent eventType, int delta, int balance, String description,
                             LocalDateTime createdAt) {}
}
