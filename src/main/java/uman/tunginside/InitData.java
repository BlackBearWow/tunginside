package uman.tunginside;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Profile("seed & !test")
@RequiredArgsConstructor
@Slf4j
public class InitData implements ApplicationRunner {

    // 에펨코리아 게시판별 인기 주제와 글 유형을 참고해 작성한 예시입니다.
    private static final List<SeedBoard> BOARDS = List.of(
            new SeedBoard("lol", "리그오브레전드",
                    new SeedPost("LCK 밴픽 다시 볼 때 보는 세 가지", "첫 용보다 바텀 웨이브부터 보니까 흐름이 보이더라.",
                            "1페이즈에 바텀 조합을 먼저 공개한 쪽이 어디인지 본다.",
                            "정글 첫 귀환과 서폿의 강가 진입 시간을 비교한다.",
                            "오브젝트를 내줬다면 반대편에서 포탑 골드를 챙겼는지도 확인한다."),
                    new SeedPost("코어키퍼 합방은 보스 잡기 직전이 제일 웃김", "공략대로 배치 다 해놨는데 마지막에 길을 반대로 팠음.",
                            "한 명은 음식 만들고 두 명은 장비 챙기는데, 정작 입구를 판 사람이 제일 늦게 도착함.",
                            "다음 합방은 보스 공략보다 지도 읽는 연습부터 하는 게 빠를 듯."),
                    "라이브에선 놓쳤는데 바텀 귀환 기준으로 돌려보니까 이해됨."),
            new SeedBoard("mp", "메이플스토리",
                    new SeedPost("썬데이 메이플 앞두고 강화 순서 적어둠", "이번엔 목표를 한 부위로만 잡았습니다.",
                            "교체할 장비랑 주문서 수량부터 확인한다.",
                            "강화에 쓸 메소 상한을 정해두고 장비값은 따로 남긴다.",
                            "목표 별에 도착하면 남은 부위는 다음 이벤트로 넘긴다."),
                    new SeedPost("챌섭 일주일 차, 사냥보다 주간 보스가 재밌네", "어제 처음으로 연습 모드 안 켜고 들어갔음.",
                            "평딜 욕심 버리고 패턴 끝날 때만 때리니까 같은 장비인데도 훨씬 안정적이더라.",
                            "다음 주 목표는 상위 보스 도전보다 이번 주 기록을 한 번 더 내는 거."),
                    "저도 할인 보고 부위 늘렸다가 메소 다 써서 이번엔 하나만 보려고요."),
            new SeedBoard("df", "던전앤파이터",
                    new SeedPost("던파 복귀했을 때 인벤 먼저 정리하는 순서", "장비를 업글하기 전에 지금 맞춰진 세트부터 확인.",
                            "창고 장비를 꺼내서 세트 점수와 주력 캐릭터 명성을 확인한다.",
                            "이벤트 장비는 이번 주에 실제로 돌릴 캐릭터에 몰아준다.",
                            "상점 재화를 쓰기 전에 다음 단계에서 교체할 장비인지 본다."),
                    new SeedPost("복귀 직업 고민하다 수련의 방만 한 시간 했음", "검신이 편할 줄 알았는데 여넨 손에 더 맞네.",
                            "딜표 비교할 때는 별 차이 없어도 이동하고 스킬 잇는 느낌이 꽤 다르더라.",
                            "이번에는 추천표보다 자주 접속해도 손 안 피곤한 캐릭으로 가려고."),
                    "이벤트 교환권부터 쓰려다 멈췄는데 세트 점수 보는 게 먼저였네요."),
            new SeedBoard("sc", "스타크래프트",
                    new SeedPost("ASL 경기 리플레이 볼 때 체크할 장면", "교전 결과를 알고 봐도 정찰 시점은 매번 새롭다.",
                            "첫 정찰이 상대 입구에서 무엇을 확인했는지 본다.",
                            "멀티나 테크를 올리기 전에 확보한 시야를 체크한다.",
                            "교전 뒤 일꾼 생산이 재개되는 시점까지 재생한다."),
                    new SeedPost("저그전 뮤탈 막고도 테란이 가난했던 이유", "리플 다시 보니까 터렛 수보다 일꾼 이동 시간이 컸음.",
                            "뮤탈이 화면에 들어올 때마다 본진 일꾼 전부를 빼는 습관이 있더라.",
                            "다음 판엔 맞는 쪽만 빼고 나머지는 채취 계속해볼 예정."),
                    "정찰 한 번 놓친 뒤에 빌드가 갈리는 게 리플에서 딱 보이더라."),
            new SeedBoard("soop", "숲(soop)",
                    new SeedPost("숲 합방 다시보기 찾을 때 정리하는 법", "풀영상에서 재밌었던 구간을 나중에 찾기 어려워서 메모함.",
                            "참가자와 팀 편성 먼저 적기.",
                            "룰 설명 끝난 시점과 첫 판 시작 구간 표시하기.",
                            "마지막 판은 결과가 드러나지 않게 타임스탬프만 적기."),
                    new SeedPost("숲에서 보던 게임 말고 다른 방송도 틀어봤는데", "메인 경기 끝나고 소규모 협동겜 방송으로 넘어가니 분위기가 다르더라.",
                            "대회 중계는 채팅 반응이 한꺼번에 올라오는 맛이 있고, 협동겜은 플레이어끼리 작전 짜는 소리가 잘 들렸음.",
                            "둘 다 챙기려니 요즘 다시보기 목록만 늘어나는 중."),
                    "팀 편성 구간 따로 적어두는 거 좋다. 합방 중간부터 들어오면 제일 헷갈림."),
            new SeedBoard("chzzk", "치지직",
                    new SeedPost("치지직 합방 클립, 상황 설명 붙여서 올리면 좋은 점", "15초짜리만 보면 왜 터졌는지 모를 때가 많더라.",
                            "직전 라운드에서 무슨 역할이었는지 한 줄만 덧붙인다.",
                            "클립 시작은 놀라는 순간보다 한 박자 앞을 잡는다.",
                            "플레이 결과를 제목에 넣는 건 마지막 라운드만 피한다."),
                    new SeedPost("데바데 합방은 마지막 탈출구에서 꼭 사고가 남", "한 명만 나가면 되는 줄 알다가 다 같이 돌아감.",
                            "보이스에선 구하러 온다고 했는데 둘 다 반대편 출구로 간 게 웃음 포인트였음.",
                            "하이라이트 보고 왔다가 풀영상까지 다시 돌려봤다."),
                    "앞 상황 한 줄 있었으면 채팅 반응 보고 왜 웃는지 바로 알았을 듯."),
            new SeedBoard("movietv", "영화/TV",
                    new SeedPost("스포 없이 영화 후기 쓸 때 자주 쓰는 기준", "줄거리 설명 안 해도 어떤 영화인지 전달할 수 있더라.",
                            "초반 리듬과 사운드가 어떤지 먼저 적는다.",
                            "좋았던 연기를 설명할 때 장면의 결과는 숨긴다.",
                            "극장에서 볼지 집에서 볼지 취향 기준으로 추천한다."),
                    new SeedPost("영화 보고 한줄평부터 찾아보는 버릇 생김", "같은 장면 보고 완전히 반대 평가한 사람들 글이 제일 재밌다.",
                            "나는 후반에 속도가 느려지는 게 좋았는데 친구는 딱 그 지점에서 아쉽다고 하더라.",
                            "이번엔 평점보다 각자 어디서 집중이 풀렸는지 물어보려고."),
                    "배우 이름하고 톤만 말해줘도 볼지 말지 고르기는 충분하더라."),
            new SeedBoard("mgame", "모바일게임",
                    new SeedPost("픽업 전에 천장 계산 다시 해봤음", "캐릭터 명함을 우선하고 무기 배너는 따로 계산.",
                            "지금 가진 재화에서 교환권까지 합쳐 실제 뽑기 수를 적는다.",
                            "이월되는 스택과 확정 상태는 배너 종류별로 확인한다.",
                            "다음 픽업에도 쓸 재화를 남길지 뽑기 전에 정한다."),
                    new SeedPost("명조 처음 켰는데 탐험만 하다 메인퀘 놓침", "자꾸 화면 구석에 상자가 보여서 한 발자국씩 새는 중.",
                            "튜토리얼에서 배운 이동기로 올라갈 수 있는 데가 생각보다 많더라.",
                            "오늘은 스토리 밀고, 보이는 상자는 지도에만 찍어둘 생각임. 아마도."),
                    "캐릭터랑 무기 보유권종이 달라서 따로 적는 게 제일 편했어요."),
            new SeedBoard("lostark", "로스트아크",
                    new SeedPost("로아 복귀 첫 주 레이드 정리 순서", "숙제 다 빼려다가 정작 새 레이드 연습할 시간이 없었음.",
                            "본캐에서 해보고 싶은 레이드 한 곳을 먼저 정한다.",
                            "기믹은 싱글이나 트라이에서 익힌 다음 파티를 구한다.",
                            "부캐는 시간이 남으면 돌리고 나머지는 다음 주로 넘긴다."),
                    new SeedPost("모코코 트라이 갔는데 브리핑 덕분에 살았다", "두 번째 기믹에서 내 자리가 어딘지 자꾸 잊어버렸음.",
                            "파티장이 시작 전에 순서랑 이동 방향을 짧게 맞춰줘서 다음 판부터는 손이 덜 꼬이더라.",
                            "클리어 못 해도 다음 판에 내가 뭘 고칠지 아는 게 훨씬 좋았음."),
                    "복귀 첫 주엔 배럭까지 안 돌려도 된다는 말이 제일 도움 됐습니다.")
    );

    private final MemberRepository memberRepository;
    private final CategoryRepository categoryRepository;
    private final PostRepository postRepository;
    private final MemberService memberService;
    private final CategoryService categoryService;
    private final PostService postService;
    private final CommentService commentService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = JsonProcessingException.class)
    public void run(ApplicationArguments args) throws JsonProcessingException {
        Long author = findOrCreateMember("demo_posts", "예시 게시글");
        Long commenter = findOrCreateMember("demo_comments", "예시 댓글");
        int postsAdded = 0;
        for (SeedBoard board : BOARDS) {
            if (!categoryRepository.existsByAbbr(board.abbr())) {
                categoryService.registerCategory(new CategoryRegisterForm(board.name(), board.abbr()), author);
            }
            if (!postRepository.existsByCategory_AbbrAndMember_IdAndTitle(board.abbr(), author, board.guide().title())) {
                Long postId = writePost(board.abbr(), board.guide(), author, true);
                commentService.writeComment(postId, new CommentWriteForm(null, board.comment(), null), commenter, null);
                postsAdded++;
            }
            if (!postRepository.existsByCategory_AbbrAndMember_IdAndTitle(board.abbr(), author, board.discussion().title())) {
                writePost(board.abbr(), board.discussion(), author, false);
                postsAdded++;
            }
        }
        log.info("Demo posts inserted: {} across {} boards", postsAdded, BOARDS.size());
    }

    private Long findOrCreateMember(String userid, String nickname) {
        return memberRepository.findByUserid(userid).map(Member::getId)
                .orElseGet(() -> memberService.signup(new MemberSignupForm(userid, UUID.randomUUID().toString(), nickname)));
    }

    private Long writePost(String abbr, SeedPost post, Long author, boolean checklist) throws JsonProcessingException {
        String content = post.lead() + "\n" + String.join("\n", post.paragraphs());
        var style = Map.of("color", checklist ? "#2563eb" : "#15803d", "fontSize", "20px");
        var lead = Map.of("type", "text", "text", post.lead(),
                "marks", List.of(Map.of("type", "bold"), Map.of("type", "textStyle", "attrs", style)));
        List<Map<String, Object>> nodes = new ArrayList<>();
        nodes.add(Map.of("type", "paragraph", "content", List.of(lead)));
        var paragraphs = Arrays.stream(post.paragraphs()).map(InitData::paragraph).toList();
        if (checklist) {
            var items = paragraphs.stream()
                    .map(paragraph -> Map.of("type", "listItem", "content", List.of(paragraph))).toList();
            nodes.add(Map.of("type", "bulletList", "content", items));
        } else {
            nodes.addAll(paragraphs);
        }
        String richContent = objectMapper.writeValueAsString(Map.of("type", "doc", "content", nodes));
        return postService.writePost(new PostWriteForm(abbr, post.title(), content, null, richContent), author, null);
    }

    private static Map<String, Object> paragraph(String text) {
        return Map.of("type", "paragraph", "content", List.of(Map.of("type", "text", "text", text)));
    }

    private record SeedBoard(String abbr, String name, SeedPost guide, SeedPost discussion, String comment) {}

    private record SeedPost(String title, String lead, String... paragraphs) {}
}
