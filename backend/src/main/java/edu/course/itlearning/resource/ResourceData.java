package edu.course.itlearning.resource;



public final class ResourceData {
    private ResourceData() {}

    public record Resource(long id, long boardId, String boardName, String title, String description,
                           String filename, int cost, boolean unlocked) {}
    public record Download(String filename, String content) {}
    public record UnlockResult(int points, boolean alreadyUnlocked) {}
}
