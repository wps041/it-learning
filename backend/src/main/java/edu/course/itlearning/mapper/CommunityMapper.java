package edu.course.itlearning.mapper;

import edu.course.itlearning.entity.CommunityData.*;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface CommunityMapper {
    String POST_SUMMARY = """
            SELECT p.id, p.board_id, b.name AS board_name, m.display_name AS author, p.kind,
                   p.title, LEFT(p.body, 150) AS excerpt, p.created_at,
                   (SELECT COUNT(*) FROM answers a WHERE a.post_id = p.id) AS answer_count
            FROM posts p JOIN boards b ON p.board_id = b.id JOIN members m ON p.author_id = m.id
            """;

    String RESOURCE = """
            SELECT r.id, r.board_id, b.name AS board_name, r.title, r.description, r.filename, r.cost,
                   EXISTS (SELECT 1 FROM point_entries e WHERE e.member_id = #{memberId,jdbcType=BIGINT}
                     AND e.event_type = 'DOWNLOAD' AND e.ref_id = r.id) AS unlocked
            FROM resources r JOIN boards b ON r.board_id = b.id
            """;

    @Select("""
            SELECT b.id, b.name, b.code, b.description,
                   (SELECT COUNT(*) FROM posts p WHERE p.board_id = b.id) AS post_count
            FROM boards b ORDER BY b.id
            """)
    List<Board> boards();

    @Select("SELECT EXISTS (SELECT 1 FROM boards WHERE id = #{id})")
    boolean boardExists(long id);

    @Select("<script>" + POST_SUMMARY + """
            <where>
                <if test="board != null">AND p.board_id = #{board}</if>
                <if test="kind != null">AND p.kind = #{kind}</if>
                <if test="search != ''">AND (POSITION(LOWER(#{search}) IN LOWER(p.title)) > 0
                                            OR POSITION(LOWER(#{search}) IN LOWER(p.body)) > 0)</if>
            </where>
            ORDER BY p.created_at DESC, p.id DESC LIMIT 30 OFFSET #{offset}
            </script>
            """)
    List<PostSummary> posts(@Param("board") Long board, @Param("kind") Kind kind,
                            @Param("search") String search, @Param("offset") long offset);

    @Select(POST_SUMMARY + " WHERE p.id = #{id}")
    PostSummary summary(long id);

    @Select("SELECT id, board_id, author_id, kind, title, body, created_at FROM posts WHERE id = #{id}")
    Post post(long id);

    @Insert("INSERT INTO posts (board_id, author_id, kind, title, body) VALUES (#{board}, #{author}, #{kind}, #{title}, #{body})")
    @Options(useGeneratedKeys = true, keyProperty = "key.id", keyColumn = "id")
    void insertPost(@Param("key") GeneratedId key, @Param("board") long board,
                    @Param("author") long author, @Param("kind") Kind kind,
                    @Param("title") String title, @Param("body") String body);

    @Select("""
            SELECT a.id, a.author_id, m.display_name AS author, a.body, a.created_at
            FROM answers a JOIN members m ON a.author_id = m.id
            WHERE a.post_id = #{id} ORDER BY a.id
            """)
    List<Answer> answers(long id);

    @Insert("INSERT INTO answers (post_id, author_id, body) VALUES (#{post}, #{author}, #{body})")
    @Options(useGeneratedKeys = true, keyProperty = "key.id", keyColumn = "id")
    void insertAnswer(@Param("key") GeneratedId key, @Param("post") long post,
                      @Param("author") long author, @Param("body") String body);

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
