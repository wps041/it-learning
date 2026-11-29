package edu.course.itlearning.community;

import edu.course.itlearning.common.BusinessException;
import edu.course.itlearning.common.GeneratedId;
import edu.course.itlearning.community.CommunityData.*;
import edu.course.itlearning.points.PointsData.PointEvent;
import edu.course.itlearning.points.PointsService;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommunityService {
    private final CommunityMapper mapper;
    private final PointsService points;

    public CommunityService(CommunityMapper mapper, PointsService points) {
        this.mapper = mapper;
        this.points = points;
    }

    public List<Board> boards() {
        return mapper.boards();
    }

    public List<PostSummary> posts(Long board, Kind kind, String query, int page) {
        return mapper.posts(board, kind, query.strip(), (Math.max(1, page) - 1L) * 30L);
    }

    public PostDetails detail(long id, Long viewer) {
        Post post = requirePost(id);
        List<Answer> answers = mapper.answers(id);
        boolean canAnswer = viewer != null && post.kind() == Kind.QUESTION && viewer != post.authorId()
                && answers.stream().noneMatch(answer -> answer.authorId() == viewer);
        return new PostDetails(mapper.summary(id), post.body(), answers, canAnswer);
    }

    @Transactional
    public long publish(long memberId, long board, Kind kind, String title, String body) {
        if (!mapper.boardExists(board)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "请选择有效版块");
        }
        var key = new GeneratedId();
        mapper.insertPost(key, board, memberId, kind, title.strip(), body.strip());
        if (kind == Kind.ARTICLE) {
            int current = points.lockPoints(memberId);
            points.changePoints(memberId, current, PointEvent.ARTICLE, key.getId(), 10, "发表文章");
        }
        return key.getId();
    }

    @Transactional
    public long answer(long memberId, long postId, String body) {
        Post post = requirePost(postId);
        if (post.kind() != Kind.QUESTION || post.authorId() == memberId) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "仅可回答其他会员的问题");
        }
        var key = new GeneratedId();
        try {
            mapper.insertAnswer(key, postId, memberId, body.strip());
        } catch (DuplicateKeyException e) {
            throw new BusinessException(HttpStatus.CONFLICT, "你已回答过这个问题");
        }
        int current = points.lockPoints(memberId);
        points.changePoints(memberId, current, PointEvent.ANSWER, key.getId(), 5, "解答问题");
        return key.getId();
    }

    private Post requirePost(long id) {
        Post post = mapper.post(id);
        if (post == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "帖子不存在");
        }
        return post;
    }
}
