package uman.tunginside;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uman.tunginside.domain.category.CategoryRegisterForm;
import uman.tunginside.domain.comment.CommentWriteForm;
import uman.tunginside.domain.member.Member;
import uman.tunginside.domain.member.MemberSignupForm;
import uman.tunginside.domain.post.PostWriteForm;
import uman.tunginside.repository.CategoryRepository;
import uman.tunginside.repository.MemberRepository;
import uman.tunginside.repository.PostRepository;
import uman.tunginside.service.CategoryService;
import uman.tunginside.service.CommentService;
import uman.tunginside.service.MemberService;
import uman.tunginside.service.PostService;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Profile("seed & !test")
@RequiredArgsConstructor
@Slf4j
public class InitData implements ApplicationRunner {

    private final MemberRepository memberRepository;
    private final CategoryRepository categoryRepository;
    private final PostRepository postRepository;
    private final MemberService memberService;
    private final CategoryService categoryService;
    private final PostService postService;
    private final CommentService commentService;
    private final ObjectMapper objectMapper;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(rollbackFor = IOException.class)
    public void run(ApplicationArguments args) throws IOException {
        List<SeedBoard> boards;
        try (var input = new ClassPathResource("seed/fmkorea-boards.json").getInputStream()) {
            boards = objectMapper.readValue(input, new TypeReference<>() {});
        }
        if (boards.isEmpty() || boards.stream().anyMatch(board -> board.posts().isEmpty())) {
            throw new IllegalStateException("게시판 시드 데이터가 비어 있습니다.");
        }

        if (List.of("true").equals(args.getOptionValues("seed.reset-content"))) {
            resetLocalContent();
        }

        Long author = findOrCreateMember("demo_posts", "예시 게시글");
        Long commenter = findOrCreateMember("demo_comments", "예시 댓글");
        int postsAdded = 0;
        int commentsAdded = 0;
        for (SeedBoard board : boards) {
            if (!categoryRepository.existsByAbbr(board.abbr())) {
                categoryService.registerCategory(new CategoryRegisterForm(board.name(), board.abbr()), author);
            }
            for (SeedPost post : board.posts()) {
                if (postRepository.existsByCategory_AbbrAndMember_IdAndTitle(board.abbr(), author, post.title())) {
                    continue;
                }
                Long postId = writePost(board.abbr(), post, author);
                postsAdded++;
                for (String comment : post.comments()) {
                    commentService.writeComment(postId, new CommentWriteForm(null, comment, null), commenter, null);
                    commentsAdded++;
                }
            }
        }
        log.info("FMKorea seed inserted {} posts and {} comments across {} boards",
                postsAdded, commentsAdded, boards.size());
    }

    private void resetLocalContent() {
        Boolean isLocal = jdbcTemplate.queryForObject("""
                SELECT inet_server_addr() IN ('127.0.0.1'::inet, '::1'::inet)
                """, Boolean.class);
        if (!Boolean.TRUE.equals(isLocal)) {
            throw new IllegalStateException("게시판 초기화는 로컬 PostgreSQL에서만 실행할 수 있습니다.");
        }
        jdbcTemplate.execute("SET LOCAL lock_timeout = '5s'");
        jdbcTemplate.execute("TRUNCATE public.post_dislike, public.post_like, public.comments, public.posts, public.category");
    }

    private Long findOrCreateMember(String userid, String nickname) {
        return memberRepository.findByUserid(userid).map(Member::getId)
                .orElseGet(() -> memberService.signup(new MemberSignupForm(userid, UUID.randomUUID().toString(), nickname)));
    }

    private Long writePost(String abbr, SeedPost post, Long author) throws IOException {
        String source = "원문 및 댓글 출처: " + post.source();
        String content = post.summary() + "\n" + source;
        var paragraphs = List.of(paragraph(post.summary()), paragraph(source));
        String richContent = objectMapper.writeValueAsString(Map.of("type", "doc", "content", paragraphs));
        return postService.writePost(new PostWriteForm(abbr, post.title(), content, null, richContent), author, null);
    }

    private static Map<String, Object> paragraph(String text) {
        return Map.of("type", "paragraph", "content", List.of(Map.of("type", "text", "text", text)));
    }

    private record SeedBoard(String abbr, String name, List<SeedPost> posts) {}

    private record SeedPost(String title, String source, String summary, List<String> comments) {}
}
