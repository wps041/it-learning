package edu.course.itlearning.points;

import edu.course.itlearning.points.PointsData.*;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
interface PointsMapper {
    @Select("SELECT points FROM members WHERE id = #{id} FOR NO KEY UPDATE")
    Integer lockPoints(long id);

    @Update("UPDATE members SET points = #{points} WHERE id = #{id}")
    void setPoints(@Param("id") long id, @Param("points") int points);

    @Insert("""
            INSERT INTO point_entries (member_id, event_type, ref_id, delta, balance, description)
            VALUES (#{memberId}, #{event}, #{ref}, #{delta}, #{balance}, #{description})
            """)
    void log(@Param("memberId") long memberId, @Param("event") PointEvent event,
             @Param("ref") long ref, @Param("delta") int delta, @Param("balance") int balance,
             @Param("description") String description);

    @Select("""
            SELECT EXISTS (SELECT 1 FROM point_entries WHERE member_id = #{memberId}
                     AND event_type = 'DOWNLOAD' AND ref_id = #{resourceId})
            """)
    boolean hasDownload(@Param("memberId") long memberId, @Param("resourceId") long resourceId);

    @Select("""
            SELECT id, event_type, delta, balance, description, created_at
            FROM point_entries WHERE member_id = #{memberId} ORDER BY id DESC LIMIT 100
            """)
    List<PointEntry> history(long memberId);
}
