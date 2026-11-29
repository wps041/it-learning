package edu.course.itlearning.resource;

import edu.course.itlearning.resource.ResourceData.*;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface ResourceMapper {
    String RESOURCE = """
            SELECT r.id, r.board_id, b.name AS board_name, r.title, r.description, r.filename, r.cost,
                   EXISTS (SELECT 1 FROM point_entries e WHERE e.member_id = #{memberId,jdbcType=BIGINT}
                     AND e.event_type = 'DOWNLOAD' AND e.ref_id = r.id) AS unlocked
            FROM resources r JOIN boards b ON r.board_id = b.id
            """;

    @Select("<script>" + RESOURCE + """
            <if test="board != null">WHERE r.board_id = #{board}</if>
            ORDER BY r.id
            </script>
            """)
    List<Resource> resources(@Param("memberId") Long memberId, @Param("board") Long board);

    @Select(RESOURCE + " WHERE r.id = #{id}")
    Resource resource(@Param("id") long id, @Param("memberId") long memberId);

    @Select("SELECT filename, content FROM resources WHERE id = #{id}")
    Download download(long id);
}
