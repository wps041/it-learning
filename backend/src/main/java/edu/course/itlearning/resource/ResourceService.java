package edu.course.itlearning.resource;

import edu.course.itlearning.common.BusinessException;
import edu.course.itlearning.points.PointsData.PointEvent;
import edu.course.itlearning.points.PointsService;
import edu.course.itlearning.resource.ResourceData.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResourceService {
    private final ResourceMapper mapper;
    private final PointsService points;

    public ResourceService(ResourceMapper mapper, PointsService points) {
        this.mapper = mapper;
        this.points = points;
    }

    public List<Resource> resources(Long memberId, Long board) {
        return mapper.resources(memberId, board);
    }

    @Transactional
    public UnlockResult unlock(long memberId, long resourceId) {
        int current = points.lockPoints(memberId);
        Resource resource = mapper.resource(resourceId, memberId);
        if (resource == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "资源不存在");
        }
        if (resource.unlocked()) {
            return new UnlockResult(current, true);
        }
        points.changePoints(memberId, current, PointEvent.DOWNLOAD, resourceId, -resource.cost(),
                "兑换 · " + resource.title());
        return new UnlockResult(current - resource.cost(), false);
    }

    public Download download(long memberId, long resourceId) {
        if (!points.hasDownload(memberId, resourceId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "请先使用积分兑换此资源");
        }
        Download download = mapper.download(resourceId);
        if (download == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "资源不存在");
        }
        return download;
    }
}
