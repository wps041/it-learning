package edu.course.itlearning.common;

import jakarta.servlet.http.HttpServletRequest;

public final class MemberSession {
    private static final String MEMBER_ID = "memberId";

    private MemberSession() {}

    public static void start(HttpServletRequest request, long memberId) {
        clear(request);
        request.getSession(true).setAttribute(MEMBER_ID, memberId);
    }

    public static void clear(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public static Long viewer(HttpServletRequest request) {
        var session = request.getSession(false);
        return session == null ? null : (Long) session.getAttribute(MEMBER_ID);
    }
}
