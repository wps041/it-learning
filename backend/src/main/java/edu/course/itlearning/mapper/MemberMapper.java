package edu.course.itlearning.mapper;

import edu.course.itlearning.entity.CommunityData.*;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface MemberMapper {
    @Select("SELECT id, password_hash FROM members WHERE username = #{username}")
    Credentials credentials(String username);

    @Select("SELECT id, username, display_name, points FROM members WHERE id = #{id}")
    Member member(long id);

    @Insert("INSERT INTO members (username, display_name, password_hash) VALUES (#{username}, #{displayName}, #{hash})")
    @Options(useGeneratedKeys = true, keyProperty = "key.id", keyColumn = "id")
    void insert(@Param("key") GeneratedId key, @Param("username") String username,
                @Param("displayName") String displayName, @Param("hash") String hash);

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
