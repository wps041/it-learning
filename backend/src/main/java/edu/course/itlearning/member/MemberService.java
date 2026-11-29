package edu.course.itlearning.member;

import edu.course.itlearning.common.BusinessException;
import edu.course.itlearning.common.GeneratedId;
import edu.course.itlearning.member.MemberData.*;
import edu.course.itlearning.points.PointsData.PointEvent;
import edu.course.itlearning.points.PointsService;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {
    private final MemberMapper mapper;
    private final PointsService points;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public MemberService(MemberMapper mapper, PointsService points) {
        this.mapper = mapper;
        this.points = points;
    }

    @Transactional
    public Member register(String username, String displayName, String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "密码不能超过 72 个 UTF-8 字节");
        }
        var key = new GeneratedId();
        try {
            mapper.insert(key, username.toLowerCase(Locale.ROOT), displayName.strip(), encoder.encode(password));
        } catch (DuplicateKeyException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "用户名已注册");
        }
        points.changePoints(key.getId(), 0, PointEvent.REGISTER, key.getId(), 20, "注册欢迎积分");
        return mapper.member(key.getId());
    }

    public Member login(String username, String password) {
        Credentials credentials = mapper.credentials(username.toLowerCase(Locale.ROOT));
        if (credentials == null || credentials.passwordHash() == null
                || password.getBytes(StandardCharsets.UTF_8).length > 72
                || !encoder.matches(password, credentials.passwordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        return requireMember(credentials.id());
    }

    public Member requireMember(Long id) {
        Member member = id == null ? null : mapper.member(id);
        if (member == null) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "请先登录");
        }
        return member;
    }
}
