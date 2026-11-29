package edu.course.itlearning.points;

import edu.course.itlearning.common.BusinessException;
import edu.course.itlearning.points.PointsData.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class PointsService {
    private final PointsMapper mapper;

    public PointsService(PointsMapper mapper) {
        this.mapper = mapper;
    }

    public int lockPoints(long memberId) {
        Integer points = mapper.lockPoints(memberId);
        if (points == null) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "请先登录");
        }
        return points;
    }

    public void changePoints(long memberId, int current, PointEvent event, long ref, int delta, String description) {
        int balance = current + delta;
        if (balance < 0) {
            throw new BusinessException(HttpStatus.CONFLICT, "积分不足，发布文章或参与问答可以获得积分");
        }
        mapper.setPoints(memberId, balance);
        mapper.log(memberId, event, ref, delta, balance, description);
    }

    public List<PointEntry> history(long memberId) {
        return mapper.history(memberId);
    }

    public boolean hasDownload(long memberId, long resourceId) {
        return mapper.hasDownload(memberId, resourceId);
    }
}
