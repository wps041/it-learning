package edu.course.itlearning.community;

import edu.course.itlearning.common.MemberSession;
import edu.course.itlearning.community.CommunityData.*;
import edu.course.itlearning.member.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class CommunityController {
    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;
    private final MemberService members;
    private final CommunityService community;

    public CommunityController(MemberService members, CommunityService community) {
        this.members = members;
        this.community = community;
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
        return community.detail(id, MemberSession.viewer(request));
    }

    @PostMapping(value = "/posts", consumes = JSON)
    @ResponseStatus(HttpStatus.CREATED)
    public Created publish(@Valid @RequestBody PostRequest body, HttpServletRequest request) {
        return new Created(community.publish(members.requireMember(MemberSession.viewer(request)).id(), body.boardId(), body.kind(), body.title(), body.body()));
    }

    @PostMapping(value = "/posts/{id}/answers", consumes = JSON)
    @ResponseStatus(HttpStatus.CREATED)
    public Created answer(@PathVariable long id, @Valid @RequestBody AnswerRequest body, HttpServletRequest request) {
        return new Created(community.answer(members.requireMember(MemberSession.viewer(request)).id(), id, body.body()));
    }

    public record PostRequest(@NotNull(message = "请选择版块") Long boardId,
                              @NotNull(message = "请选择帖子类型") Kind kind,
                              @NotBlank(message = "请输入标题") @Size(min = 2, max = 100) String title,
                              @NotBlank(message = "请输入正文") @Size(max = 8000) String body) {}
    public record AnswerRequest(@NotBlank(message = "请输入解答") @Size(min = 2, max = 3000) String body) {}
}
