package edu.course.itlearning.resource;

import edu.course.itlearning.common.MemberSession;
import edu.course.itlearning.member.MemberService;
import edu.course.itlearning.resource.ResourceData.*;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class ResourceController {
    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;
    private final MemberService members;
    private final ResourceService catalog;

    public ResourceController(MemberService members, ResourceService catalog) {
        this.members = members;
        this.catalog = catalog;
    }

    @GetMapping("/resources")
    public List<Resource> resources(@RequestParam(required = false) Long board, HttpServletRequest request) {
        return catalog.resources(MemberSession.viewer(request), board);
    }

    @PostMapping(value = "/resources/{id}/unlock", consumes = JSON)
    public UnlockResult unlock(@PathVariable long id, HttpServletRequest request) {
        return catalog.unlock(members.requireMember(MemberSession.viewer(request)).id(), id);
    }

    @GetMapping(value = "/resources/{id}/file", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> download(@PathVariable long id, HttpServletRequest request) {
        Download file = catalog.download(members.requireMember(MemberSession.viewer(request)).id(), id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.filename(), StandardCharsets.UTF_8).build().toString())
                .body(file.content().getBytes(StandardCharsets.UTF_8));
    }
}
