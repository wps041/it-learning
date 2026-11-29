package edu.course.itlearning.member;

import edu.course.itlearning.common.GeneratedId;
import edu.course.itlearning.member.MemberData.*;
import org.apache.ibatis.annotations.*;

@Mapper
interface MemberMapper {
    @Select("SELECT id, password_hash FROM members WHERE username = #{username}")
    Credentials credentials(String username);

    @Select("SELECT id, username, display_name, points FROM members WHERE id = #{id}")
    Member member(long id);

    @Insert("INSERT INTO members (username, display_name, password_hash) VALUES (#{username}, #{displayName}, #{hash})")
    @Options(useGeneratedKeys = true, keyProperty = "key.id", keyColumn = "id")
    void insert(@Param("key") GeneratedId key, @Param("username") String username,
                @Param("displayName") String displayName, @Param("hash") String hash);
}
