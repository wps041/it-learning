package edu.course.itlearning.member;



public final class MemberData {
    private MemberData() {}

    public record Member(long id, String username, String displayName, int points) {}
    public record Credentials(long id, String passwordHash) {}
}
