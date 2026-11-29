package edu.course.itlearning.bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "course.demo.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataInitializer implements ApplicationRunner {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public DemoDataInitializer(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    @Transactional(rollbackFor = IOException.class)
    public void run(ApplicationArguments args) throws IOException {
        jdbc.execute("LOCK TABLE boards IN SHARE ROW EXCLUSIVE MODE");
        if (jdbc.queryForObject("SELECT COUNT(*) FROM boards", Integer.class) == 0) {
            seedStarterContent();
        }
        seedPracticeContent();
    }

    private void seedStarterContent() throws IOException {
        long java = board("Java 后端", "java", "Spring Boot、MyBatis 与接口设计");
        long vue = board("Web 前端", "frontend", "Vue 3、浏览器与交互设计");
        long data = board("数据库", "database", "SQL、索引与事务");
        long tools = board("开发工具", "tools", "Git、终端与开发工作流");

        long editor = author("_editor", "社区编辑部");
        long coder = author("_coder", "林间写代码");
        long student = author("_student", "周末工程师");

        post(java, coder, "ARTICLE", "从零搭建 Spring Boot 四层架构", """
                一个 Web 接口可以沿着 Controller、Service、Mapper 和 Entity 四层梳理职责。Controller 解析 HTTP 请求，Service 负责事务与业务规则，Mapper 管理 SQL，Entity 表达数据结构。

                以积分兑换为例，Controller 从会话取得会员 ID，由 Service 校验资源和余额。Service 让 Mapper 锁定余额记录，在同一个事务中完成扣分和积分流水写入。

                实现时先验证正常路径，再验证余额不足、游客访问和重复提交。将错误映射为明确的 HTTP 状态，前端就可以给出可操作的提示。
                """);
        long question = post(java, student, "QUESTION", "Spring 事务没有回滚，应该从哪里排查？", """
                我把更新积分和写入流水放到了同一个方法，加上 @Transactional 后故意抛出异常，测试发现余额没有回滚。如何定位代理调用与异常类型的问题？
                """);
        jdbc.update("INSERT INTO answers (post_id, author_id, body) VALUES (?, ?, ?)", question, editor,
                "优先确认方法由 Spring 容器管理，并且通过代理调用。检查异常是否传播到了事务拦截器。默认情况下，运行时异常会触发回滚。");
        post(vue, editor, "ARTICLE", "Vue 3 的响应式状态该怎么拆？", """
                将可编辑的源数据放进 ref，把筛选与展示所需的派生值放进 computed。接口请求适合留在事件处理器或使用 watch 跟踪明确依赖。

                对于搜索界面，使用 AbortController 取消已过时的请求。将列表、加载状态和错误提示都绑定到当前请求，避免网络慢时旧结果覆盖新结果。
                """);
        post(data, coder, "ARTICLE", "一条查询慢下来后，如何用 EXPLAIN 定位？", """
                先从真实查询和参数开始。比较不同条件下的执行计划，关注扫描方式、行数估算和排序节点。索引的列顺序应贴合过滤条件与排序需求。

                增加索引后，用同一批测试数据重跑查询。关注实际耗时和返回结果，同时评估索引对写入与存储的开销。
                """);
        post(tools, editor, "ARTICLE", "Git 分支协作中的三个日常检查", """
                提交前读一遍 git status、git diff 和 git diff --staged。第一条确定改动范围，第二条检查尚未暂存的改动，第三条核对即将提交的内容。

                把一次提交控制在一个明确的问题内。遇到合并冲突，理解两侧改动的目的，再决定怎样保留功能，处理后运行相关测试。
                """);
        post(vue, student, "QUESTION", "列表关键字搜索怎样避免旧请求覆盖新结果？", """
                用户连续输入时，第一条搜索可能比第二条慢。前端收到响应以后，应该怎样知道哪次结果值得保留？
                """);

        resource(java, "Spring Boot 接口实战清单", "从参数校验、错误响应到接口测试，逐项核对 Web API 的实现。", "spring-checklist.md", 12);
        resource(vue, "Vue 3 Composition API 学习笔记", "用响应式状态、计算属性与生命周期实现一个可搜索的列表。", "vue-notes.md", 8);
        resource(data, "SQL 查询与索引练习", "围绕帖子与回答设计查询，并用 EXPLAIN 对比索引执行计划。", "sql-worksheet.md", 25);
        resource(tools, "Git 协作工作流手册", "覆盖分支创建、提交检查和冲突处理的操作步骤与练习。", "toolkit.md", 6);
    }

    private void seedPracticeContent() throws IOException {
        Long editor = firstId("SELECT id FROM members WHERE username = ?", "_editor");
        Long student = firstId("SELECT id FROM members WHERE username = ?", "_student");
        if (editor == null || student == null) {
            return;
        }
        BoardContent[] entries;
        try (var input = new ClassPathResource("demo/practice-content.json").getInputStream()) {
            entries = json.readValue(input, BoardContent[].class);
        }
        for (BoardContent entry : entries) {
            Long board = firstId("SELECT id FROM boards WHERE code = ?", entry.board());
            if (board == null) {
                continue;
            }
            for (Article article : entry.articles()) {
                ensurePost(board, editor, "ARTICLE", article.title(), article.body());
            }
            for (Question question : entry.questions()) {
                long postId = ensurePost(board, student, "QUESTION", question.title(), question.body());
                if (question.answer() != null) {
                    jdbc.update("""
                            INSERT INTO answers (post_id, author_id, body) VALUES (?, ?, ?)
                            ON CONFLICT (post_id, author_id) DO NOTHING
                            """, postId, editor, question.answer());
                }
            }
            PracticeFile file = entry.resource();
            if (firstId("SELECT id FROM resources WHERE board_id = ? AND filename = ? LIMIT 1",
                    board, file.filename()) == null) {
                resource(board, file.title(), file.description(), file.filename(), file.cost());
            }
        }
    }

    private long ensurePost(long board, long author, String kind, String title, String body) {
        Long existing = firstId("""
                SELECT id FROM posts WHERE board_id = ? AND author_id = ? AND kind = ? AND title = ?
                ORDER BY id LIMIT 1
                """, board, author, kind, title);
        return existing != null ? existing : post(board, author, kind, title, body);
    }

    private Long firstId(String sql, Object... args) {
        return jdbc.query(sql, (ResultSetExtractor<Long>) rows -> rows.next() ? rows.getLong(1) : null, args);
    }

    private record BoardContent(String board, List<Article> articles, List<Question> questions, PracticeFile resource) {}
    private record Article(String title, String body) {}
    private record Question(String title, String body, String answer) {}
    private record PracticeFile(String title, String description, String filename, int cost) {}

    private long board(String name, String code, String description) {
        return jdbc.queryForObject("INSERT INTO boards (name, code, description) VALUES (?, ?, ?) RETURNING id",
                Long.class, name, code, description);
    }

    private long author(String username, String displayName) {
        return jdbc.queryForObject("INSERT INTO members (username, display_name) VALUES (?, ?) RETURNING id",
                Long.class, username, displayName);
    }

    private long post(long board, long author, String kind, String title, String body) {
        return jdbc.queryForObject("""
                INSERT INTO posts (board_id, author_id, kind, title, body) VALUES (?, ?, ?, ?, ?) RETURNING id
                """, Long.class, board, author, kind, title, body.strip());
    }

    private void resource(long board, String title, String description, String filename, int cost) throws IOException {
        String content = new ClassPathResource("resources/" + filename).getContentAsString(StandardCharsets.UTF_8);
        jdbc.update("INSERT INTO resources (board_id, title, description, filename, cost, content) VALUES (?, ?, ?, ?, ?, ?)",
                board, title, description, filename, cost, content);
    }
}
