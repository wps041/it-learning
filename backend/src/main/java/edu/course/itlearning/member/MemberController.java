package edu.course.itlearning.member;

import edu.course.itlearning.common.MemberSession;
import edu.course.itlearning.member.MemberData.Member;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class MemberController {
    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;
    private final MemberService members;

    public MemberController(MemberService members) {
        this.members = members;
    }

    @PostMapping(value = "/auth/register", consumes = JSON)
    @ResponseStatus(HttpStatus.CREATED)
    public Member register(@Valid @RequestBody Registration body, HttpServletRequest request) {
        Member member = members.register(body.username(), body.displayName(), body.password());
        MemberSession.start(request, member.id());
        return member;
    }

    @PostMapping(value = "/auth/login", consumes = JSON)
    public Member login(@Valid @RequestBody CredentialsRequest body, HttpServletRequest request) {
        Member member = members.login(body.username(), body.password());
        MemberSession.start(request, member.id());
        return member;
    }

    @PostMapping(value = "/auth/logout", consumes = JSON)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        MemberSession.clear(request);
    }

    @GetMapping("/me")
    public Member me(HttpServletRequest request) {
        return members.requireMember(MemberSession.viewer(request));
    }

    public record Registration(
            @NotBlank @Pattern(regexp = "[A-Za-z0-9_]{3,24}", message = "用户名仅允许 3–24 位字母、数字或下划线") String username,
            @NotBlank(message = "请输入昵称") @Size(max = 24) String displayName,
            @NotBlank @Size(min = 8, max = 72, message = "密码长度为 8–72 个字符") String password) {}
    public record CredentialsRequest(@NotBlank @Size(max = 24) String username,
                                     @NotBlank @Size(max = 72) String password) {}
}
