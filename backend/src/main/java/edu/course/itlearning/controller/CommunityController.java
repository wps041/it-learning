package edu.course.itlearning.controller;

import edu.course.itlearning.entity.CommunityData.*;
import edu.course.itlearning.service.CommunityService;
import edu.course.itlearning.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class CommunityController {
    private static final String MEMBER_ID = "memberId";
    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;
    private final MemberService members;
    private final CommunityService community;

    public CommunityController(MemberService members, CommunityService community) {
        this.members = members;
        this.community = community;
    }

    @PostMapping(value = "/auth/register", consumes = JSON)
    @ResponseStatus(HttpStatus.CREATED)
    public Member register(@Valid @RequestBody Registration body, HttpServletRequest request) {
        return startSession(request, members.register(body.username(), body.displayName(), body.password()));
    }

    @PostMapping(value = "/auth/login", consumes = JSON)
    public Member login(@Valid @RequestBody CredentialsRequest body, HttpServletRequest request) {
        return startSession(request, members.login(body.username(), body.password()));
    }

    @PostMapping(value = "/auth/logout", consumes = JSON)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    @GetMapping("/me")
    public Member me(HttpServletRequest request) {
        return members.requireMember(viewer(request));
    }

    @GetMapping("/points")
    public List<PointEntry> points(HttpServletRequest request) {
        return members.history(me(request).id());
    }

    @GetMapping("/boards")
    public List<Board> boards() {
        return community.boards();
    }

    @GetMapping("/posts")
    public List<PostSummary> posts(@RequestParam(required = false) Long board,
                                   @RequestParam(required = false) Kind kind,
                                   @RequestParam(defaultValue = "") @Size(max = 100) String q,
                                   @RequestParam(defaultValue = "1") @Min(1) int page) {
        return community.posts(board, kind, q, page);
    }

    @GetMapping("/posts/{id}")
    public PostDetails post(@PathVariable long id, HttpServletRequest request) {
        return community.detail(id, viewer(request));
    }

    @PostMapping(value = "/posts", consumes = JSON)
    @ResponseStatus(HttpStatus.CREATED)
    public Created publish(@Valid @RequestBody PostRequest body, HttpServletRequest request) {
        return new Created(community.publish(me(request).id(), body.boardId(), body.kind(), body.title(), body.body()));
    }

    @PostMapping(value = "/posts/{id}/answers", consumes = JSON)
    @ResponseStatus(HttpStatus.CREATED)
    public Created answer(@PathVariable long id, @Valid @RequestBody AnswerRequest body, HttpServletRequest request) {
        return new Created(community.answer(me(request).id(), id, body.body()));
    }

    @GetMapping("/resources")
    public List<Resource> resources(@RequestParam(required = false) Long board, HttpServletRequest request) {
        return community.resources(viewer(request), board);
    }

    @PostMapping(value = "/resources/{id}/unlock", consumes = JSON)
    public UnlockResult unlock(@PathVariable long id, HttpServletRequest request) {
        return community.unlock(me(request).id(), id);
    }

    @GetMapping(value = "/resources/{id}/file", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> download(@PathVariable long id, HttpServletRequest request) {
        Download file = community.download(me(request).id(), id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.filename(), StandardCharsets.UTF_8).build().toString())
                .body(file.content().getBytes(StandardCharsets.UTF_8));
    }

    private Member startSession(HttpServletRequest request, Member member) {
        logout(request);
        request.getSession(true).setAttribute(MEMBER_ID, member.id());
        return member;
    }

    private Long viewer(HttpServletRequest request) {
        var session = request.getSession(false);
        return session == null ? null : (Long) session.getAttribute(MEMBER_ID);
    }

    public record Registration(
            @NotBlank @Pattern(regexp = "[A-Za-z0-9_]{3,24}", message = "用户名仅允许 3–24 位字母、数字或下划线") String username,
            @NotBlank(message = "请输入昵称") @Size(max = 24) String displayName,
            @NotBlank @Size(min = 8, max = 72, message = "密码长度为 8–72 个字符") String password) {}
    public record CredentialsRequest(@NotBlank @Size(max = 24) String username,
                                     @NotBlank @Size(max = 72) String password) {}
    public record PostRequest(@NotNull(message = "请选择版块") Long boardId,
                              @NotNull(message = "请选择帖子类型") Kind kind,
                              @NotBlank(message = "请输入标题") @Size(min = 2, max = 100) String title,
                              @NotBlank(message = "请输入正文") @Size(max = 8000) String body) {}
    public record AnswerRequest(@NotBlank(message = "请输入解答") @Size(min = 2, max = 3000) String body) {}
}
