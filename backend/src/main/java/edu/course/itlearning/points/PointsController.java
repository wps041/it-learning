package edu.course.itlearning.points;

import edu.course.itlearning.common.MemberSession;
import edu.course.itlearning.member.MemberService;
import edu.course.itlearning.points.PointsData.PointEntry;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class PointsController {
    private final MemberService members;
    private final PointsService ledger;

    public PointsController(MemberService members, PointsService ledger) {
        this.members = members;
        this.ledger = ledger;
    }

    @GetMapping("/points")
    public List<PointEntry> points(HttpServletRequest request) {
        return ledger.history(members.requireMember(MemberSession.viewer(request)).id());
    }
}
