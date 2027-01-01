package com.example.test01

object TypoCorrector {

private val enDict: Set<String> = setOf(
"the","be","to","of","and","a","in","that","have","i",
"it","for","not","on","with","he","as","you","do","at",
"this","but","his","by","from","they","we","say","her","she",
"or","an","will","my","one","all","would","there","their","what",
"so","up","out","if","about","who","get","which","go","me",
"hello","thanks","thank","please","sorry","yes","no","okay",
"good","great","nice","bad","work","home","test","code","build",
"keyboard","typo","correct","input","android","kotlin","project",
"message","email","meeting","today","tomorrow","people","time",
"when","where","why","how","because","really","very","much"
)

private val koReplacements: List<Pair<String, String>> = listOf(
"한ㅂㄴ" to "한번",
"필오ㅗ하머ㅓㄴ" to "필요하면", "전체허ㅏ머ㅓㄴ" to "전체화면", "부분화머ㅓㄴ" to "부분화면", "번어ㅓㄱ" to "번역", "허ㅏ머ㅓㄴ" to "화면", "하머ㅓㄴ" to "하면", "클리뽀드" to "클립보드", "붙어ㅓ넣기" to "붙여넣기", "고ㅗ정" to "고정", "벼루ㅗ" to "별로", "브뤄" to "블러", "운래" to "원래", "찍힐" to "찍힐", "눌리는거" to "눌리는 거", "해달라고" to "해달라고", "올라가버렸네" to "올라가 버렸네", "안물어보고" to "안 물어보고", "물어보자" to "물어보자", "추천단어" to "추천 단어", "다음단어" to "다음 단어", "맞춤법오타" to "맞춤법 오타", "단모음" to "단모음", "단자음" to "단자음", "자동수정" to "자동 수정", "자동교정" to "자동 교정", "엊ㄱ나" to "없나", "마치머ㅛ" to "마침표", "마치머표" to "마침표", "마침머" to "마침표",
"운래" to "원래", "보여쥬" to "보여줘", "춫ㄴ" to "추천", "됬" to "됐", "됍" to "됨", "됬다" to "됐다", "됬어" to "됐어",
"몇일" to "며칠", "오랫만" to "오랜만", "금새" to "금세",
"어떻해" to "어떻게", "역활" to "역할", "할께" to "할게",
"갈께" to "갈게", "올께" to "올게", "줄께" to "줄게", "볼께" to "볼게",
"해븓고" to "해보고", "븓고" to "보고", "븓요" to "봐요",
"않되" to "안 돼", "안되" to "안 돼", "않돼" to "안 돼",
"되요" to "돼요", "됬요" to "됐어요",
"왠지" to "왠지", "웬지" to "왠지", "왠만" to "웬만",
"깨끗히" to "깨끗이", "솔직히" to "솔직히", "솔직이" to "솔직히",
"일일히" to "일일이", "틈틈히" to "틈틈이", "곰곰히" to "곰곰이",
"어의없" to "어이없", "희안" to "희한",
"설겆이" to "설거지", "뒷치닥거리" to "뒤치다꺼리",
"바램" to "바람", "설레임" to "설렘", "두루뭉실" to "두루뭉술",
"삼가해" to "삼가", "금새" to "금세", "일찌기" to "일찍이",
"가까히" to "가까이", "멀리서" to "멀리서", "빨리빨리" to "빨리빨리",
"구지" to "굳이", "굳히" to "굳이", "같이" to "같이",
"맞추다" to "맞추다", "마추다" to "맞추다",
"틀리다" to "틀리다", "다르다" to "다르다",
"않고" to "않고", "안고" to "안고",
"했읍니다" to "했습니다", "합니다" to "합니다",
"이예요" to "이에요", "이애요" to "이에요",
"뭐예요" to "뭐예요", "머예요" to "뭐예요",
"그랫" to "그랬", "이랫" to "이랬", "저랫" to "저랬",
"갔읍니다" to "갔습니다", "왔읍니다" to "왔습니다",
"읍니다" to "습니다", "읍니다" to "습니다",
"할수" to "할 수", "될수" to "될 수", "볼수" to "볼 수",
"있을수" to "있을 수", "없을수" to "없을 수", "먹을수" to "먹을 수",
"만들수" to "만들 수", "갈수" to "갈 수", "올수" to "올 수",
"줄수" to "줄 수", "쓸수" to "쓸 수", "알수" to "알 수",
"것같" to "것 같", "거같" to "거 같",
"수있" to "수 있", "수없" to "수 없",
"데로" to "대로", "대루" to "대로",
"으로써" to "으로써", "로서" to "로서",
"든지" to "든지", "던지" to "던지",
"왠일" to "웬일", "웬일" to "웬일",
"뵈요" to "봬요", "뵈어" to "봬어",
"치루" to "치르", "치루다" to "치르다",
"들리다" to "들리다", "들리" to "들리",
"낳다" to "낳다", "낫다" to "낫다",
"부치다" to "부치다", "붙이다" to "붙이다",
"가르키" to "가리키", "가르치" to "가르치",
"맞히다" to "맞히다", "맞추다" to "맞추다",
"잃어버리" to "잃어버리", "일어버리" to "잃어버리",
"어떡해" to "어떡해", "어떻해" to "어떻게",
"그렇게" to "그렇게", "그러케" to "그렇게",
"이렇게" to "이렇게", "이러케" to "이렇게",
"저렇게" to "저렇게", "저러케" to "저렇게",
"많이" to "많이", "만이" to "많이",
"조금" to "조금", "조굼" to "조금",
"지금" to "지금", "지굼" to "지금",
"오늘" to "오늘", "오눌" to "오늘",
"내일" to "내일", "네일" to "내일",
"어제" to "어제", "어재" to "어제",
"정말" to "정말", "정맬" to "정말",
"진짜" to "진짜", "진자" to "진짜",
"아니" to "아니", "아늬" to "아니",
"그래" to "그래", "그레" to "그래",
"그래서" to "그래서", "그레서" to "그래서",
"하지만" to "하지만", "하지먄" to "하지만",
"그리고" to "그리고", "그리구" to "그리고",
"그런데" to "그런데", "그런대" to "그런데",
"때문에" to "때문에", "때무네" to "때문에",
"위해" to "위해", "위헤" to "위해",
"대해" to "대해", "대헤" to "대해",
"통해" to "통해", "통헤" to "통해",
"같이" to "같이",
"처럼" to "처럼", "처름" to "처럼",
"부터" to "부터", "부텨" to "부터",
"까지" to "까지", "까디" to "까지",
"에게" to "에게", "에개" to "에게",
"한테" to "한테", "한태" to "한테",
"에서" to "에서", "에셔" to "에서",
"으로" to "으로", "으로" to "으로",
"이라" to "이라", "이라" to "이라",
"하면" to "하면", "하먄" to "하면",
"되면" to "되면", "되먄" to "되면",
"보면" to "보면", "보먄" to "보면",
"가면" to "가면", "가먄" to "가면",
"오면" to "오면", "오먄" to "오면",
"하고" to "하고", "하구" to "하고",
"되고" to "되고", "되구" to "되고",
"보고" to "보고", "보구" to "보고",
"가고" to "가고", "가구" to "가고",
"오고" to "오고", "오구" to "오고",
"해서" to "해서", "헤서" to "해서",
"돼서" to "돼서", "되서" to "돼서",
"봐서" to "봐서", "바서" to "봐서",
"가서" to "가서", "가셔" to "가서",
"와서" to "와서", "와셔" to "와서",
"해요" to "해요", "헤요" to "해요",
"돼요" to "돼요", "되요" to "돼요",
"봐요" to "봐요", "바요" to "봐요",
"가요" to "가요", "가여" to "가요",
"와요" to "와요", "와여" to "와요",
"있어" to "있어", "잇어" to "있어",
"없어" to "없어", "업어" to "없어",
"했어" to "했어", "햇어" to "했어",
"됐어" to "됐어", "됬어" to "됐어",
"봤어" to "봤어", "밨어" to "봤어",
"갔어" to "갔어", "갓어" to "갔어",
"왔어" to "왔어", "왓어" to "왔어",
"먹어" to "먹어", "머거" to "먹어",
"읽어" to "읽어", "일거" to "읽어",
"앉아" to "앉아", "안자" to "앉아",
"놓아" to "놓아", "노아" to "놓아",
"좋아" to "좋아", "조아" to "좋아",
"많아" to "많아", "마나" to "많아",
"싫어" to "싫어", "시러" to "싫어",
"괜찮" to "괜찮", "괜찬" to "괜찮",
"괜찮아" to "괜찮아", "괜찬아" to "괜찮아",
"미안" to "미안", "미얀" to "미안",
"고마워" to "고마워", "고마어" to "고마워",
"감사" to "감사", "감샤" to "감사",
"사랑" to "사랑", "사랑" to "사랑",
"행복" to "행복", "행복" to "행복",
"건강" to "건강", "건강" to "건강",
"조심" to "조심", "조심" to "조심",
"천천히" to "천천히", "천천이" to "천천히",
"빨리" to "빨리", "빨리" to "빨리",
"자주" to "자주", "자주" to "자주",
"가끔" to "가끔", "가끔" to "가끔",
"항상" to "항상", "항상" to "항상",
"절대" to "절대", "절대" to "절대",
"반드시" to "반드시", "반듯이" to "반드시",
"꼭" to "꼭", "꼭" to "꼭",
"이미" to "이미", "이미" to "이미",
"아직" to "아직", "아직" to "아직",
"벌써" to "벌써", "벌써" to "벌써",
"드디어" to "드디어", "드디어" to "드디어",
"결국" to "결국", "결국" to "결국",
"사실" to "사실", "사실" to "사실",
"물론" to "물론", "물론" to "물론",
"당연" to "당연", "당연" to "당연",
"혹시" to "혹시", "혹시" to "혹시",
"아마" to "아마", "아마" to "아마",
"만약" to "만약", "만약" to "만약",
"설마" to "설마", "설마" to "설마",
"역시" to "역시", "역시" to "역시",
"과연" to "과연", "과연" to "과연",
"도대체" to "도대체", "도대체" to "도대체",
"어쨌든" to "어쨌든", "어쨋든" to "어쨌든",
"어차피" to "어차피", "어차피" to "어차피",
"차라리" to "차라리", "차라리" to "차라리",
"오히려" to "오히려", "오히려" to "오히려",
"게다가" to "게다가", "게다가" to "게다가",
"더구나" to "더구나", "더구나" to "더구나",
"하물며" to "하물며", "하물며" to "하물며",
"심지어" to "심지어", "심지어" to "심지어",
"마침내" to "마침내", "마침내" to "마침내",
"끝내" to "끝내", "끝내" to "끝내",
"결코" to "결코", "결코" to "결코",
"도무지" to "도무지", "도무지" to "도무지",
"전혀" to "전혀", "전혀" to "전혀",
"별로" to "별로", "별로" to "별로",
"그다지" to "그다지", "그다지" to "그다지",
"아무래도" to "아무래도", "아무래도" to "아무래도",
"아무튼" to "아무튼", "아무튼" to "아무튼",
"하여튼" to "하여튼", "하여튼" to "하여튼",
"아무튼" to "아무튼", "아무튼" to "아무튼"
)

// koReplacements 선형 탐색을 Map 조회로 바꿉니다. 중복 키는
// 기존 선형 탐색처럼 첫 번째 값을 씁니다.
private val koReplacementMap: Map<String, String> by lazy {
    val map = LinkedHashMap<String, String>()
    for ((wrong, right) in koReplacements) {
        if (wrong !in map) map[wrong] = right
    }
    map
}

fun correct(text: String, fuzzyEnglish: Boolean = true): String {
if (text.isBlank()) return text
if (CorrectionGuard.isBlocked(text)) return text

koReplacementMap[text]?.let { return it }
// 전체 교정처럼 많은 단어를 한꺼번에 바꿀 때는 작은 영어 사전에서
// 가깝다는 이유만으로 단어를 바꾸지 않습니다(예: word -> work).
if (!fuzzyEnglish) return text

if (text.length < 3) return text
if (!text.all { it.isLetter() }) return text

val lower = text.lowercase()
if (lower in enDict) return text

var best = lower
var bestDist = Int.MAX_VALUE
for (w in enDict) {
val d = levenshtein(lower, w)
if (d < bestDist) { bestDist = d; best = w }
}
if (bestDist == 1) {
return when {
text.all { it.isUpperCase() } -> best.uppercase()
text[0].isUpperCase() -> best.replaceFirstChar { it.uppercase() }
else -> best
}
}
return text
}

private fun levenshtein(a: String, b: String): Int {
val dp = Array(a.length + 1) { IntArray(b.length + 1) }
for (i in 0..a.length) dp[i][0] = i
for (j in 0..b.length) dp[0][j] = j
for (i in 1..a.length) {
for (j in 1..b.length) {
val cost = if (a[i - 1] == b[j - 1]) 0 else 1
dp[i][j] = minOf(
dp[i - 1][j] + 1,
dp[i][j - 1] + 1,
dp[i - 1][j - 1] + cost
)
}
}
return dp[a.length][b.length]
}

// 키보드 배치 좌표 (행, 열) - 옆 키 오타 후보 생성용
private val keyPositions: Map<String, Pair<Int, Double>> = mapOf(
"ㅂ" to (0 to 0.0), "ㅈ" to (0 to 1.0), "ㄷ" to (0 to 2.0), "ㄱ" to (0 to 3.0),
"ㅅ" to (0 to 4.0), "ㅗ" to (0 to 5.0), "ㅐ" to (0 to 6.0), "ㅔ" to (0 to 7.0),
"ㅁ" to (1 to 0.0), "ㄴ" to (1 to 1.0), "ㅇ" to (1 to 2.0), "ㄹ" to (1 to 3.0),
"ㅎ" to (1 to 4.0), "ㅓ" to (1 to 5.0), "ㅏ" to (1 to 6.0), "ㅣ" to (1 to 7.0),
"ㅋ" to (2 to 0.5), "ㅌ" to (2 to 1.5), "ㅊ" to (2 to 2.5), "ㅍ" to (2 to 3.5),
"ㅜ" to (2 to 4.5), "ㅡ" to (2 to 5.5)
)

// 빠진 키를 끼워 넣을 때 쓰는 복합모음 짝입니다.
// 예: ㅏ 앞에 ㅗ를 넣으면 ㅘ, ㅗ 뒤에 ㅏ를 넣으면 ㅘ
private val compoundVowelBefore: Map<String, List<String>> = mapOf(
    "ㅏ" to listOf("ㅗ"), "ㅐ" to listOf("ㅗ"),
    "ㅣ" to listOf("ㅗ", "ㅜ", "ㅡ"),
    "ㅓ" to listOf("ㅜ"), "ㅔ" to listOf("ㅜ")
)
private val compoundVowelAfter: Map<String, List<String>> = mapOf(
    "ㅗ" to listOf("ㅏ", "ㅐ", "ㅣ"),
    "ㅜ" to listOf("ㅓ", "ㅔ", "ㅣ"),
    "ㅡ" to listOf("ㅣ")
)

private val koDict: Set<String> by lazy {
    val words = mutableSetOf<String>()
    for ((_, right) in koReplacements) words.addAll(right.split(" "))
    words.addAll(listOf(
        "안녕하세요", "감사합니다", "죄송합니다", "괜찮아요", "알겠습니다",
        "모르겠어요", "생각", "사람", "시간", "오늘", "내일", "어제", "지금",
        "여기", "저기", "어디", "무엇", "어떻게", "왜", "정말", "진짜",
        "많이", "조금", "빨리", "천천히", "다시", "먼저", "나중에", "함께",
        "키보드", "오타", "수정", "확인", "완료", "시작", "종료", "저장",
        "파일", "사진", "영상", "음성", "인식", "기능", "설정", "화면",
        "버튼", "위치", "크기", "배치", "오른쪽", "왼쪽", "위쪽", "아래쪽",
        "백스페이스", "스페이스", "마침표", "한글", "영어", "기호", "숫자",
        "같은", "것도", "여행", "중국", "괜찮았나요", "은", "관련", "자동", "자동으로", "수정", "키보드", "해줘", "해주세요", "됐어요", "했어요", "갔어요", "왔어요", "봤어요",
        "먹었어요", "좋아요", "싫어요", "있어요", "없어요", "같아요", "달라요",
        // ㅔ/ㅣ 교환의 기준 단어입니다. 후보가 여기 있을 때만
        // 자동 교체하고, 원래 단어가 여기 있으면 제대로 친
        // 것으로 보고 건드리지 않습니다(예: 이게→에게 방지).
        "이제", "이게", "저게", "그게", "세게", "네게", "내게", "제게",
        "되게", "크게", "작게", "쉽게", "어렵게", "빠르게", "느리게", "늦게",
        "문제", "실제", "전체", "현재", "세계", "기계", "단계", "관계",
        "경제", "주제", "과제", "설계", "얘기", "이야기", "거기", "대기",
        "게임", "페이지", "메시지", "이미지", "서비스", "체크", "메모",
        "재미", "의미", "준비", "회의", "주의", "사이", "차이", "나이",
        "기기", "시기", "비행기", "전기", "인기", "보기", "쓰기", "읽기",
        "세상", "세월", "세금", "세기", "제목", "제공", "제안", "제외",
        "이전", "이후", "이상", "이하", "이내", "이외", "이유", "이용",
        // 제대로 친 흔한 단어가 일반 교정에 걸려 바뀌지 않게
        // 사전에 넣어 보호합니다.
        "프로그램", "자동차", "가족", "시장", "친구", "컴퓨터",
        "휴대폰", "음식", "바다", "마을", "학교", "것도", "되면",
        "시계", "지게", "점심", "인천", "배달", "소리", "친구들",
        "국가", "축구", "닫다", "밖에", "연결", "명령",
        // 서버 상태 확인처럼 자주 쓰는 말입니다. 사전에 있어야
        // 붙여 친 말(서버확인)로 나눠 볼 수 있고, 제대로 친
        // 오라클·인스턴스·로그도 바뀌지 않게 보호됩니다.
        "서버", "오라클", "인스턴스", "로그", "생성", "시도",
        "보여주는", "보여줘",
        // 자주 쓰는 말입니다. 사전에 있어야 빠진 키를 끼워 넣은
        // 후보(ㄱㄴ데 -> 근데, 상태혹인 -> 상태확인,
        // ㅍ롬ㅍ트 -> 프롬프트, 배끄란드로 -> 백그라운드로)를
        // 인정하고, 제대로 친 말도 바뀌지 않게 보호됩니다.
        "근데", "상태", "백그라운드", "프롬프트", "공간", "소스",
        "코드", "토큰", "라디오", "새벽", "안나옴", "것",
        // 자주 쓰는 말입니다. 사전에 있어야 거바말고 -> 서버말고,
        // 게이맸는데 -> 게임했는데, 아노이게 -> 안보이게,
        // 하즈고 -> 하자고, 븐서구기록 -> 분석기록,
        // 그븐 -> 구분 후보를 인정합니다.
        "말고", "했는데", "안보이게", "하자고", "분석", "기록", "구분",
        // 자주 쓰는 말입니다. 사전에 있어야 열려있ㄴㄴ데 ->
        // 열려있는데, 업사면 -> 없으면, 해졸래 -> 해줄래,
        // 섭쪽 -> 서버쪽 후보를 인정하고 제대로 친 말도
        // 바뀌지 않게 보호됩니다. 쪽은 서버쪽처럼 뒤에 붙는
        // 한 글자 말이라 나눠 볼 수 있게 넣습니다.
        "열려", "있는데", "없으면", "있으면", "해줄래", "줄래", "쪽", "서버쪽",
        // 자주 쓰는 말입니다. 사전에 있어야 노레 -> 노래,
        // ㅍㄹ레이 -> 플레이, 재생ㅎ고 -> 재생하고,
        // 애끼스 -> 액기스 후보를 인정하고 제대로 친 말도
        // 바뀌지 않게 보호됩니다. 근대·네일·실재·전채·세개·
        // 데로·이재는 ㅐ/ㅔ를 바꾼 형태가 사전 단어(근데·내일·
        // 실제·전체·세계·대로·이제)와 겹치는 제대로 된 말이라
        // 보호용으로 함께 넣습니다.
        "노래", "플레이", "재생", "액기스", "엑기스", "틀어줘",
        // 플레이스는 플레이+수(사전 단어 두 개)로 나눠지는
        // 플레이수로 옆 모음 교환돼 제대로 쳐도 바뀌었습니다.
        // 사전에 넣으면 플레이스는 그대로 두고, ㅡ 대신 ㅜ를
        // 누른 플레이수는 플레이스로 고쳐집니다.
        "플레이스",
        "근대", "네일", "실재", "전채", "세개", "데로", "이재",
        // 자주 쓰는 말입니다. 사전에 있어야 시안성 -> 시인성,
        // 업그렝드 -> 업그레이드, 통핮앱 -> 통합앱 후보를
        // 인정하고 제대로 친 말도 바뀌지 않게 보호됩니다.
        // 시안은 제대로 된 말이라 보호용으로 함께 넣습니다.
        // 더는 더작게처럼 한 글자 부사가 붙은 말을 나눠
        // 볼 수 있게 넣습니다.
        "시인성", "시인", "시안", "업그레이드", "통합", "앱", "통합앱",
        "매치", "속도", "찾으면", "빨랐으면", "더",
        // 자주 쓰는 말입니다. 사전에 있어야 가능한가·있는·대화가
        // 제대로 친 말로 보호됩니다.
        "가능", "가능한", "있는", "대화",
        // 자주 쓰는 말입니다. 사전에 있어야 야깐 -> 약간,
        // 가끈 -> 가끔, 십힘 -> 씹힘 후보를 인정하고 제대로
        // 친 말도 바뀌지 않게 보호됩니다.
        "약간", "씹힘", "반응", "반응속도", "느림",
        // 자주 쓰는 말입니다. 사전에 있어야 부끅성 -> 북극성처럼
        // 같은 자음 두 번의 다른 해석(받침+초성) 후보를 인정하고
        // 제대로 친 북극성·별자리도 바뀌지 않게 보호됩니다.
        "북극성", "별자리",
        // 수저는 사전에 있어야 수저의·수저에처럼 제대로 친
        // 말이 수정 뒤 모음이 더 눌린 경우로 바뀌지 않습니다.
        "수저",
        // 자주 쓰는 말입니다. 사전에 있어야 빠진 모음을 끼워
        // 넣은 후보(ㅋㄹ라 -> 클라)를 인정하고, 앞뒤 낱자를
        // 떼어 낸 가운데 말(ㄴ안됨 -> 안됨)도 인정합니다.
        // 제대로 친 안됨이 아니됨(아니+됨)으로 바뀌는 것도
        // 막습니다. 칼라·콜라는 넣지 않습니다. 함께 넣으면
        // ㅋㄹ라의 끼워 넣기 후보가 셋으로 갈려 어느 쪽인지
        // 알 수 없어 고치지 못합니다.
        "클라", "안됨",
        // 제대로 친 흔한 말이 사전에 없어 자동 교체되던 것을
        // 막습니다. 안돼 -> 아니돼(모음 끼워 넣기),
        // 로그인 -> 로그안(옆 모음 교환), 이메일 -> 이미알
        // (옆 모음 두 번 교환), 식당 -> 시기랑, 가스 -> 갔어,
        // 되는 -> 다시는, 동영상 -> 될영상, 클라우드 ->
        // 클라은처럼 바뀌었습니다. 빌드·실행·삭제·추가·선택·
        // 클릭은 해요가 붙은 말(빌드해요 -> 바다해요)이
        // 바뀌지 않게 어간으로 넣고, 해는 로그인해처럼
        // 해가 붙은 말을 나눠 볼 수 있게 넣습니다.
        // 사전에 있으면 확정 순간에 일찍 돌아가 교정 후보
        // 계산도 하지 않으므로 키 반응도 늦어지지 않습니다.
        "안돼", "되는", "로그인", "로그아웃", "이메일",
        "식당", "가스", "동영상", "클라우드", "클라리넷",
        "어댑터", "삼각대", "할일",
        "빌드", "실행", "삭제", "추가", "선택", "클릭", "해",
        // 검색해요 -> 감사해요, 설치해요 -> 소리해요,
        // 복사해요 -> 보고해요, 업로드를 -> 앱로그를처럼
        // 바뀌던 어간과, 추가를 넣은 뒤 충전기 -> 추가전기로
        // 바뀌지 않게 충전도 함께 넣습니다.
        "검색", "설치", "복사", "업로드", "충전",
        // 기가 사전에 없어 충전+기로 나눠 볼 수 없으므로
        // 충전기·복사기는 통째로 넣습니다. 안 넣으면
        // 옆 모음 교환으로 충전가·복사가가 됩니다.
        "충전기", "복사기",
        // 흔한 말을 1527개 형태(맨말·조사·해요·해주세요·
        // 입니다)로 검사해 제대로 쳤는데 바뀌던 말입니다.
        // 예: 하늘 -> 한글, 주말 -> 정말, 문자은 -> 문제은,
        // 카드은 -> 코드은, 블로그 -> 볼로그, 말해요 ->
        // 마을해요, 설명해요 -> 설정해요, 축하합니다 ->
        // 추가합니다. 어간을 넣으면 조사·해요·해주세요·
        // 합니다가 붙은 형태도 나눠 볼 수 있어 함께
        // 보호됩니다. 알아요·싸요·꺼요·갚아요·낮에·크다·
        // 많다·달다·진짜요·아니에요·글쎄·행복하다·역시나·
        // 혹시나는 나눠 볼 수 없어 통째로 넣습니다.
        // 날씨·약국·칫솔·세탁기·답변·글쎄·진짜요는
        // 받침+쌍자음 조합(낤시·야꾹·치쏠·세타끼·다뼌·
        // 긄세·짅자요)을 다시 읽은 후보가 사전에 있어야
        // 인정됩니다. 뒤·뒤쪽은 두ㅏ쪽 -> 뒤쪽 후보를
        // 인정하고 제대로 친 뒤쪽도 보호합니다. 뒤쪽은
        // 한 글자+한 글자라 나눠 보기에서 제외돼 통째로
        // 넣습니다.
        "날씨", "약국", "칫솔", "세탁기", "오토바이", "거실",
        "다리", "하늘", "오전", "주말", "야근", "공유", "결제",
        "이체", "블로그", "홈페이지", "축소", "회전",
        "프로그래밍", "영상통화", "전화기", "수건", "소주",
        "햄버거", "바나나", "열쇠", "부엌", "나무", "학생",
        "여자", "수업", "산책", "마우스", "밝기", "진동",
        "문자", "사전", "카드", "오류", "메모리",
        "말", "한가", "피곤", "축하", "전송", "정지", "녹음",
        "인쇄", "취소", "신청", "문의", "답변", "설명", "안내",
        "운동", "운전", "요리", "세탁", "접수", "중요", "확실",
        "분명", "뒤", "뒤쪽", "글씨", "말씨", "솜씨",
        "알아요", "싸요", "꺼요", "갚아요", "낮에", "크다",
        "많다", "달다", "진짜요", "아니에요", "글쎄",
        "행복하다", "역시나", "혹시나",
        // 위 단어를 넣은 뒤 새로 생긴 오교정입니다.
        // 채소 -> 취소, 오후 -> 오류, 아이디 -> 아니뒤,
        // 반찬에서 -> 바나나에서, 딸기에서 -> 다리에서,
        // 누나에서 -> 문자에서, 맛없어요 -> 말없어요,
        // 아파요 -> 알아요, 사요 -> 싸요, 청소해요 ->
        // 축소해요, 학생입니다 -> 학생합니다.
        // 입니다를 넣으면 학생입니다처럼 나눠 볼 수 있습니다.
        "채소", "오후", "아이디", "잘라내기", "일시정지",
        "반찬", "딸기", "누나", "청소", "입니다",
        "맛없어요", "아파요",
        // 사요를 사전에 넣으면 보여주세요 -> 보여줘사요처럼
        // 뒤쪽 부품으로 쓰여 exactProtectedWords로 옮겼습니다.
        // 눈사람 -> 누나사람, 챗봇 -> 채소볼, 써요 ->
        // 수사요, 처음입니다 -> 다음입니다도 함께 막습니다.
        "눈사람", "챗봇", "써요", "처음",
        // 자주 쓰는 말입니다. 사전에 있어야 ㄱ듢김 -> 끊김처럼
        // 옆 자음을 잘못 누른 후보를 인정하고, 제대로 친
        // 끊김이(끊김+이)·끊긴다고도 바뀌지 않게 보호됩니다.
        // 끊긴다고는 낱자가 가운데 낀 말(끊긴다고ㅜ하고)을
        // 앞말로 나눠 볼 때도 씁니다.
        "끊김", "끊긴다", "끊긴다고",
        // 제대로 친 흔한 말이 사전에 없어 바뀌던 말입니다.
        // 정리 -> 저기, 심리 -> 시기(받침 제거+초성 교환),
        // 우리 -> 위치, 일반 -> 이라만(기존 일반 교정).
        // 자리는 정리를 넣은 뒤 자리 -> 정리가 돼 함께
        // 넣습니다. 사전에 있으면 확정 순간에 일찍
        // 돌아갑니다.
        "정리", "심리", "우리", "일반", "자리",
        // 제대로 친 흔한 말이 사전에 없어 바뀌던 말입니다.
        // 이것도 -> 왜것도, 이것에서 -> 있어에서,
        // 이것해줘 -> 에서해줘, 응암에서 -> 은아마에서.
        // 이것을 넣으면 이것도·이것에서·이것해줘를 나눠 볼
        // 수 있어 함께 보호되고, 응암은 조사 붙은 형태가
        // 보호됩니다. 이것도까지 넣어야 붙여 친 이것도해줘가
        // 이것해줘로 도를 잃지 않습니다.
        "이것", "이것도", "응암",
        // 2026-12-22 대화 오타의 목표 말과 제대로 친 말 보호용입니다.
        // 일부·공개가 있어야 일브공개 -> 일부공개, 기본·틀이 있어야
        // 가보누틀 -> 기본틀, 명령어가 있어야 녕령어 -> 명령어,
        // 그것이 있어야 거것도 -> 그것도, 스튜디오·없이가 있어야
        // 스튜디오ㅜ없이 -> 스튜디오 없이, 유튜브·내가 있어야
        // 유튜브의ㅜ내 -> 유튜브의 내 후보를 인정합니다.
        // 에다가는 거기에다가처럼 붙여 친 말을 나눠 볼 수
        // 있게 넣습니다. 려고·으면·줘 같은 어미를 부품으로
        // 넣으면 가려고·먹으면·알려줘처럼 제대로 친 동사
        // 형태가 거려고·먹어으면·열려줘로 바뀌어, 목표
        // 형태(만들려고·있었으면·가져올까요·모여줘)만
        // 통째로 넣습니다. 거기다가는 거게다가로 바뀌지
        // 않게, 있었는데·있었어요는 있어있는데·있어있어요로
        // 바뀌지 않게 통째로 넣습니다. 그은 그게다가를
        // 나눠 볼 수 있게 넣습니다.
        "일부", "공개", "기본", "기본틀", "명령어", "그것",
        "스튜디오", "없이", "유튜브", "내", "에다가",
        "거기다가", "만들려고", "있었으면", "있었는데",
        "있었어요", "가져올까요", "모여줘", "그",
        // 제대로 친 흔한 말이 새 로직으로 바뀌던 것을
        // 막습니다. 저것도 -> 더것도, 그거 -> 그것,
        // 내것 -> 내가서, 재미만을 -> 재미만들. 만을 넣으면
        // 재미만처럼 만이 붙은 말을 나눠 볼 수 있습니다.
        // 틀은 부품으로 넣으면 틀려가
        // 틀로서로 바뀌어 기본틀만 통째로 넣습니다.
        "저것", "그거", "내것", "만", "만을",
        // 없는은 있는과 짝인 말로, 없는지처럼 지가 붙은
        // 형태를 나눠 볼 수 있게 넣습니다. 대명사는 사전
        // 부품으로 넣으면 연결나이 -> 연결이가 깨지고
        // 나만 -> 나무나가 돼 exactProtectedWords에 둡니다.
        "없는",
        // 2026-12-23 대화 오타의 목표 말과 제대로 친 말
        // 보호용입니다. 사전에 없어 서명 -> 설명,
        // 내역 -> 내여기, 내역을 -> 내여기을,
        // 확인하는 -> 확인이하는, 각각 -> 가고갈,
        // 가능하게 -> 가능그게처럼 제대로 쳐도 바뀌었고,
        // 서며우불일치 -> 서명불일치, 면세저무 -> 면세점,
        // 가깍 -> 각각(같은 자음 두 번의 다른 해석),
        // ㄴ지 -> 인지 후보를 인정할 기준도 없었습니다.
        // 확인하는·가능하게는 하는·하게를 부품으로 넣으면
        // 다른 활용형까지 나눠 보게 돼 통째로만 넣고,
        // 몇명인지는 몇명+인지로 나눠 볼 수 있게 넣습니다.
        "서명", "불일치", "내역", "각각", "면세점",
        "구매", "관리", "확인하는", "가능하게",
        "몇명", "인지",
        // 2026-12-23 저녁 대화 오타의 목표 말과 제대로 친
        // 말 보호용입니다. 사전에 없어 정보ㅜ자루나오게,
        // 오라이누오프라인도, 표시ㅡ안하기, 폰ㅇ에서,
        // 수동ㅇ로, 면세푸무, 가겨오면 후보를 인정할
        // 기준이 없었습니다. 하기·하는은 안하기(안+하기),
        // 표시하기(표시+하기), 정보하는(정보+하는)처럼
        // 나눠 볼 수 있게 넣고, 나오게·가져오면·눌러야는
        // 활용형이라 통째로만 넣습니다(나오·가져오·눌러를
        // 부품으로 넣으면 다른 활용형까지 나눠 보게 됩니다).
        "정보", "잘", "나오게", "온라인", "오프라인",
        "표시", "하기", "하는", "폰", "수동", "탭",
        "눌러야", "면세품", "가져오면",
        // 2026-12-23 저녁 대화 오타의 목표 말입니다.
        // 웹이 없어 웹이서 -> 웹에서, 없고가 없어
        // 오라이느없고 -> 온라인없고, 들어가지가 없어
        // 오프라이느들어가지 후보를 인정할 기준이
        // 없었습니다. 웹은 한 글자 명사라 웹에서처럼
        // 조사 붙은 형태를 나눠 볼 수 있게 넣고,
        // 없고·들어가지도 뒤쪽 부품으로 쓸 수 있게
        // 사전에 넣습니다. 좋지·않나·않았는데·
        // 실제로는·들리는게는 활용형이라 뒤쪽 부품으로
        // 쓰면 다른 말이 후보로 바뀔 수 있어
        // exactProtectedWords에, 나오는·실제적으로는
        // wholeOnlyProtectedWords에 둡니다.
        "웹", "없고", "들어가지",
        // 조합·폴더는 자주 쓰는 명사인데 사전에 없어
        // 조합해서 -> 조금해서, 조합으로 -> 좋아으로처럼
        // 제대로 쳐도 바뀌었습니다. 사전에 넣으면
        // 조합+해서, 폴더+를처럼 나눠 볼 수 있고
        // 제대로 친 말도 보호됩니다.
        "조합", "폴더",
        // 2026-12-24 대화 오타(업데디트·사용자ㅜ편의성·
        // 우서누신세계·면시점이라더·좌야하면·줅게·
        // 생기게ㅜ업그레이드)의 목표 말과 제대로 친 말
        // 보호용입니다. 사전에 없어 업데디트 -> 업데이트
        // 후보를 인정하지 못했고, 적용 -> 저이용,
        // 됩니다 -> 더입니다, 신세계 -> 시도세계처럼
        // 제대로 친 말이 바뀌었습니다.
        // 생기는 생기다의 어간이자 명사라 넣고, 게·후는
        // 어미·뒤말로 나눠 볼 수 있게 넣습니다.
        // 업데이트·신세계는 옆 자음 교환 후보로도 씁니다.
        // 우선·봐야는 우서누 -> 우선, 좌야하면 -> 봐야하면
        // 처럼 앞 부분이 사전 말이 될 때 인정합니다.
        "업데이트", "사용자", "편의성", "우선", "신세계",
        "봐야", "적용", "됩니다", "생기", "후",
        // 제대로 친 흔한 동사 활용형·명사가 사전에 없어 조합·일반
        // 교정으로 바뀌던 말입니다. 2026-12-24 검사에서 있다 -> 이라,
        // 받다 -> 바다더, 결과 -> 거실과, 들어 -> 드디어,
        // 같으면 -> 같오면, 국내 -> 구매, 사용해 -> 사요왜,
        // 닫게 -> 단계, 듣지 -> 든지, 학과 -> 학교처럼 바뀌었고,
        // 받침 뒤 같은 자음을 두 번 누른 입력(머꼬·바따·하꽈)이
        // 이 말로 돌아오는 기준으로도 씁니다.
        "있다", "없다", "받다", "받고", "받게", "받지", "받아",
        "얻다", "얻고", "얻지", "걷다", "믿다", "듣다", "듣지", "묻다",
        "닫게", "결과", "들어", "같으면", "국내", "사용해", "낮다",
        "잊다", "맑다", "학과", "학기", "국기", "각국", "식구", "식구들",
        "식기", "목격", "직급", "먹고", "먹게", "죽고", "죽게", "작가",
        "작고", "맞지", "찾지", "늦지", "낮지", "젖지", "잊지",
        "있었다", "없었다",
        // 2026-12-27 대화 오타(점으르·이거ㅜ)의 목표 말과
        // 제대로 친 말 보호용입니다. 점이 사전에 없어
        // 점을 -> 저마을처럼 제대로 친 말이 바뀌었고,
        // 어떤도 흔한 관형사인데 사전에 없어 어디던으로
        // 바뀌어 함께 넣습니다. 점은 한 글자 명사라
        // 점을·점이처럼 조사 붙은 형태를 나눠 볼 수 있게
        // 넣습니다. 이거·저거는 사전 부품으로 넣으면
        // 이거루다 -> 이거듣다처럼 제대로 친 말이 바뀌어
        // wholeOnlyProtectedWords에 둡니다.
        "점", "어떤"
        // 정도는 사전 부품으로 넣으면 들릴정도 ->
        // 들리정도가 돼 exactProtectedWords에 둡니다.
    ))
    words
}

// 통째로만 보호하고 나눠 보기의 뒤쪽 부품으로는 쓰지
// 않는 말입니다. 할인을 사전에 넣으면 수정학인의 후보가
// 수정확인·수정할인 둘로 갈려 스정학인 -> 수정확인이
// 깨지고, 사요를 넣으면 보여주세요가 보여줘사요가
// 됩니다. 앞쪽 부품(할인해요)과 조사 앞 어간(할인을)
// 으로는 인정합니다.
// 대명사 나·너·저·네도 여기에 둡니다. 사전에 없어
// 나한테 -> 내한테, 너한테 -> 내한테, 저한테 -> 더한테,
// 나에게 -> 내에게처럼 제대로 친 말이 옆 모음 교환으로
// 바뀌었습니다. 앞쪽 부품·조사 앞 어간으로는 인정해
// 한테·에게가 붙은 형태가 보호되지만, 뒤쪽 부품으로는
// 쓰지 않아 나만 -> 나무나 같은 후보는 인정되지 않고,
// 연결나이의 나도 사전 단어가 아니라 연결이 교정이
// 그대로 됩니다.
// 정도도 여기에 둡니다. 사전에 없어 정도가 ->
// 저에다가(저+에다가 후보), 정도에서 -> 절대에서처럼
// 제대로 친 말이 바뀌었습니다. 앞쪽 부품·조사 앞
// 어간으로는 인정해 정도가·정도에서·정도해요가
// 보호되지만, 뒤쪽 부품으로는 쓰지 않아 들릴정도 ->
// 들리정도 같은 후보는 인정되지 않습니다.
// 좋지·않나·않았는데·실제로는·들리는게도 여기에
// 둡니다. 사전에 없어 좋지ㅡ않나를 나누지 못하고,
// 제대로 친 않나 -> 아마, 않았는데 -> 안있는데,
// 실제로는 -> 실제으로는, 들리는게 -> 들리늦게처럼
// 바뀌었습니다. 뒤쪽 부품으로는 쓰지 않아 다른
// 말이 이 말들로 바뀌는 후보는 인정되지 않습니다.
// 좋지않나는 붙여 친 형태가 좋지안내로 바뀌어
// 통째로 함께 보호합니다. 나오는·실제적으로는
// 앞쪽 부품으로 인정하면 정보는해요 -> 나오는해요,
// 실제적으로는이 -> 실제적으로나이처럼 비문 형태가
// 후보로 바뀌어 wholeOnlyProtectedWords에 둡니다.
private val exactProtectedWords = setOf(
    "할인", "사요", "나", "너", "저", "정도",
    "좋지", "않나", "좋지않나", "않았는데",
    "실제로는", "들리는게"
)

// 동사 활용형처럼 통째로만 인정하고, 나눠 보기의 앞쪽·뒤쪽
// 부품으로는 쓰지 않는 말입니다. 사전(koDict)에 부품으로
// 넣으면 줄여요 -> 줄여왜(줄여+왜), 즐거운 -> 즐겨은
// (즐겨+은), 줄여서 -> 줄여에서처럼 제대로 친 활용형이
// 부품 조합 후보로 바뀌었습니다. 통째로만 인정하면
// 즐여줘 -> 줄여줘(ㅡ 대신 옆 키 ㅜ), 즐여 -> 줄여,
// ㄷㄹ릴 -> 들릴(빠진 ㅡ 끼워 넣기) 후보는 기존 일반
// 로직이 그대로 인정하고, 제대로 친 줄여·즐겨·줄여줘·
// 들릴은 보호 검사에서 돌아갑니다. 즐겨는 즐기다의
// 활용형이라 줄여와 헷갈리면 안 돼 함께 넣습니다.
// 나오는·실제적으로도 여기에 둡니다. 사전에 없어
// 나오는 -> 나되는, 실제적으로 -> 실제먹을처럼
// 제대로 친 말이 바뀌었지만, 앞쪽 부품으로 인정하면
// 정보는해요 -> 나오는해요, 실제적으로는이 ->
// 실제적으로나이 같은 비문 후보가 인정됩니다.
// 나오는것도 후보는 밀린 는 교정에서만 앞부분으로
// 인정합니다.
private val wholeOnlyProtectedWords = setOf(
    "줄여", "즐겨", "줄여줘", "들릴",
    "나오는", "실제적으로",
    // 알려도 활용형이라 여기에 둡니다. 사전에 없어
    // 알려 -> 열려로 바뀌었습니다. 앞쪽 부품으로
    // 인정하면 즐겨입니다 -> 알려입니다처럼 제대로
    // 친 말이 후보로 바뀌어, 통째로만 보호하고
    // 알려줘는 어미 형태 보호의 어간으로만 씁니다.
    "알려",
    // 이거·저거는 그거와 짝인 대명사입니다. 사전 부품으로
    // 넣으면 이거루다 -> 이거듣다처럼
    // 제대로 친 말이 바뀌어 통째로만 보호합니다. 끝 낱자를
    // 떼어 낸 이거ㅜ -> 이거 인정에는 이 목록을 씁니다.
    "이거", "저거",
    // 즐겨줘는 줄여줘와 짝인 활용형입니다. 통째로 보호하지
    // 않으면 즐겨줘가·즐겨줘로가 즐겨주고로 바뀝니다.
    "즐겨줘"
)

// 흔한 말이지만 사전(koDict)에 넣으면 자동 교정 후보가 돼
// 제대로 친 말이 바뀌는 말입니다. 예: 멘트를 사전에 넣으면
// ㅐ↔ㅔ 자동 교환이 맨트 -> 멘트로 묻지 않고 바꾸고,
// 무료를 넣으면 무로 -> 무료, 무료인 -> 무료안(무료+안)으로
// 바뀝니다. 바꿀은 바꿀건처럼 뒤에 건·게가 붙는 어간이라
// 통째 사전 단어로는 버꿀건 -> 바꿀건 후보를 인정하지
// 못합니다. 맨처음은 사전에 없어 맨처음 -> 만처음(만+처음)
// 으로 바뀌었습니다.
// 그래서 이 말들은 자동 후보로는 쓰지 않고, 추천 줄 후보
// 인정과 원래 말 보호에만 씁니다. 맞춤법성 오타(맨트,
// 버꿀건)는 추천 줄에서 골라야 바뀌고, 낱자가 섞인
// 깨진 입력(무로ㅓ -> 무료)만 기존 낱자 경로로 자동
// 교정합니다.
private val suggestionOnlyWords = setOf(
    "멘트", "무료", "바꿀", "맨처음"
)

// 추천 줄 후보·원래 말 보호용 인정입니다. 자동 교정 후보
// 인정에는 쓰지 않습니다. 사전 말, 추천 전용 말, 그 뒤에
// 조사·건·거야 같은 말이 붙은 형태, 사전 말 뒤에 건·거야가
// 붙은 형태(있는건·있는거야)를 인정합니다. 나눠지는 말·
// 조사 붙은 말까지 넓히면 가구가 -> 가고가, 고리가 ->
// 다리가처럼 제대로 친 말에 엉뚱한 추천 후보가 생겨
// 넓히지 않습니다(원래 말 보호는 기존 검사가 따로 합니다).
// 검사는 단어 길이만큼의 나눠 보기라 추천 줄 계산에서
// 부담이 없습니다.
private fun isSuggestionRecognized(candidate: String): Boolean {
    if (candidate in koDict || candidate in suggestionOnlyWords) {
        return true
    }
    val suffixes = setOf(
        "에서", "으로", "에게", "한테", "부터", "까지",
        "처럼", "보다", "입니다", "거야", "게요",
        "은", "는", "이", "가", "을", "를", "의",
        "도", "에", "만", "로", "랑",
        "인", "건", "까", "네", "군"
    )
    for (stem in suggestionOnlyWords) {
        if (!candidate.startsWith(stem)) continue
        val rest = candidate.substring(stem.length)
        if (rest in suffixes || rest in koDict) return true
    }
    for (ending in listOf("거야", "건")) {
        if (!candidate.endsWith(ending)) continue
        val head = candidate.dropLast(ending.length)
        if (head.length >= 2 &&
            (head in koDict || head in exactProtectedWords ||
                head in suggestionOnlyWords ||
                isSegmentedDictWord(head))
        ) {
            return true
        }
    }
    return false
}

private fun isWeird(text: String): Boolean {
    for (c in text) {
        if (c in 'ㄱ'..'ㅣ') return true // 조합 안 된 자모
        val decomp = HangulComposer.decompose(c) ?: continue
        // 겹받침(읽·앉·없·값)은 정상이므로 이상한 글자로 보지 않습니다.
    }
    return false
}

fun normalizeJamo(word: String): String {
    // ㅍㅡ로그람 -> 프로그램, ㄷㅓ -> 더, ㅈㅔ게 -> 제게 처럼
    // 조합이 끊겨 낱자로 남은 자모를 다시 음절로 합칩니다.
    var result = ""
    for (c in word) result = HangulComposer.append(result, c.toString())
    return result
}

/**
 * 잘못 눌린 구두점 바로 다음에 글자를 이어 치는 상황인지 판단합니다.
 * 예: "에?" + 'ㅅ' -> 구두점이 스페이스 대신 눌린 것으로 봅니다.
 */
fun isAccidentalPunctContext(beforeCursor: String?): Boolean {
    if (beforeCursor == null || beforeCursor.length != 2) return false
    val punct = beforeCursor[1]
    val prev = beforeCursor[0]
    return punct in ",.!?;:" && prev.code in 0xAC00..0xD7A3
}

/** 한글 음절을 자모 단위로 풀어 놓은 문자열 (공백 제외) */
fun jamoSequence(text: String): String {
    val sb = StringBuilder()
    for (ch in text) {
        if (ch == ' ') continue
        val dec = HangulComposer.decompose(ch)
        if (dec != null) {
            sb.append(dec.first).append(dec.second).append(dec.third)
        } else {
            sb.append(ch)
        }
    }
    return sb.toString().lowercase()
}

fun jamoDistance(a: String, b: String): Int =
    levenshtein(jamoSequence(a), jamoSequence(b))

/**
 * AI 교정 결과를 자동으로 적용해도 되는지 보수적으로 검사합니다.
 * 모델이 실제 오타 교정이 아니라 문장을 매끄럽게 다듬는 방향으로
 * 단어를 바꿔 버리는 일(예: 개발중인데 -> 개발자인데)을 막습니다.
 */
fun isSafeAiCorrection(original: String, corrected: String): Boolean {
    if (original.isEmpty() || corrected.isEmpty()) return false
    if (corrected == original) return true
    if (corrected.any { it == '\n' || it == '\r' }) return false
    if (corrected != corrected.trim()) return false
    if (kotlin.math.abs(corrected.length - original.length) > 2) return false
    val punct = ".,!?;:~@#%^&*()_+={}[]|\\/<>\"`'"
    for (c in corrected) {
        if (c in punct && !original.contains(c)) return false
    }
    if (corrected.count { it == ' ' } > original.count { it == ' ' } + 1) return false
    // 띄어쓰기만 고친 경우입니다. 자모 거리로는 0이라 아래
    // 거리 1 조건에 걸려 버려지므로 따로 인정합니다.
    // 예: 할수 -> 할 수, 것같아 -> 것 같아
    if (corrected.replace(" ", "") == original.replace(" ", "")) return true
    // 한 글자 낱말은 AI가 건드리지 않습니다. (나, 중, 더 같은 정상 단어)
    if (original.length <= 1) return false
    // 자모 편집 거리가 1인 경우만 인정합니다. 받침 하나, 모음 하나 수준의
    // 실수만 자동 교정하고, 다른 낱말로의 치환은 거부합니다.
    return jamoDistance(original, corrected) == 1
}

/**
 * 전체 텍스트 AI 교정 결과가 원문을 크게 벗어나지 않았는지 검사합니다.
 * 모델이 맞춤법 교정 대신 내용을 다시 써 버리는 것을 막습니다.
 */
fun isSafeWholeTextCorrection(original: String, corrected: String): Boolean {
    if (corrected.isBlank()) return false
    if (corrected.any { it == '\n' } && !original.contains('\n')) return false
    val lenLimit = maxOf(6, original.length / 4)
    if (kotlin.math.abs(corrected.length - original.length) > lenLimit) return false
    val distLimit = maxOf(6, original.length / 10)
    // 2000자까지 비교하므로 자모로 풀지 않고 글자 단위로, 한도에서
    // 일찍 끊는 계산을 씁니다. (메모리·시간 모두 작게 유지)
    return levenshteinAtMost(original, corrected, distLimit) <= distLimit
}

/** 거리가 maxDist를 넘으면 곧바로 maxDist + 1을 돌려주는 편집 거리 */
private fun levenshteinAtMost(a: String, b: String, maxDist: Int): Int {
    if (a == b) return 0
    if (kotlin.math.abs(a.length - b.length) > maxDist) return maxDist + 1
    val n = a.length
    val m = b.length
    // 띠(band) 밖 칸을 maxDist + 1로 채워 두지 않으면 이전 행의
    // 옛 값이 남아 거리가 실제보다 작게 나옵니다.
    // 예: "aa"와 "aaaa"의 거리 2가 1로 계산됐습니다.
    var prev = IntArray(m + 1) { maxDist + 1 }
    var cur = IntArray(m + 1) { maxDist + 1 }
    for (j in 0..minOf(m, maxDist)) prev[j] = j
    for (i in 1..n) {
        cur.fill(maxDist + 1)
        if (i <= maxDist) cur[0] = i
        var rowMin = cur[0]
        val from = maxOf(1, i - maxDist)
        val to = minOf(m, i + maxDist)
        for (j in from..to) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            val v = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
            cur[j] = if (v > maxDist + 1) maxDist + 1 else v
            if (cur[j] < rowMin) rowMin = cur[j]
        }
        if (rowMin > maxDist) return maxDist + 1
        val tmp = prev
        prev = cur
        cur = tmp
    }
    return prev[m]
}

fun completions(prefix: String): List<String> {
    // 한 글자만 쳐도 완성 후보를 보여줍니다. 예: 확 -> 확인
    // 완성형은 자동 교체하지 않고 추천 줄에서 골라야 하므로,
    // 제대로 친 한 글자가 바뀌는 일은 없습니다. 사전이
    // 수백 개라 배경 스레드 추천 계산에서 부담이 없습니다.
    //
    // v2.29: 짧은 말부터가 아니라 한국어 빈도 순위(WordFrequency,
    // MIT FrequencyWords 목록)가 높은 말부터 보여줍니다. 예전에는
    // 같은 길이면 Set 순서에 따라 확실·확인 순서가 바뀔 수 있었는데,
    // 이제 '확' -> 확인, '있' -> 있어·있어요처럼 자주 쓰는 말이 먼저 옵니다.
    // 목록에 없는 말은 뒤로 가고, 그 안에서는 길이·글자 순입니다.
    if (prefix.isEmpty()) return emptyList()
    return (koDict + suggestionOnlyWords + OovDictionary.words +
        userDictionary)
        .filter { it.startsWith(prefix) && it != prefix }
        .sortedWith(
            compareBy(
                { WordFrequency.rank(it) },
                { it.length },
                { it }
            )
        )
        .take(4)
}

fun fixAccidentalPunct(text: String): String {
    // 문장 중간에 잘못 찍힌 구두점을 스페이스로 바꿉니다.
    // 구두점 앞의 빈칸은 지우되 구두점 자체는 남깁니다.
    // 예전에는 "안녕 ."가 "안녕 "가 되어 마침표가 사라졌습니다.
    return text.replace(Regex("([가-힣])[.,!?;:]([가-힣])"), "$1 $2")
        .replace(Regex(" ([.,!?;:])"), "$1")
}

// 맞춤법 사전에 오타로 들어 있지만 그 자체로 제대로 된 말이라
// 전체 교정에서 자동으로 바꾸면 안 되는 단어입니다.
// 예: 가구(가구) -> 가고, 네일(손톱) -> 내일
private val protectedValidWords = setOf("가구", "네일", "노아")

/**
 * 전체 텍스트를 기기 안에서만 교정합니다.
 * 줄바꿈·탭과 단어에 붙은 구두점을 그대로 두고 단어만 봅니다.
 * 예전에는 공백으로만 나눠 "때무네."나 줄바꿈 뒤 단어를
 * 사전에서 찾지 못했습니다. 영어 단어는 작은 사전에서
 * 가깝다는 이유만으로 바꾸지 않습니다(fuzzyEnglish = false).
 */
fun correctWholeTextLocal(text: String): String {
    val punctFixed = fixAccidentalPunct(text)
    return Regex("\\S+").replace(punctFixed) { match ->
        val token = match.value
        val lead = token.takeWhile { it in ".,!?;:()[]{}\"'“”‘’" }.length
        val trail = token.takeLastWhile { it in ".,!?;:()[]{}\"'“”‘’" }.length
        if (lead + trail >= token.length) {
            token
        } else {
            val core = token.substring(lead, token.length - trail)
            if (core in protectedValidWords) {
                token
            } else {
                token.substring(0, lead) +
                    correctTokenLocal(core) +
                    token.substring(token.length - trail)
            }
        }
    }
}

/**
 * 전체 교정에서 토큰 하나를 기기 안에서 고칩니다.
 * v2.30: 맞춤법 치환뿐 아니라 스페이스 자리 ㅜ·ㅡ 낱자
 * (예: 폴더에ㅡ있긴 -> 폴더에 있긴)와 구두점 ㅡ 오타
 * (예: 운행시간ㅇ.ㄴ? -> 운행시간은?), 빠진 ㅁ 받침을
 * 같은 규칙으로 고칩니다. 제대로 친 토큰은 그대로 둡니다.
 */
private fun correctTokenLocal(core: String): String {
    if (core.isEmpty()) return core
    val basic = correct(core, fuzzyEnglish = false)
    if (basic != core) return basic
    if (!isWeird(core) && isCommonKnownWord(core)) return core
    if (isWeird(core)) {
        val split = strayJamoSplitCorrection(core)
        if (split != core) return correctSpacedParts(split)
        val punctRepair = weirdPunctVowelRepair(core)
        if (punctRepair != core) return punctRepair
    }
    val merged = mergedSpaceVowelSplitCorrection(core)
    if (merged != core) return correctSpacedParts(merged)
    val presses = HangulComposer.pressesFor(core)
    val mieum = missingMieumBatchimCorrection(core, presses)
    if (mieum != core) return mieum
    val structural = structuralMergedSpaceSplit(core)
    if (structural != core) return correctSpacedParts(structural)
    // v2.31: 일반 오타 엔진으로 단어 하나를 고칩니다.
    // 예: 확인하고ㅡ알려쥬 -> 확인하고 알려줘 (나뉜 뒷말에 엔진 적용)
    generalEngineCorrection(core, presses)?.let { return it }
    return core
}

/** 나뉜 결과의 각 말에도 같은 교정을 다시 적용합니다. */
private fun correctSpacedParts(text: String): String {
    if (!text.contains(' ')) return text
    return text.split(' ').joinToString(" ") { part ->
        if (part.isEmpty() || part in protectedValidWords) part
        else correctTokenLocal(part)
    }
}

private fun composePresses(presses: List<String>): String {
    var result = ""
    for (press in presses) result = HangulComposer.append(result, press)
    return result
}

/**
 * 백스페이스(맨 오른쪽 끝)를 누르려다 근처 모음 키를 잘못
 * 누른 입력을 고칩니다. 백스페이스 근처 모음은 왼쪽 ㅡ,
 * 위 ㅣ, 그 옆 ㅏ·ㅔ, 왼쪽 아래 ㅜ·ㅓ입니다.
 * 예: 확인 뒤 ㅣ가 더 눌리면 확이니, ㅏ가 더 눌리면 확이나,
 * 수정 뒤 ㅡ·ㅣ가 잇달아 눌리면 수저으·수저이,
 * 서버 뒤 ㅓ가 더 눌리면 서벼(ㅓ+ㅓ=ㅕ), 정보 뒤 ㅏ가
 * 더 눌리면 정봐(ㅗ+ㅏ=ㅘ), 키보드 끝 ㅡ 대신 ㅣ를 누르면
 * 키보디가 됩니다. 근처 모음을 빼거나, 두 개를 함께 빼거나,
 * 끝 모음을 ㅡ로 바꿔 보는 조합으로 사전에 있는 말을 찾고,
 * 하나로 좁혀질 때만 바꿉니다.
 * 제대로 친 말은 원래 말이 사전·조사 형태이면 건드리지 않고,
 * 후보도 두 글자 이상 사전 말일 때만 인정합니다. 예:
 * 플레이수는 끝 ㅜ를 빼면 플레이가 되지만, 받침 뒤에 모음이
 * 더 붙은 형태가 아니라 ㅡ를 ㅜ로 잘못 누른 경우라 여기서
 * 빼지 않고 기존 옆 모음 교환이 플레이스로 고칩니다.
 * 수저의처럼 조사 의로 끝나는 말은 수정 뒤 ㅡ·ㅣ가 눌린
 * 경우와 누른 키가 같아, 어간이 사전 말이면 그대로 둡니다.
 * 후보 계산은 누른 키 수의 몇 배 남짓한 사전 조회라
 * 확정 순간에도 키 반응을 늦추지 않습니다.
 */
private fun backspaceVowelCorrection(
    word: String,
    presses: List<String>
): String {
    if (presses.size !in 4..24 || word.length < 2) return word
    if (word.any { it.isDigit() }) return word
    fun recognized(candidate: String): Boolean =
        candidate in koDict ||
            candidate in exactProtectedWords ||
            candidate in wholeOnlyProtectedWords ||
            isSegmentedDictWord(candidate) ||
            isParticleSegmentedWord(candidate) ||
            isOneSyllableParticleForm(candidate) ||
            isNeunjiDeunjiForm(candidate) ||
            isRiEndingForm(candidate)
    // 원래 말이 제대로 친 말이면 근처 모음이 있어도 둡니다.
    if (recognized(word) || isEndingForm(word)) return word
    // 조사 의로 끝나는 말은 어간이 사전 말이면 그대로 둡니다.
    if (word.endsWith("의") &&
        recognized(word.dropLast(1))
    ) {
        return word
    }
    // 백스페이스 근처 모음은 키 좌표에서 직접 계산합니다.
    // ㅡ·ㅣ·ㅏ·ㅓ·ㅔ·ㅐ·ㅗ·ㅜ 와 변형(ㅖ·ㅒ·ㅕ·ㅛ·ㅠ·ㅢ)입니다.
    val nearBackspace = KeyGeometry.nearBackspaceVowels()
    val vowels = setOf("ㅗ", "ㅐ", "ㅔ", "ㅓ", "ㅏ", "ㅣ", "ㅜ", "ㅡ")
    fun candidateOk(
        candidate: String,
        allowEnding: Boolean = false
    ): Boolean {
        if (candidate == word || candidate.length < 2) return false
        if (isWeird(candidate)) return false
        if (recognized(candidate)) return true
        // 맞는처럼 사전에 통째로 없는 -는 형태와 찾아줘처럼
        // -줘로 끝나는 형태도, 끝 모음을 뺀 후보이면
        // 인정합니다. 예: 맞느느 -> 맞는, 찾아줘ㅣㅡ -> 찾아줘
        // 사전 어간+동사 어미 형태도 마찬가지입니다.
        // 예: 오타나며누 -> 오타나면 (면 뒤 ㅜ가 누로 합쳐짐)
        // 단어 중간 모음을 뺀 후보까지 인정하면 값싸다는 ->
        // 값싿는처럼 제대로 친 말이 바뀌므로 중간에서는
        // allowEnding을 켜지 않습니다.
        if (allowEnding && isEndingForm(candidate)) return true
        if (allowEnding &&
            (candidate.endsWith("는") ||
                candidate.endsWith("줘")) &&
            candidate.dropLast(1).isNotEmpty()
        ) {
            return true
        }
        return false
    }
    // 모음을 뺀 후보 자체에 오타가 남아 있으면 한 단계 더
    // 고쳐 봅니다. 예: 하꾜ㅡ에서 ㅡ를 빼면 하꾜인데,
    // 하꾜는 학교로 고쳐지는 말이라 학교를 후보로 씁니다.
    fun resolve(
        candidate: String,
        candidatePresses: List<String>
    ): String? {
        if (candidateOk(candidate, allowEnding = true)) {
            return candidate
        }
        if (candidate == word || isWeird(candidate)) return null
        // 같은 자음을 두 번 누른 기록(하꾜의 ㄱㄱ)이 있을
        // 때만 한 단계 더 고칩니다. 전호 -> 전혀처럼 모음
        // 교환까지 인정하면 제대로 친 전화가 바뀝니다.
        val doubleConsonant = (0 until candidatePresses.size - 1)
            .any { i ->
                candidatePresses[i] == candidatePresses[i + 1] &&
                    candidatePresses[i] !in vowels
            }
        if (!doubleConsonant) return null
        val corrected = correctWithPresses(
            candidate, candidatePresses,
            autoOnly = true, final = true
        )
        // 길이가 늘어나는 교정(찾아주 -> 차이자주)까지
        // 인정하면 제대로 친 찾아줘가 바뀌므로, 같은
        // 길이로 고쳐지는 후보만 씁니다.
        return if (corrected != candidate &&
            corrected.length == candidate.length &&
            candidateOk(corrected, allowEnding = true)
        ) {
            corrected
        } else {
            null
        }
    }
    fun hasBatchim(candidate: String): Boolean {
        val dec = HangulComposer.decompose(candidate.last())
            ?: return false
        return dec.third.isNotEmpty()
    }
    val last = presses.last()
    val secondLast = presses[presses.lastIndex - 1]
    // 1) 끝에 근처 모음이 하나 더 눌린 경우입니다.
    //    받침이 다음 음절 초성으로 풀렸거나(확이니),
    //    앞 모음과 복합모음이 된 경우(서벼·정봐)만 봅니다.
    if (last in nearBackspace) {
        val candidatePresses = presses.dropLast(1)
        val candidate = composePresses(candidatePresses)
        val resolved = resolve(candidate, candidatePresses)
        // 명려어처럼 끝 음절이 ㅇ 초성이고 후보에 그 음절을
        // 붙인 말이 사전에 있으면(명령+어), 모음이 더 눌린
        // 것이 아니라 ㅇ 받침이 빠진 경우라 여기서 빼지
        // 않고 기존 교정이 명령어로 고치게 둡니다.
        val lastDec = HangulComposer.decompose(word.last())
        val ieungEnding = lastDec != null &&
            lastDec.first == "ㅇ" && resolved != null &&
            recognized(resolved + word.last())
        if (resolved != null && !ieungEnding &&
            (secondLast in vowels || hasBatchim(resolved))
        ) {
            return resolved
        }
    }    // 2) 끝에 근처 모음이 두 개 잇달아 눌린 경우입니다.
    //    백스페이스를 누르려다 모음을 누르고, 지우려다
    //    다시 모음을 누른 경우까지 조합해 봅니다.
    //    예: 확이늬(확인+ㅡㅣ) -> 확인, 수저아ㅣ -> 수정
    if (last in nearBackspace && secondLast in vowels) {
        val bothPresses = presses.dropLast(2)
        val both = resolve(
            composePresses(bothPresses), bothPresses
        )
        if (both != null) return both
        val withoutPresses = presses.dropLast(2) + last
        val withoutSecond = resolve(
            composePresses(withoutPresses), withoutPresses
        )
        if (withoutSecond != null &&
            hasBatchim(withoutSecond)
        ) {
            return withoutSecond
        }
    }
    // 3) 단어 중간에 근처 모음이 하나 더 눌린 경우입니다.
    //    받침 뒤 모음이 끼어 다음 음절 초성으로 풀린
    //    자리만 보고, 후보가 하나로 좁혀질 때만 바꿉니다.
    //    예: 확이니수정 -> 확인수정, 연결나이 -> 연결이
    //    낱자가 낀 말(확인ㅡ수정)은 기존 띄어쓰기 교정이
    //    먼저라 여기서 보지 않고, ㅡ·ㅜ는 으로·는 같은
    //    문법 형태의 일부일 수 있어 중간에서는 빼지
    //    않습니다. 예: 자도으로 -> 자동으로 (자동로 아님)
    val middle = mutableSetOf<String>()
    val middleNear = setOf("ㅣ", "ㅏ", "ㅔ", "ㅓ")
    for (i in 1 until presses.lastIndex) {
        if (isWeird(word)) break
        if (presses[i] !in middleNear) continue
        // ㅇ 뒤 모음은 명려어를처럼 ㅇ 받침이 빠진 경우일
        // 수 있어 중간에서는 빼지 않습니다.
        if (presses[i - 1] == "ㅇ") continue
        if (presses[i - 1] in vowels) continue
        if (presses[i + 1] in vowels) continue
        val candidate = composePresses(
            presses.filterIndexed { index, _ -> index != i }
        )
        if (candidateOk(candidate)) middle.add(candidate)
    }
    if (middle.size == 1) return middle.first()
    if (middle.size > 1) return word
    // 4) 끝 모음을 백스페이스 바로 왼쪽 ㅡ 대신 근처
    //    모음으로 누른 경우입니다. 세 글자 이상에서
    //    ㅡ로 바꿨을 때 사전 말이 될 때만 봅니다.
    //    예: 키보디 -> 키보드. 두 글자 말은 정비·서비처럼
    //    제대로 친 말일 수 있어 건드리지 않습니다.
    if (word.length >= 3 && last in nearBackspace &&
        last != "ㅡ"
    ) {
        val candidate = composePresses(
            presses.dropLast(1) + "ㅡ"
        )
        if (candidate != word && candidate in koDict &&
            !isWeird(candidate)
        ) {
            return candidate
        }
    }
    return word
}

/**
 * 손가락이 키 경계에 가깝게 닿아 이웃 키를 잘못 눌렀을 가능성이
 * 있는 입력을 터치 좌표로 고칩니다.
 *
 * touches는 누른 키 안의 터치 위치를 KeyGeometry 8칸 좌표계로 옮긴
 * 값이고 presses(누른 키 기록)와 같은 길이입니다. 입력 중 자동으로
 * 맞춘 자리처럼 좌표가 없는 자리는 null입니다.
 *
 * - 터치 지점에서 KeyGeometry.TOUCH_NEIGHBOR_RADIUS 안쪽에 있는
 *   이웃 낱자 키(자음·모음 모두)를 후보로 봅니다. 키 중심을 눌렀으면
 *   후보가 없어 아무 일도 하지 않습니다.
 * - 한 자리를 이웃 키로 바꿔 조합한 말이 사전·보호 목록·나눠지는 말·
 *   조사 형태·활용형으로 인정되고, 후보가 하나로 좁혀질 때만 바꿉니다.
 *   예: ㅂ 대신 옆 ㅈ을 눌러 '수벙' -> '수정', ㄷ 대신 아래 ㅇ을 눌러
 *   '던결' -> '연결', ㅋ 대신 옆 ㅌ을 눌러 '코큰' -> '토큰',
 *   ㅏ 대신 옆 ㅓ를 눌러 '수장' -> '수정'.
 * - 후보가 둘 이상이면 보수적으로 원래 입력을 둡니다.
 * - 원래 말이 이미 제대로 친 말(보호 목록 포함)이면 건드리지 않습니다.
 */
private fun touchNeighborCorrection(
    word: String,
    presses: List<String>,
    touches: List<Pair<Float, Float>?>?,
    korean: Boolean = true
): String {
    if (touches == null || touches.size != presses.size) return word
    if (word.length < 2 || word.length > 12) return word
    if (presses.size !in 2..24) return word
    if (!korean) {
        // 영문 모드: 터치가 경계에 가까운 자리를 이웃 영문 키로
        // 바꿔 사전 단어가 하나로 좁혀질 때만 바꿉니다.
        if (word.lowercase() in enDict) return word
        val options = HashMap<Int, List<String>>()
        for (i in presses.indices) {
            val touch = touches[i] ?: continue
            val near = KeyGeometry.touchNeighbors(
                presses[i].lowercase(), touch.first, touch.second,
                korean = false
            ).filter { it.length == 1 && it[0] in 'a'..'z' }
            if (near.isNotEmpty()) options[i] = near
        }
        val found = LinkedHashSet<String>()
        for ((i, keys) in options) {
            for (key in keys) {
                val candidate = word.substring(0, i) + key +
                    word.substring(i + 1)
                if (candidate.lowercase() in enDict &&
                    candidate != word
                ) {
                    found.add(candidate)
                }
            }
        }
        return if (found.size == 1) found.first() else word
    }
    if (isWeird(word)) return word
    if (presses.any {
            it.length != 1 || it[0].code !in 0x3131..0x3163
        }
    ) {
        return word
    }
    // 제대로 친 말은 터치가 키 경계에 가까워도 그대로 둡니다.
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords || isSegmentedDictWord(word) ||
        isParticleSegmentedWord(word) || isOneSyllableParticleForm(word) ||
        isNeunjiDeunjiForm(word) || isRiEndingForm(word) ||
        isEndingForm(word)
    ) {
        return word
    }
    fun recognized(candidate: String): Boolean =
        candidate in koDict || candidate in exactProtectedWords ||
            candidate in wholeOnlyProtectedWords ||
            isSegmentedDictWord(candidate) ||
            isParticleSegmentedWord(candidate) ||
            isOneSyllableParticleForm(candidate) ||
            isNeunjiDeunjiForm(candidate) || isRiEndingForm(candidate) ||
            isEndingForm(candidate)
    // 자리마다 터치 지점에서 가까운 이웃 낱자 키 후보를 모읍니다.
    val options = HashMap<Int, List<String>>()
    for (i in presses.indices) {
        val touch = touches[i] ?: continue
        val near = KeyGeometry.touchNeighbors(
            presses[i], touch.first, touch.second, korean = korean
        )
        if (near.isNotEmpty()) options[i] = near
    }
    if (options.isEmpty()) return word
    val positions = options.keys.sorted()
    val found = LinkedHashSet<String>()
    // 1) 한 자리만 이웃 키로 잘못 눌렀다고 보고 바꿔 봅니다.
    for (i in positions) {
        for (key in options.getValue(i)) {
            val candidatePresses = presses.toMutableList()
            candidatePresses[i] = key
            val candidate = composePresses(candidatePresses)
            if (candidate != word && !isWeird(candidate) &&
                recognized(candidate)
            ) {
                found.add(candidate)
            }
        }
    }
    if (found.size == 1) return found.first()
    if (found.size > 1) return word
    // 2) 단서가 둘 이상이면 두 자리를 함께 바꿔 봅니다. 후보가
    //    너무 많아지지 않도록 자리 수는 다섯까지로 좁힙니다.
    if (positions.size in 2..5) {
        for (a in positions.indices) {
            for (b in a + 1 until positions.size) {
                val i = positions[a]
                val j = positions[b]
                for (ki in options.getValue(i)) {
                    for (kj in options.getValue(j)) {
                        val candidatePresses = presses.toMutableList()
                        candidatePresses[i] = ki
                        candidatePresses[j] = kj
                        val candidate = composePresses(candidatePresses)
                        if (candidate != word && !isWeird(candidate) &&
                            recognized(candidate)
                        ) {
                            found.add(candidate)
                        }
                    }
                }
            }
        }
        if (found.size == 1) return found.first()
    }
    return word
}

/**
 * 확정 순간에 터치 기반 이웃 키 교정만 따로 봅니다.
 * 기존 shouldAutoCorrect가 false인 보통 단어라도, 손가락이 키 경계에
 * 걸쳐 이웃 키(자음·모음)를 눌렀고 그 후보가 사전에 있는 말이면
 * 바꿉니다. 터치가 키 중심이거나 제대로 친 말이면 그대로 돌려줍니다.
 */
fun correctTouchOnly(
    word: String,
    presses: List<String>,
    touches: List<Pair<Float, Float>?>?,
    korean: Boolean = true
): String {
    if (CorrectionGuard.isBlocked(word)) return word
    return touchNeighborCorrection(word, presses, touches, korean)
}

/**
 * 누른 키 기록을 근거로 오타를 고칩니다.
 * 옆 키를 잘못 눌렀다고 보고 후보를 만들어, 사전에 있거나
 * 이상한 글자가 사라지는 후보가 있으면 그걸로 바꿉니다.
 */
fun correctWithPresses(
    word: String,
    presses: List<String>,
    autoOnly: Boolean = false,
    // final=true는 스페이스·엔터·커서 이동으로 단어를 확정하는
    // 순간입니다. 입력 중(final=false)에는 다음 모음이 붙을 수
    // 있어 끝 낱자를 건드리지 않습니다.
    final: Boolean = false,
    // 누른 키마다의 터치 좌표(KeyGeometry 8칸 좌표계)입니다.
    // pressHistory와 같은 길이이고, 좌표가 없는 자리는 null입니다.
    // null이면(좌표 없이 부른 기존 호출) 터치 기반 교정은 건너뜁니다.
    touches: List<Pair<Float, Float>?>? = null,
    korean: Boolean = true
): String {
    // 교정 직후 백스페이스·되돌리기로 거부한 단어는 다시
    // 자동 교정하지 않습니다. 추천 줄에서도 원래 말만 둡니다.
    if (CorrectionGuard.isBlocked(word)) return word
    // v2.31: 사전·빈도 목록에 이미 있는 흔한 정상어는 어떤 경로로도
    // 바꾸지 않습니다. v2.30에서 낱말별 보호 목록으로 막았던 과교정을
    // 일반 규칙(사전+WordFrequency+형태 규칙)으로 막습니다.
    if (korean && !isWeird(word) && isCommonKnownWord(word)) return word
    if (!korean) {
        // 영문 모드에서는 한글 자모 규칙을 타지 않습니다.
        // 추천 줄에서는 영타 변환 후보를 1순위로, 그다음
        // 영문 맞춤법 후보를 보여줍니다. 자동 교체는 터치
        // 경계 단서가 있을 때만 합니다.
        if (!autoOnly) {
            layoutSuggestion(word)?.let { return it }
            val basic = correct(word)
            if (basic != word) return basic
            // v2.31: QWERTY 인접 키 거리 + 영어 빈도 목록으로 영문 오타를
            // 추천합니다. 예: githib -> github, dowbload -> download
            englishNeighborSuggestion(word)?.let { return it }
        }
        // 자동 경로에서도 유일하게 좁혀지는 영문 오타만 보수적으로 고칩니다.
        // 예: cfv -> cgv
        englishNeighborSuggestion(word)?.let { return it }
        if (touches != null) {
            return touchNeighborCorrection(
                word, presses, touches, korean = false
            )
        }
        return word
    }
    // autoOnly(묻지 않고 고치는 경로)에서는 맞춤법 사전 교정을
    // 적용하지 않습니다. 맞춤법은 추천 줄에서 골라야 바뀝니다.
    // 예전에는 쌍자음 기록만 있어도 "때무네"가 "때문에"로
    // 자동 교체됐습니다.
    // 확정 순간에 앞뒤로 ㅋㅋ·ㅎㅎ가 붙은 말은 웃음 표현이라
    // 낱자를 떼어 내지 않습니다. 예: 클라ㅋㅋ, 수정ㅋㅋ,
    // ㅋㅋ클라가 클라·수정으로 바뀌던 것을 막습니다.
    // 첫 ㅋ가 받침으로 합쳐져 글자만으로는 알 수 없어
    // 누른 키 기록으로 봅니다.
    if (autoOnly && final && presses.size >= 2) {
        val laughter = setOf("ㅋ", "ㅎ")
        val head = presses[0] == presses[1] && presses[0] in laughter
        val tail = presses[presses.lastIndex] ==
            presses[presses.lastIndex - 1] &&
            presses[presses.lastIndex] in laughter
        if (head || tail) return word
    }
    // 자동 교정에서는 실제 터치 단서(키 경계에 걸친 탭)를
    // 백스페이스 근처 모음 추정보다 먼저 봅니다. 손가락이
    // 어디 닿았는지가 더 직접적인 증거이기 때문입니다.
    if (autoOnly && touches != null) {
        val touchFixed = touchNeighborCorrection(
            word, presses, touches, korean = true
        )
        if (touchFixed != word) return touchFixed
    }
    // 받침 뒤에는 로가 아니라 으로가 붙습니다. 예: 그런식로 -> 그런식으로
    if (autoOnly && final && word.length >= 3) {
        val particleFixed = particleAllomorphCorrection(word)
        if (particleFixed != word) return particleFixed
    }
    // 흔한 형태·구간으로 정확히 나눠지는 말은 제대로 친 말입니다.
    if (autoOnly && final && word in commonForms &&
        word != "할수"
    ) {
        return word
    }
    // 길게 붙여 친 말은 기존 후보 탐색이 마감 시간을 다 쓰기
    // 전에 구간 교정으로 먼저 봅니다. 구간 비용 0인 제대로
    // 친 말은 안에서 그대로 돌아갑니다.
    if (autoOnly && final && isWeird(word) &&
        word.count { it in setOf('ㅜ', 'ㅡ', 'ㅠ', 'ㅢ') } == 1
    ) {
        val straySplit = strayJamoSplitCorrection(word)
        if (straySplit != word && !isWeird(straySplit)) {
            return correctSpacedParts(straySplit)
        }
    }
    if (autoOnly && final && word.length in 7..10 &&
        word.count { it in setOf('ㅜ', 'ㅡ', 'ㅠ', 'ㅢ') } != 1
    ) {
        var segmentedLong = segmentedLongCorrection(
            word, System.currentTimeMillis() + 40
        )
        if (segmentedLong == word) {
            // 마감에 걸려 포기한 경우 구간 캐시가 일부 채워져
            // 두 번째 시도는 빠릅니다.
            segmentedLong = segmentedLongCorrection(
                word, System.currentTimeMillis() + 40
            )
        }
        if (segmentedLong != word) return segmentedLong
    }
    // 확정 순간에만, 백스페이스를 누르려다 근처 모음을
    // 잘못 눌린 경우를 봅니다.
    // 예: 확이니 -> 확인 (기존 교정은 확인의로 바꿨습니다),
    // 서벼 -> 서버, 확이늬 -> 확인. 제대로 친 말은
    // backspaceVowelCorrection 안에서 보호합니다.
    if (autoOnly && final) {
        val backspaceVowel = backspaceVowelCorrection(word, presses)
        if (backspaceVowel != word) return backspaceVowel
    }
    if (!autoOnly) {
        // 영타↔한타 변환 후보는 추천 줄 1순위입니다.
        layoutSuggestion(word)?.let { return it }
        val basic = correct(word)
        if (basic != word) return basic
        // 추천 줄 후보입니다. ㅇ 받침이 빠진 말은 확정 때와
        // 같은 후보를 보여주고(명려어 -> 명령어), ㄹ 받침
        // 어간 뒤 리는 활용형일 수 있어 자동 교체하지 않고
        // 어간을 후보로만 보여줍니다(만들리 -> 만들).
        // 원래 말이 추천 줄 첫 후보로 함께 나오므로, 제대로
        // 친 활용형이면 그대로 고르면 됩니다.
        // 낱자가 섞인 말은 키 하나를 빼거나 옆 키로 바꿔
        // 추천 전용 말이 되면 그 후보를 먼저 보여줍니다.
        // 예: 무로ㅓ -> 무료 (백스페이스 근처 모음 후보로는
        // 물서가 나왔습니다)
        val straySuggestion =
            suggestionStrayCorrection(word, presses)
        if (straySuggestion != word) return straySuggestion
        // 확정 순간 자동 교정과 같은 낱자 띄어쓰기·끝 낱자
        // 떼어 내기 후보를 추천 줄에도 먼저 보여줍니다.
        // 예: 어떻게ㅡ적용하먼 -> 어떻게 적용하면,
        // 이거ㅜ -> 이거. 먼저 보지 않으면 뒤쪽 후보 계산이
        // 어떻겧적용하먼·익수 같은 엉뚱한 후보를 냅니다.
        // v2.30: 추천 줄에서도 스페이스 오타·구두점 오타를 보여줍니다.
        // 입력 중(final=false)에도 이미 지나간 자리의 낱자는 다음 키와
        // 합쳐지지 않으므로 나눠도 안전합니다.
        if (isWeird(word)) {
            val split = strayJamoSplitCorrection(word)
            if (split != word) return split
            val punctRepair = weirdPunctVowelRepair(word)
            if (punctRepair != word) return punctRepair
        }
        if (final && isWeird(word)) {
            val trimmed = trailingJamoTrimmed(normalizeJamo(word))
            if (trimmed != null &&
                (trimmed in koDict ||
                    trimmed in exactProtectedWords ||
                    trimmed in wholeOnlyProtectedWords ||
                    isSegmentedDictWord(trimmed) ||
                    isParticleSegmentedWord(trimmed) ||
                    isOneSyllableParticleForm(trimmed) ||
                    isEndingForm(trimmed))
            ) {
                return trimmed
            }
        }
        // 백스페이스 근처 모음이 더 눌린 후보도 추천 줄에
        // 보여줍니다. 예: 확이니 -> 확인
        val backspaceVowel = backspaceVowelCorrection(word, presses)
        if (backspaceVowel != word) return backspaceVowel
        val missingIeung = missingIeungBatchimCorrection(word, presses)
        if (missingIeung != word) return missingIeung
        // 확정 때와 같은 후보를 추천 줄에도 보여줍니다.
        // 예: 내여기을 -> 내역을, 확인이하는 -> 확인하는,
        // ㄴ지 -> 인지. 원래 말이 추천 줄 첫 후보로 함께
        // 나오므로 제대로 친 말이면 그대로 고르면 됩니다.
        val extraVowel = extraVowelBeforeParticleCorrection(
            word, presses
        )
        if (extraVowel != word) return extraVowel
        val extraIeung = extraIeungSyllableCorrection(word)
        if (extraIeung != word) return extraIeung
        val strayInitial = strayInitialBatchimCorrection(word)
        if (strayInitial != word) return strayInitial
        // 맞춤법성 한 키 교환은 자동 교체하지 않고 추천
        // 줄 후보로만 보여줍니다. 예: 면서점 -> 면세점
        // 원래 말이 추천 줄 첫 후보로 함께 나오므로
        // 제대로 친 말이면 그대로 고르면 됩니다.
        val suggestion = suggestionOnePressSubstitutionCorrection(
            word, presses
        )
        if (suggestion != word) return suggestion
        // 첫 음절에서 옆 키를 두 번 잘못 누른 후보도 추천
        // 줄에만 보여줍니다. 예: 앇는거야 -> 있는거야
        val firstSyllable =
            suggestionFirstSyllableTwoAdjacentCorrection(
                word, presses
            )
        if (firstSyllable != word) return firstSyllable
        // 터치 단서는 추천 줄에서는 기존 후보를 가리지 않게
        // 뒤에서 봅니다. (자동 교정에서는 먼저 봅니다)
        if (touches != null) {
            val touchFixed = touchNeighborCorrection(
                word, presses, touches, korean = true
            )
            if (touchFixed != word) return touchFixed
        }
        // OOV 근사 검색 후보도 추천 줄에만 보여줍니다.
        // v2.30: 사전에 없는 말도 띄어 쓰는 후보와 빠진 ㅁ 받침 후보를
        // 먼저 보여줍니다. 예: 좀저누백석 -> 좀전 백석, 거색해서 -> 검색해서
        val mergedSuggestion = mergedSpaceVowelSplitCorrection(word)
        if (mergedSuggestion != word) return mergedSuggestion
        val mieumSuggestion = missingMieumBatchimCorrection(word, presses)
        if (mieumSuggestion != word) return mieumSuggestion
        oovSuggestion(word, presses, touches)?.let { return it }
        riStem(word)?.let { return it }
        val structuralSuggestion = structuralMergedSpaceSplit(word)
        if (structuralSuggestion != word) {
            // 일반 교정으로 고칠 수 있는 말이면 그쪽을 먼저 보여줍니다.
            // 예: 아려주거나 -> 알려주거나 (아렺 거나가 아니라)
            val generalSuggestion = generalFinalCorrection(
                word, presses, System.currentTimeMillis() + 15
            )
            return if (generalSuggestion != word) {
                generalSuggestion
            } else {
                structuralSuggestion
            }
        }
        // v2.31: 일반 오타 엔진 후보입니다. 예: 오라간 -> 올라간,
        // 소푼 -> 소품, 채소화면 -> 최소화면, 커뉴니티 -> 커뮤니티
        generalEngineSuggestion(word, presses)?.let { return it }
    } else if (isWeird(word)) {
        // 확정 순간에만, 낱자 하나가 두 말 사이에 낀 경우를
        // 낱자 다시 합치기보다 먼저 봅니다. 예: 확인ㅡ수정
        // 합치기부터 하면 받침 ㄴ 뒤 ㅡ가 느로 합쳐져
        // 확이느수정이 되고, 나한테ㅡ들릴랑말랑처럼 앞말이
        // 사전 말이면 낱자를 스페이스로 바꾸는 편이 맞습니다.
        // 조건은 strayJamoSplitCorrection에 좁혀 뒀습니다.
        if (final) {
            val split = strayJamoSplitCorrection(word)
            if (split != word) return correctSpacedParts(split)
        }
        val normalized = normalizeJamo(word)
        if (normalized != word && !isWeird(normalized)) return normalized
        // 조합 안 된 자모가 섞인 단어는 이미 깨진 입력이라,
        // 사전 교정도 묻지 않고 적용합니다.
        // 예: 벼루ㅗ -> 별로, 엊ㄱ나 -> 없나, 마치머ㅛ -> 마침표
        // 자모가 없는 맞춤법 오타(때무네 등)는 여기에 걸리지 않아
        // 추천 줄에서 골라야만 바뀝니다.
        koReplacementMap[word]?.let { right ->
            if (!isWeird(right)) return right
        }
        // v2.30: ㅡ 키 대신 옆 구두점 "."가 찍힌 입력을 ㅡ로 되돌립니다.
        // 예: 운행시간ㅇ.ㄴ? -> 운행시간은? (ㅌ.ㄱ -> 특가는 위 치환)
        if (final) {
            val punctRepair = weirdPunctVowelRepair(word)
            if (punctRepair != word) return punctRepair
        }
        // 확정 순간에만, 맨 앞 낱자 자음이 앞 음절 받침으로
        // 남고 그 앞 음절이 통째로 빠진 경우를 봅니다.
        // 예: 몇명 ㄴ지 -> 몇명 인지 (인지의 ㅇㅣ가 빠짐)
        // 조건은 strayInitialBatchimCorrection에 좁혀 뒀습니다.
        if (final) {
            val strayInitial = strayInitialBatchimCorrection(word)
            if (strayInitial != word) return strayInitial
        }
        // 낱자 하나가 두 말 사이에 낀 경우는 위에서
        // 낱자 다시 합치기보다 먼저 봤습니다.
        // 확정 순간에만, 첫 음절 모음이 빠진 입력을 낱자
        // 떼어 내기·키 빼기보다 먼저 봅니다. 예: ㅋ보드에서
        // 키 하나를 빼면 코드가 사전 단어라 먼저 돌아가
        // 키보드로 고치지 못했고, ㅇㄴ됨은 앞 낱자를 떼어
        // 내면 됨만 남아 안됨으로 고치지 못했습니다.
        // 끼워 넣은 후보가 사전에 통째로 있을 때만 먼저
        // 씁니다. 나눠지는 후보(ㄱ클라 -> 거클라)까지 먼저
        // 쓰면 앞 낱자를 떼어 내는 기존 교정(ㄱ클라 -> 클라)이
        // 깨집니다. 후보 수는 자리 수의 열여섯 배 남짓이라
        // 확정 순간에도 키 반응을 늦추지 않습니다.
        if (final && presses.size in 2..24) {
            val inserted = singleVowelInsertCorrection(word, presses)
            if (inserted != word &&
                (inserted in koDict ||
                    inserted in wholeOnlyProtectedWords)
            ) {
                return inserted
            }
        }
        // 확정 순간에만, 합쳐지지 못하고 끝에 홀로 남은 낱자
        // 하나를 떼어 냅니다. 예: 연결ㅇ -> 연결
        // 입력 중에는 연결ㅇ 뒤에 ㅣ가 붙어 연결이가 될 수 있어
        // 건드리지 않고, ㅋㅋ 같은 낱자만 있는 입력도 그대로 둡니다.
        // 다만 떼어 낸 말이 사전에 없을 때 먼저 잘라 버리면
        // 슺ㅇ -> 슺, 숮ㅇ -> 숮처럼 돼서 수정 같은 일반 교정
        // 후보까지 도달하지 못합니다. 사전에 있는 말일 때만
        // 바로 자르고, 아니면 자르기를 일반 교정 뒤로 미룹니다.
        if (final) {
            val trimmed = trailingJamoTrimmed(normalized)
            if (trimmed != null &&
                (trimmed in koDict || isSegmentedDictWord(trimmed) ||
                    isParticleSegmentedWord(trimmed) ||
                    isEndingForm(trimmed))
            ) {
                return trimmed
            }
            // 앞뒤에 낱자가 붙어 남은 경우입니다.
            // 예: ㅇ아니ㅇㄴ -> 아니. 떼어 낸 가운데 말이
            // 사전에 있을 때만 바로 자르고, 아니면 일반
            // 교정으로 넘깁니다.
            val core = strayJamoTrimmed(word)
            if (core != null &&
                (core in koDict || isSegmentedDictWord(core) ||
                    isParticleSegmentedWord(core) ||
                    isEndingForm(core))
            ) {
                return core
            }
        }
        // 하드코딩 사전에 없는 비슷한 오타도 같은 방식으로 고칩니다.
        // 깨진 입력에서 키 하나를 빼거나 옆 키로 바꿔 사전 단어가
        // 되면 그 후보를 씁니다. 제대로 친 단어는 이 경로에 오지
        // 않으므로 이상하게 바뀔 일이 없습니다.
        // 띄어쓰기 없이 길게 친 말은 후보 계산이 키 수의 제곱으로
        // 늘어나 키 눌림을 늦춥니다. 긴 입력은 그대로 둡니다.
        if (presses.size in 2..24) {
            for (i in presses.indices) {
                // 입력 중에는 끝 낱자를 빼거나 바꾸지 않습니다.
                // 연결ㅇ 뒤에 ㅣ가 붙어 연결이가 될 수 있습니다.
                if (!final && i == presses.lastIndex) continue
                val removed = presses.toMutableList().apply { removeAt(i) }
                val candidate = composePresses(removed)
                if (candidate != word &&
                    (candidate in koDict ||
                        candidate in suggestionOnlyWords) &&
                    !isWeird(candidate)
                ) {
                    return candidate
                }
            }
            for (i in presses.indices) {
                if (!final && i == presses.lastIndex) continue
                val pos = keyPositions[presses[i]] ?: continue
                for ((key, other) in keyPositions) {
                    if (key == presses[i]) continue
                    if (kotlin.math.abs(pos.first - other.first) > 1 ||
                        kotlin.math.abs(pos.second - other.second) > 1.5
                    ) continue
                    val swapped = presses.toMutableList()
                    swapped[i] = key
                    val candidate = composePresses(swapped)
                    if (candidate != word &&
                        (candidate in koDict ||
                            candidate in suggestionOnlyWords) &&
                        !isWeird(candidate)
                    ) {
                        return candidate
                    }
                }
            }
        }
    }
    // 의존명사 수 띄어쓰기는 맞춤법이 아니라 띄어쓰기라
    // 확정 순간에 자동으로 고칩니다. 예: 있을수 -> 있을 수
    // 있을+수로 나눠져 아래 보호 검사에 걸리기 전에 봅니다.
    // 실수·필수·선수처럼 수가 명사의 일부인 말은 목록에
    // 없어 건드리지 않습니다.
    if (autoOnly && final) {
        koReplacementMap[word]?.let { right ->
            if (right.endsWith(" 수")) return right
        }
    }
    // 확정 순간에만, 조사 앞에 여분 음절이 하나 낀 경우를
    // 아래 붙여 친 말 보호보다 먼저 봅니다.
    // 예: 연결나이 -> 연결이 (연결+나이로 나눠져 보호에
    // 걸리지만, 나이가 아니라 조사를 치려다 옆 키가
    // 더 눌린 것으로 봅니다). 조건은
    // extraSyllableBeforeParticleCorrection에 좁혀 뒀습니다.
    if (autoOnly && final) {
        val extra = extraSyllableBeforeParticleCorrection(word)
        if (extra != word) return extra
    }
    // 확정 순간에만, 붙여 친 두 단어로 나눠지는 말의 마지막
    // 음절 모음을 옆 키로 잘못 누른 경우를 아래 보호보다
    // 먼저 봅니다. 예: 플레이수 -> 플레이스 (플레이+수로
    // 나눠져 보호에 걸리지만, 마지막 ㅜ를 ㅡ로 바꾸면 사전
    // 단어 플레이스가 됩니다). 조건은
    // segmentedFinalVowelSwapCorrection에 좁혀 뒀습니다.
    if (autoOnly && final) {
        val segmentedSwap = segmentedFinalVowelSwapCorrection(word)
        if (segmentedSwap != word) return segmentedSwap
    }
    // 확정 순간에만, 한 글자+사전 말로 나눠지는 말의 모음
    // 하나를 옆 모음으로 잘못 누른 경우를 아래 보호보다
    // 먼저 봅니다. 예: 거것도 -> 그것도, 거게다가 -> 거기다가
    // 조건은 segmentedAnyVowelSwapCorrection에 좁혀 뒀습니다.
    if (autoOnly && final) {
        val segmentedAny = segmentedAnyVowelSwapCorrection(word)
        if (segmentedAny != word) return segmentedAny
    }
    // 확정 순간에만, 붙여 친 두 단어로 나눠지는 말의
    // 받침 하나를 옆 자음 키로 잘못 누른 경우를 아래
    // 보호보다 먼저 봅니다. 예: 들리늦게 -> 들리는게
    // (들리+늦게로 나눠져 보호에 걸리지만, 늦의 받침
    // ㅈ 대신 위아래로 붙은 ㄴ을 누르면 들리는게가
    // 됩니다). 조건은
    // segmentedJongseongAdjacentCorrection에 좁혀
    // 뒀습니다.
    if (autoOnly && final) {
        val segmentedJongseong =
            segmentedJongseongAdjacentCorrection(word)
        if (segmentedJongseong != word) return segmentedJongseong
    }
    // 확정 순간에만, 조사 앞 어간에 모음 키가 하나 더
    // 눌려 받침이 다음 음절 초성으로 풀린 경우와, 이
    // 음절이 하나 더 낀 경우를 아래 보호보다 먼저 봅니다.
    // 예: 내여기을 -> 내역을 (내+여기+을로 나눠져 보호에
    // 걸리지만 ㅣ를 빼면 내역+을이 됩니다),
    // 확인이하는 -> 확인하는 (확인+이하+는으로 나눠져
    // 보호에 걸리지만 이를 빼면 사전 말이 됩니다).
    // 조건은 각 함수에 좁혀 뒀습니다.
    if (autoOnly && final) {
        val extraVowel = extraVowelBeforeParticleCorrection(
            word, presses
        )
        if (extraVowel != word) return extraVowel
        val extraIeung = extraIeungSyllableCorrection(word)
        if (extraIeung != word) return extraIeung
    }
    // 사전 단어, 사전 단어 두 개를 붙여 친 말(수정확인),
    // 사전 단어+조사(여행은)는 제대로 친 말로 보고 그대로 둡니다.
    if (presses.size < 2 || word in koDict ||
        word in exactProtectedWords ||
        word in wholeOnlyProtectedWords ||
        isSegmentedDictWord(word) || isParticleSegmentedWord(word) ||
        isOneSyllableParticleForm(word) ||
        isNeunjiDeunjiForm(word) || isRiEndingForm(word) ||
        isEndingForm(word) || isSuggestionRecognized(word) ||
        isWholeOnlyParticleForm(word)
    ) {
        return word
    }
    // 긴 입력은 교정 후보 계산 자체를 건너뜁니다. 후보 루프가
    // 키 수의 제곱으로 늘어나면 확정 순간이 늦어집니다.
    if (presses.size > 24) return word
    val wordWeird = isWeird(word)
    var best: String? = null
    var bestScore = -1
    // 같은 자음을 두 번 누른 기록은 쌍자음으로 합쳐 후보로 봅니다.
    // 예: 오탇대 (ㄷㄷ 기록) -> 오타때
    val doubleMap = mapOf(
        "ㄱ" to "ㄲ", "ㄷ" to "ㄸ", "ㅂ" to "ㅃ", "ㅅ" to "ㅆ", "ㅈ" to "ㅉ"
    )
    for (i in 0 until presses.size - 1) {
        if (presses[i] == presses[i + 1] && doubleMap.containsKey(presses[i])) {
            val collapsed = presses.toMutableList()
            collapsed[i] = doubleMap.getValue(presses[i])
            collapsed.removeAt(i + 1)
            val candidate = composePresses(collapsed)
            if (candidate != word && !isWeird(candidate)) {
                var score = 6
                if (candidate in koDict) score += 30
                if (score > bestScore) {
                    bestScore = score
                    best = candidate
                }
            }
        }
    }
    // 옆 키 후보는 맞춤법 교정에 가까우므로, 자동 경로에서는
    // 단자모처럼 이상한 글자가 사라지는 경우에만 씁니다.
    if (autoOnly) {
        // 확정 교정 전체가 40ms를 넘지 않게 마감 시간을 하나로
        // 공유합니다. 예전에는 옆 모음 교환 후보마다 일반 교정이
        // 새 40ms를 받아, 후보가 많으면 스페이스 한 번에 수백 ms가
        // 걸릴 수 있었습니다.
        val deadline = System.currentTimeMillis() + 40
        if (best != null && best in koDict) return best
        // 확정 순간에만, 키 하나만 옆 키로 잘못 누른 경우를
        // 옆 모음 교환보다 먼저 봅니다. 옆 모음 교환은 ㅡ를
        // ㅗ로 바꾸는 것처럼 붙어 있지 않은 키까지 봐서,
        // 있었으년에서 있었오면(있었+오면) 같은 엉뚱한 후보를
        // 먼저 잡을 수 있습니다. 실제로 붙은 키 하나만 바꾼
        // 후보가 하나로 좁혀질 때만 씁니다.
        // 예: 녕령어 -> 명령어, 난들려고 -> 만들려고,
        // 있었으년 -> 있었으면. 검사는 키 수의 여덟 배 남짓
        // 사전 조회라 키 반응을 늦추지 않습니다.
        if (final) {
            val adjacent = adjacentPressSwapCorrection(word, presses)
            if (adjacent != word) return adjacent
        }
        // 확정 순간에만, ㅇ 받침 뒤 ㅇ 초성이 이어져 ㅇ 키가
        // 두 번 눌려야 하는 자리에서 한 번만 눌린 경우를
        // 키 빼기 교정보다 먼저 봅니다. 예: 명려어 -> 명령어
        // 키 빼기를 먼저 보면 어의 ㅓ를 빼 명령이 돼 뒷말이
        // 사라집니다. 조건은 missingIeungBatchimCorrection에
        // 좁혀 뒀습니다.
        if (final) {
            val missingIeung = missingIeungBatchimCorrection(word, presses)
            if (missingIeung != word) return missingIeung
        }
        // 확정 순간에만, 두 글자 말에서 ㅏ 대신 옆 키 ㅣ를
        // 눌러야 했던 경우를 봅니다. 예: 확안 -> 확인
        // ㅏ↔ㅣ를 두 글자 말 전체에 허용하면 거가(거+가)가
        // 거기가 되므로, 조건은 adjacentAtoICorrection에
        // 좁혀 뒀습니다.
        if (final) {
            val adjacentA = adjacentAtoICorrection(word, presses)
            if (adjacentA != word) return adjacentA
        }
        // 확정 순간에만, ㄴ 받침이 밀려 이누·이느가 된
        // 경우와 자음 키 하나를 두 칸 옆 키로 잘못 누른
        // 경우를 옆 모음 교환보다 먼저 봅니다. 옆 모음
        // 교환·키 빼기 조합이 먼저 보면 가겨오면이
        // 그거오면(그거+오면)처럼 엉뚱하게 바뀝니다.
        // 예: 오라이누 -> 온라인, 가겨오면 -> 가져오면
        // 조건은 각 함수에 좁혀 뒀습니다.
        if (final) {
            val displaced =
                displacedNieunBatchimCorrection(word, presses)
            if (displaced != word) return displaced
            val substituted =
                onePressSubstitutionDictCorrection(word, presses)
            if (substituted != word) return substituted
            // 는의 ㄴ이 앞 음절 받침으로 밀리고 ㅡ가 뒤에
            // 더 눌린 경우도 옆 모음 교환보다 먼저 봅니다.
            // 예: 나온느느것도 -> 나오는것도
            val displacedNeun =
                displacedNeunCorrection(word, presses)
            if (displacedNeun != word) return displacedNeun
        }
        // ㅔ와 ㅣ는 위아래로, ㅡ와 ㅜ는 좌우로 붙어 있어 자주
        // 헷갈립니다. 이 두 쌍만 자동 경로에서 허용하되, 바꾼
        // 단어가 사전에 있을 때만 적용합니다.
        // 예: 이지 -> 이제, 스정 -> 수정, 키보두 -> 키보드
        // 원래 단어가 사전에 있으면 위에서 이미 돌아가므로,
        // 제대로 친 사전 단어는 이 교환에 걸리지 않습니다.
        // ㅗ와 ㅡ는 같은 열, ㅏ와 ㅡ는 대각선으로 붙어 있어
        // 헷갈립니다. 예: 토콘을 -> 토큰을, 하즈고 -> 하자고
        val adjacentVowelSwap = mapOf(
            // ㅐ와 ㅔ는 나란히 붙은 키라 헷갈립니다.
            // 예: 노레 -> 노래. 바꾼 단어가 사전에 있을 때만
            // 적용하고, 근대·네일처럼 제대로 된 말은 사전에
            // 넣어 보호합니다.
            "ㅔ" to listOf("ㅣ", "ㅐ"), "ㅣ" to listOf("ㅔ", "ㅏ"),
            "ㅐ" to listOf("ㅔ"),
            "ㅡ" to listOf("ㅜ", "ㅏ", "ㅗ"), "ㅜ" to listOf("ㅡ", "ㅗ"),
            // ㅏ와 ㅣ도 나란히 붙은 키입니다. 예: 시안성 -> 시인성
            // 두 글자 말은 narrowVowelSwap에 없어 제외됩니다.
            "ㅏ" to listOf("ㅓ", "ㅡ", "ㅣ"), "ㅓ" to listOf("ㅏ"),
            // ㅗ와 ㅜ도 대각선으로 붙어 있어 헷갈립니다.
            // 예: 해졸래 -> 해줄래
            "ㅗ" to listOf("ㅡ", "ㅜ")
        )
        // 붙여 친 두 단어에 오타가 하나씩 있는 경우의 후보입니다.
        // 예: 스정학인 -> (ㅡ를 ㅜ로) 수정학인 -> (ㅗ 끼워 넣기) 수정확인
        // 후보마다 일반 교정을 바로 돌리면 앞 후보가 40ms를 다
        // 써서 정답 후보까지 도달하지 못합니다. 사전 단어와 겹치는
        // 부분이 긴 후보부터 봅니다(수정학인은 수정이 사전에 있음).
        // 두 글자 말은 원래 좁힌 쌍(ㅔ↔ㅣ, ㅡ↔ㅜ)만 자동
        // 교환합니다. ㅏ↔ㅓ까지 허용하면 제대로 친 수장이
        // 수정으로 바뀝니다. 넓힌 쌍은 세 글자 이상에서만 봅니다.
        val narrowVowelSwap = setOf(
            "ㅔ" to "ㅣ", "ㅣ" to "ㅔ", "ㅡ" to "ㅜ", "ㅜ" to "ㅡ",
            "ㅔ" to "ㅐ", "ㅐ" to "ㅔ"
        )
        val chainedCandidates =
            mutableListOf<Triple<Int, String, List<String>>>()
        for (i in presses.indices) {
          for (swap in adjacentVowelSwap[presses[i]].orEmpty()) {
            if (word.length < 3 &&
                (presses[i] to swap) !in narrowVowelSwap
            ) continue
            val candidatePresses = presses.toMutableList()
            candidatePresses[i] = swap
            val candidate = composePresses(candidatePresses)
            if (candidate == word || isWeird(candidate)) continue
            if (candidate in koDict ||
                candidate in exactProtectedWords ||
                candidate in wholeOnlyProtectedWords ||
                isSegmentedDictWord(candidate) ||
                isParticleSegmentedWord(candidate) ||
                isCompoundEndingCandidate(candidate)
            ) {
                return candidate
            }
            if (final && word.length >= 4) {
                var score = 0
                val particleSuffixes = setOf(
                    "에서", "으로", "에게", "한테", "부터", "까지",
                    "처럼", "보다", "은", "는", "이", "가", "을",
                    "를", "의", "도", "에", "만", "로", "와", "과", "랑"
                )
                for (len in 2 until candidate.length) {
                    if (candidate.substring(0, len) in koDict) {
                        score = maxOf(score, len)
                    }
                    val suffix = candidate.substring(candidate.length - len)
                    if (suffix in koDict && suffix !in particleSuffixes) {
                        score = maxOf(score, len)
                    }
                }
                // 사전 단어와 겹치는 부분이 없는 후보는 일반 교정이
                // 직접 보는 편이 낫습니다. 그런 후보까지 chained로
                // 돌리면 40ms를 다 써서 정작 일반 교정이 굶습니다.
                // 예: 자도으로 -> 자동으로
                if (score >= 2) {
                    chainedCandidates.add(
                        Triple(score, candidate, candidatePresses.toList())
                    )
                }
            }
          }
        }
        // 짧은 말은 옆 모음을 두 번 헷갈릴 수 있습니다.
        // 예: 그븐 -> 구분 (ㅡ를 ㅜ로 두 번). 후보가 하나로
        // 좁혀질 때만 바꾸고, 긴 말은 후보가 많아져 보지 않습니다.
        if (word.length <= 3) {
            val twoSwapFound = mutableSetOf<String>()
            for (i in presses.indices) {
                for (swapI in adjacentVowelSwap[presses[i]].orEmpty()) {
                    if (word.length < 3 &&
                        (presses[i] to swapI) !in narrowVowelSwap
                    ) continue
                    for (j in i + 1 until presses.size) {
                        for (swapJ in adjacentVowelSwap[presses[j]].orEmpty()) {
                            if (word.length < 3 &&
                                (presses[j] to swapJ) !in narrowVowelSwap
                            ) continue
                            val candidatePresses = presses.toMutableList()
                            candidatePresses[i] = swapI
                            candidatePresses[j] = swapJ
                            val candidate = composePresses(candidatePresses)
                            if (candidate != word && !isWeird(candidate) &&
                                (candidate in koDict ||
                                    candidate in exactProtectedWords ||
                                    candidate in wholeOnlyProtectedWords ||
                                    isSegmentedDictWord(candidate) ||
                                    isParticleSegmentedWord(candidate) ||
                                    isCompoundEndingCandidate(candidate))
                            ) {
                                twoSwapFound.add(candidate)
                            }
                        }
                    }
                }
            }
            if (twoSwapFound.size == 1) return twoSwapFound.first()
        }
        // 확정 순간에만, 두 글자 ~줘 말의 첫 키를 옆 키로
        // 잘못 누른 경우를 봅니다. 예: 래줘 -> 해줘
        // 첫 키 교환을 두 글자 말 전체에 허용하면 고리 ->
        // 소리처럼 제대로 친 말이 바뀌므로, 사전에 있는
        // ~줘 후보가 하나로 좁혀질 때만 바꿉니다. 가줘·
        // 사줘·봐줘·내줘처럼 제대로 친 말은 옆 키 후보가
        // 사전에 없어 그대로 둡니다. 세 글자 이상(모여줘 ->
        // 보여줘 같은 오교정)은 보지 않습니다.
        if (final && word.length == 2 && word.endsWith("줘")) {
            val firstPos = keyPositions[presses[0]]
            if (firstPos != null) {
                val found = mutableSetOf<String>()
                for ((key, other) in keyPositions) {
                    if (key == presses[0]) continue
                    if (kotlin.math.abs(firstPos.first - other.first) > 1 ||
                        kotlin.math.abs(firstPos.second - other.second) > 1.0
                    ) continue
                    val candidate = composePresses(
                        listOf(key) + presses.drop(1)
                    )
                    if (candidate != word && candidate in koDict) {
                        found.add(candidate)
                    }
                }
                if (found.size == 1) return found.first()
            }
        }
        // 확정 순간에만, 두 글자 말에서 첫 글자 받침이 하나
        // 더 붙고 둘째 글자 초성이 옆 키로 잘못 눌린 경우를
        // 봅니다. 예: 작두 -> 자주
        // 모음은 건드리지 않고 받침 제거+초성 옆 키 교환만
        // 보므로 전화 -> 전혀, 수장 -> 수정 같은 제대로 친
        // 짧은 말은 바뀌지 않습니다. 사전 후보가 하나로
        // 좁혀질 때만 바꿉니다.
        if (final && word.length == 2) {
            val batchim = batchimAdjacentInitialCorrection(word)
            if (batchim != word) return batchim
        }
        // 확정 순간에만, 옆 모음을 여러 번 헷갈리고 낱자가
        // 섞인 입력을 봅니다. 예: 사바허ㅏㄱ인에서 -> 서버확인에서
        if (final) {
            val vowelStray = adjacentVowelStrayCorrection(
                word, presses, deadline
            )
            if (vowelStray != word) return vowelStray
        }
        // 확정 순간에만, 같은 자음을 두 번 누른 입력을 다른
        // 해석으로 다시 봅니다. 예: 하꾜(ㅎㅏㄱㄱㅛ) -> 학교
        if (final) {
            val reinterpreted = reinterpretDoubleConsonant(word, presses)
            if (reinterpreted != word) return adverbSpacing(reinterpreted)
        }
        // 며누는 정상 어미가 아닙니다. 면을 치다 모음 키가
        // 더 눌린 것으로 보고 조건형으로 확정합니다.
        // 예: 빨랐으며누 -> 빨랐으면, 하며누 -> 하면
        if (final) {
            val myeonu = myeonuCorrection(word, deadline)
            if (myeonu != word) return myeonu
        }
        // 확정 순간에만, 모음 키 하나가 빠진 경우를 먼저 봅니다.
        // 긴 말은 일반 교정 후보가 많아져 40ms 제한에 걸릴 수
        // 있어, 자리마다 모음 하나만 끼워 넣는 가벼운 검사를
        // 먼저 합니다. 예: 열려있ㄴㄴ데 -> 열려있는데,
        // 섭쪽 -> 서버쪽. 후보가 하나로 좁혀질 때만 바꿉니다.
        if (final) {
            val inserted = singleVowelInsertCorrection(word, presses)
            if (inserted != word) return inserted
        }
        // 확정 순간에만, 낱자 하나 앞말 자체에 오타가 있는
        // 경우를 봅니다. 예: 자도으로ㅜ해줘 -> 자동으로 해줘,
        // 자도으로ㅜ -> 자동으로. 전체를 일반 교정으로 보면
        // 낱자까지 포함해 후보가 수만 개로 늘어 40ms 마감에
        // 걸릴 수 있지만, 앞말만 보면 자도으로 -> 자동으로
        // 후보가 첫 단계에서 하나로 좁혀집니다. 낱자 섞임
        // 교정(adjacentVowelStrayCorrection) 뒤에 둬서
        // 사바허ㅏㄱ인에서 같은 기존 교정이 먼저 봅니다.
        // 마감 시간은 위와 같은 deadline을 공유합니다.
        if (final) {
            val straySplit = strayJamoCorrectableSplitCorrection(
                word, deadline
            )
            if (straySplit != word) return straySplit
        }
        // 확정 순간에만, 키 하나가 더 눌린 경우와 옆 모음
        // 교환 하나에 키 하나가 더 눌린 경우를 일반 교정보다
        // 먼저 봅니다. 전체를 일반 교정으로 보면 후보가
        // 수만 개로 늘어 40ms 마감에 걸릴 수 있지만, 이
        // 검사는 키 수의 제곱 남짓 사전 조회로 끝납니다.
        // 예: 여해으동영상 -> 여행동영상, 추가르루 -> 추가를,
        // 로그이느하면 -> 로그인하면, 가보누틀 -> 기본틀
        if (final) {
            val deletion = singlePressDeletionCorrection(word, presses)
            if (deletion != word) return deletion
            val swapDeletion = vowelSwapDeletionCorrection(word, presses)
            if (swapDeletion != word) return swapDeletion
            // v2.30: 빠진 받침 ㅁ을 끼워 넣습니다. 예: 거색해서 -> 검색해서
            // (옆 모음 교환+일반 교정 조합이 먼저 돌면 가서해서로 바뀝니다)
            val mieumFirst = missingMieumBatchimCorrection(word, presses)
            if (mieumFirst != word) return mieumFirst
        }
        // 옆 모음 교환 + 일반 교정 조합은 targeted 교정(낱자 섞임,
        // 쌍자음 재해석, 빠진 모음) 뒤에 봅니다. 먼저 돌리면
        // 40ms를 다 써서 정답인 targeted 교정까지 도달하지 못합니다.
        // 예: 사바허ㅏㄱ인에서 -> 서버확인에서
        for ((_, candidate, candidatePresses) in
            chainedCandidates.sortedByDescending { it.first }
        ) {
            if (System.currentTimeMillis() > deadline) break
            // 결과가 사전 단어이거나 사전 단어 두 개로 나뉠 때만
            // 인정합니다. 조사만 붙은 후보(자동로 같은 것)는 원래
            // 단어의 일반 교정(자동으로)을 가릴 수 있어 여기서는
            // 인정하지 않습니다.
            val chained = generalFinalCorrection(
                candidate, candidatePresses, deadline
            )
            if (chained != candidate &&
                (chained in koDict || isSegmentedDictWord(chained))
            ) {
                return chained
            }
        }
        // 확정 순간에만, 세 글자 말의 첫 초성이 옆 키로
        // 잘못 눌린 경우를 봅니다. 예: 거버쪽 -> 서버쪽
        // 원래 말이 사전·나눠지는 말·조사 붙은 말이면 제대로
        // 친 말로 보고 건드리지 않고, 후보가 하나로 좁혀질
        // 때만 바꿉니다.
        if (final && word.length == 3 && word.endsWith("쪽") && word !in koDict &&
            !isSegmentedDictWord(word) &&
            !isParticleSegmentedWord(word)
        ) {
            val firstPos = keyPositions[presses[0]]
            if (firstPos != null) {
                val found = mutableSetOf<String>()
                for ((key, other) in keyPositions) {
                    if (key == presses[0]) continue
                    if (!HangulComposer.isConsonant(key[0])) continue
                    if (kotlin.math.abs(firstPos.first - other.first) > 1 ||
                        kotlin.math.abs(firstPos.second - other.second) > 1.0
                    ) continue
                    val candidate = composePresses(
                        listOf(key) + presses.drop(1)
                    )
                    if (candidate != word && !isWeird(candidate) &&
                        candidate in koDict
                    ) {
                        found.add(candidate)
                    }
                }
                if (found.size == 1) return found.first()
            }
        }
        // 확정 순간에만, 하드코딩 사전에 없는 비슷한 오타를
        // 일반 로직으로 고칩니다. 예: 수장되며누 -> 수정되면,
        // 갗ㅇ느갓도 -> 같은것도
        if (final) {
            // 기존 교정(키 빼기·조사 앞 여분 등)이 먼저 고치지
            // 못한 경우에만, 스페이스 바로 위 ㅜ·ㅡ(ㅠ·ㅢ 포함)가
            // 앞 음절에 섞여 버린 입력을 띄어 씁니다.
            // 예: 우서누신세계 -> 우선 신세계, 사저누업데이트 -> 사전 업데이트
            // 기존 교정이 먼저인 까닭은 서며우불일치 -> 서명불일치,
            // 여해으동영상 -> 여행동영상처럼 띄어쓰기가 아니라
            // ㅜ·ㅡ가 더 눌린 경우가 더 흔하기 때문입니다.
            // v2.30: 빠진 받침 ㅁ 끼워 넣기. 예: 거색해서 -> 검색해서
            // (일반 교정이 먼저 돌면 가서해서로 잘못 바뀝니다)
            val missingMieum = missingMieumBatchimCorrection(word, presses)
            if (missingMieum != word) return missingMieum
            val mergedSpace = mergedSpaceVowelSplitCorrection(word)
            if (mergedSpace != word) return mergedSpace
            val general = generalFinalCorrection(word, presses, deadline)
            if (general != word) return general
            // v2.30: 일반 교정이 찾지 못한 때에만 사전에 없는 앞뒤 말도
            // 구조로 스페이스 오타를 나눕니다. 예: 좀저누백석 -> 좀전 백석
            val structuralMerged = structuralMergedSpaceSplit(word)
            if (structuralMerged != word) return structuralMerged
            // v2.31: 일반 오타 엔진(인접 키·모음 교환·받침 삽입·삭제)이
            // 유일하게 좁혀진 후보를 냅니다. 예: 치험단 -> 체험단,
            // 기즌 -> 기준, 알려쥬 -> 알려줘, 샆은건 -> 싶은건
            generalEngineCorrection(word, presses)?.let { return it }
            // 일반 교정 후보가 없을 때만 끝 낱자를 떼어 냅니다.
            // 예: 사전에 없는 말 뒤에 낱자가 붙은 경우
            trailingJamoTrimmed(normalizeJamo(word))?.let { return it }
        }
        return word
    }
    for (i in presses.indices) {
        val pos = keyPositions[presses[i]] ?: continue
        for ((key, other) in keyPositions) {
            if (key == presses[i]) continue
            val rowDiff = kotlin.math.abs(pos.first - other.first)
            val colDiff = kotlin.math.abs(pos.second - other.second)
            if (rowDiff > 1 || colDiff > 1.5) continue
            val candidatePresses = presses.toMutableList()
            candidatePresses[i] = key
            val candidate = composePresses(candidatePresses)
            if (candidate == word || (candidate.length != word.length && !wordWeird)) continue
            if (autoOnly && isWeird(candidate)) continue
            var score = 0
            if (candidate in koDict) score += 30
            if (wordWeird && !isWeird(candidate)) score += 5
            if (score > bestScore) {
                bestScore = score
                best = candidate
            }
        }
    }
    return if (best != null && bestScore >= 5) best else word
}

/** v2.30: 모든 글자가 조합된 한글 음절인지 봅니다. (낱자·영문·숫자·구두점 불허) */
private fun isPureHangul(text: String): Boolean =
    text.isNotEmpty() && text.all { it.code in 0xAC00..0xD7A3 }

/**
 * v2.30: 낱자가 섞인 입력에서 ㅡ 키 대신 옆에 있는 구두점 "."가
 * 찍힌 것을 ㅡ로 되돌립니다. 예: 운행시간ㅇ.ㄴ? -> 운행시간은?,
 * ㅇ.ㄴ -> 은. 구두점이 섞인 깨진 입력에만 쓰고, 정상 문장은
 * 건드리지 않습니다.
 * v2.31: 점으로 이어 친 초성 약어(ㅌ.ㄱ)는 먼저 일반 사전 확장
 * 규칙(GeneralTypoEngine.abbreviateInitials)으로 펼칩니다.
 */
private fun weirdPunctVowelRepair(word: String): String {
    if (!word.contains('.')) return word
    if (!isWeird(word)) return word
    // v2.31: 점(.)으로 이어 친 초성 약어를 사전에서 펼칩니다.
    // 예: ㅌ.ㄱ -> 특가 (점을 ㅡ로 되돌린 '특'으로 시작하고 이어지는
    // 자음이 다음 음절 초성과 맞는 낱말을 사전에서 찾습니다)
    GeneralTypoEngine.abbreviateInitials(word, engineAbbrevVocabulary)
        ?.let { return it }
    val replaced = word.replace('.', 'ㅡ')
    val normalized = normalizeJamo(replaced)
    if (normalized != word && !isWeird(normalized)) return normalized
    return word
}

/**
 * v2.30: 받침 ㅁ이 빠진 입력을 고칩니다. 예: 거색해서 -> 검색해서
 * (ㅓ 다음 ㅅ 자리에 ㅁ이 더 있어야 하는데 빠짐).
 * v2.31: 같은 받침 삽입 규칙을 일반 엔진(GeneralTypoEngine)이
 * ㅁ·ㄴ·ㅇ·ㄹ과 모음 삽입까지 넓혀 처리합니다. 이 함수는 확정
 * 순간에 ㅁ 받침만 빠르게 먼저 보는 좁은 경로로 남깁니다.
 *
 * 모음 뒤 자음 자리에 ㅁ을 하나 끼워 넣은 후보가 사전 말·
 * 활용형·조사 형태로 인정되고 하나로 좁혀질 때만 바꿉니다.
 * 제대로 친 말은 앞에서 이미 걸러지고, 후보가 둘 이상이면
 * 원래 입력을 둡니다.
 */
private fun missingMieumBatchimCorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length < 2 || isWeird(word)) return word
    if (isRecognizedWord(word)) return word
    if (presses.size !in 4..16) return word
    if (presses.any {
            it.length != 1 || it[0].code !in 0x3131..0x3163
        }
    ) {
        return word
    }
    val found = mutableSetOf<String>()
    for (i in 1 until presses.size) {
        // 모음 뒤에 오는 자음 자리(받침이 되어야 할 자리)만 봅니다.
        if (!HangulComposer.isConsonant(presses[i][0])) continue
        if (!HangulComposer.isVowel(presses[i - 1][0])) continue
        val candidatePresses = presses.toMutableList().apply { add(i, "ㅁ") }
        val candidate = composePresses(candidatePresses)
        if (candidate != word &&
            candidate.length == word.length &&
            !isWeird(candidate) &&
            (isStronglyRecognized(candidate) ||
                hasCorrectParticleForm(candidate) ||
                isEndingForm(candidate) ||
                isCompoundEndingCandidate(candidate) ||
                candidate in wholeOnlyProtectedWords)
        ) {
            found.add(candidate)
            if (found.size > 1) return word
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 낱자 하나가 두 말 사이에 낀 입력을 나눕니다.
 * 예: 끊긴다고ㅜ하고 -> 끊긴다고 하고
 *
 * 스페이스 바로 옆 키인 ㅜ·ㅡ가 낀 경우를 봅니다.
 * 앞말·뒷말이 각각 사전 말이면 낱자를 스페이스로
 * 바꿉니다. 한쪽이 한 글자여도 사전에 있는 말이고
 * 조사가 아니면 나눕니다. 예: 유튜브의ㅜ내 ->
 * 유튜브의 내 (조사 한 글자까지 나누면 연결이를
 * 연결 이로 끊을 수 있어 제외합니다).
 *
 * 앞말이 사전 말이고 뒷말이 두 글자 이상이면, 뒷말이
 * 사전에 없어도 스페이스를 잘못 눌러 ㅜ·ㅡ가 낀 것으로
 * 보고 나눕니다. 예: 나한테ㅡ들릴랑말랑 ->
 * 나한테 들릴랑말랑 (들릴랑말랑은 사전에 없는 말입니다).
 * 뒷말 자체에 오타가 있으면 correctStrayPartCorrection으로
 * 먼저 고쳐 봅니다. 예: 정보ㅜ자루나오게 ->
 * 정보 잘나오게, 정보ㅜ자루 -> 정보 잘,
 * 거ㅜ이ㅆㄴㄴ지 -> 거 있는지 (뒷말에 모음이 빠짐).
 *
 * 앞말 자체에 오타가 있어도 같은 방식으로 고쳐서
 * 나눕니다. 예: 면세푸무정보ㅜ가겨오면 ->
 * 면세품정보 가져오면, 폰ㅇ에서ㅜ자동ㅇ로 ->
 * 폰에서 자동으로. 앞말을 고치지 못하면 나누지 않고
 * 기존 교정이 봅니다. 예: 자도으로ㅜ해줘는 앞말만
 * 일반 교정으로 보는 strayJamoCorrectableSplitCorrection이
 * 자동으로 해줘로 고칩니다.
 *
 * 영문·숫자가 섞인 앞말은 고치지 않고 그대로 두고
 * 나눕니다. 예: db화ㅜ하는 -> db화 하는 (db화를
 * 다른 말로 바꾸지 않습니다). 뒷말이 사전 말일
 * 때만 나눕니다.
 *
 * ㅜ·ㅡ가 아닌 낱자(ㅇ 등)가 하나 낀 경우는, 낱자를
 * 빼면 사전 말·조사 형태가 맞는 말이 될 때 나누지
 * 않고 뺀 말을 돌려줍니다. 예: 폰ㅇ에서 -> 폰에서
 * (폰 에서로 끊지 않습니다), 연결ㅇ이 -> 연결이.
 * 빼도 사전 말이 되지 않고 앞뒤가 각각 사전 말이면
 * 기존처럼 나눕니다.
 * 검사는 낱자 위치마다 앞뒤 부분의 키 수 제곱 남짓
 * 사전 조회라 확정 순간에도 키 반응을 늦추지 않습니다.
 * 부분 키 수가 24개를 넘으면 고쳐 보지 않습니다.
 */
private fun strayJamoSplitCorrection(word: String): String {
    val strayIndexes = word.indices.filter {
        word[it].code in 0x3131..0x3163
    }
    fun recognized(part: String): Boolean =
        part in koDict || part in exactProtectedWords ||
            part in wholeOnlyProtectedWords ||
            isSegmentedDictWord(part) ||
            isParticleSegmentedWord(part) ||
            isOneSyllableParticleForm(part) ||
            isNeunjiDeunjiForm(part) ||
            isRiEndingForm(part) ||
            isEndingForm(part)
    fun sideOk(part: String): Boolean =
        if (part.length >= 2) {
            recognized(part)
        } else {
            (part in koDict || part in exactProtectedWords) &&
                part !in particles
        }
    // 스페이스 바로 위 ㅜ·ㅡ와 두 번 눌러 합쳐진 ㅠ·ㅢ,
    // 백스페이스 근처 ㅣ 등이 낱자로 낀 경우를 봅니다.
    val spaceVowels = setOf("ㅜ", "ㅡ", "ㅠ", "ㅢ")
    // v2.30: 2027-01-01 실제 대화 오타 — 리브ㅜ -> 리뷰처럼
    // ㅡ로 끝나는 음절 뒤에 ㅜ가 홀로 붙어 ㅠ를 치려던 경우입니다.
    // 홀로 남은 ㅜ를 ㅠ로 합친 말이 사전에 있을 때만 바꿉니다.
    if (strayIndexes.size == 1 && word.last() == 'ㅜ' &&
        word.length >= 2 && word.dropLast(1).last().code in 0xAC00..0xD7A3
    ) {
        val prev = HangulComposer.decompose(word[word.length - 2])
        if (prev != null && prev.second == "ㅡ" && prev.third.isEmpty()) {
            val merged = HangulComposer.compose(prev.first, "ㅠ")
            val candidate = word.dropLast(2) + merged
            if (!isWeird(candidate) &&
                (candidate in koDict || isStronglyRecognized(candidate) ||
                    candidate in GeneralTypoEngine.lexicon ||
                    isEndingForm(candidate))
            ) {
                return candidate
            }
        }
    }
    // 스페이스바 위 ㅜ·ㅡ·ㅠ·ㅢ 낱자가 두 말 사이에 낀 경우를 봅니다.
    for (index in strayIndexes) {
        if (word[index].toString() !in spaceVowels) continue
        val left = word.substring(0, index)
        val right = word.substring(index + 1)
        if (left.isEmpty() || right.isEmpty()) continue
        // 자판 좌표와 어긋나는 낱자(ㅣ·ㅏ·ㅔ·ㅐ·ㅗ 등)는 위
        // 스페이스 근처 모음이 아니므로 여기서 나누지 않습니다.
        if (right.length == 1) {
            // v2.30: 한 글자 오른쪽 말(중·한·내)도 사전에 없으면
            // 나누지 못했습니다. 왼쪽 말이 인정되고 오른쪽이 홀
            // 글자 한글이면 스페이스 오타로 보고 나눕니다.
            // 예: 업로드ㅜ중 -> 업로드 중, 간단하게ㅜ한 -> 간단하게 한
            if (!isWeird(left) &&
                (sideOk(left) || isPureHangul(left)) &&
                (sideOk(right) || isPureHangul(right))
            ) {
                return "$left $right"
            }
            continue
        }
        // db화처럼 영문·숫자가 섞이고 한글 음절로 끝나는
        // 앞말은 고치지 않고 그대로 둡니다.
        val leftMixed = !isWeird(left) &&
            left.any { it.code < 128 && it.isLetterOrDigit() } &&
            HangulComposer.decompose(left.last()) != null
        val leftSideOk = !isWeird(left) && sideOk(left)
        val correctedLeft = if (leftSideOk || leftMixed) {
            left
        } else {
            correctStrayPartCorrection(left)
        }
        val rightSideOk = !isWeird(right) && sideOk(right)
        val correctedRight = if (rightSideOk) {
            right
        } else {
            correctStrayPartCorrection(right)
        }
        if (!leftSideOk && !leftMixed && correctedLeft == left &&
            !isPureHangul(left)
        ) {
            continue
        }
        if (rightSideOk || correctedRight != right) {
            return "$correctedLeft $correctedRight"
        }
        // 앞말이 사전 말이면 뒷말이 사전에 없어도
        // 스페이스 오타로 보고 나눕니다.
        // 예: 나한테ㅡ들릴랑말랑
        if (leftSideOk && !isWeird(right)) {
            return "$left $right"
        }
        // v2.30: 앞뒤가 사전에 없는 말이어도 둘 다 정상 한글이면
        // 스페이스바 위 ㅜ·ㅡ가 스페이스 대신 찍힌 것으로 보고
        // 나눕니다. 예: 자세히ㅜ안내, 비공개ㅜ업로드,
        // 땡겨서ㅜ내리기, 거색해서ㅜ정확하게(앞말 교정 포함),
        // 영화ㅜ젬ㄱ은(뒷말 교정 포함).
        if (isPureHangul(left) && isPureHangul(right) &&
            (left.length >= 2 || right.length >= 2)
        ) {
            return "$correctedLeft $correctedRight"
        }
    }
    if (strayIndexes.size == 1 &&
        word[strayIndexes.first()].toString() !in spaceVowels &&
        word[strayIndexes.first()] != 'ㅜ' &&
        word[strayIndexes.first()] != 'ㅡ'
    ) {
        val index = strayIndexes.first()
        val left = word.substring(0, index)
        val right = word.substring(index + 1)
        if (left.isNotEmpty() && right.isNotEmpty() &&
            !isWeird(left)
        ) {
            val removed = left + right
            if (isStronglyRecognized(removed) ||
                hasCorrectParticleForm(removed)
            ) {
                return removed
            }
            if (!isWeird(right) && sideOk(left) && sideOk(right)) {
                return "$left $right"
            }
        }
    }
    return word
}

/**
 * 스페이스 바로 위 ㅜ·ㅡ(두 번 눌러 합쳐진 ㅠ·ㅢ 포함)를
 * 스페이스 대신 눌러 앞 음절에 섞여 버린 입력을 띄어 씁니다.
 * 예: 우선ㅜ신세계 -> 우선 신세계 (입력 모양 우서누신세계)
 *     사전ㅜ업데이트 -> 사전 업데이트 (사저누업데이트)
 *     적용ㅜ업그레이드 -> 적용 업그레이드 (적요우업그레이드)
 *     연결ㅜ확인 -> 연결 확인 (연겨루확인)
 *
 * 두 모양을 봅니다.
 * 1) 앞 음절의 받침이 ㅜ·ㅡ를 만나 다음 음절 초성으로 밀려난
 *    경우(우서+누). 앞 음절은 받침이 없고, 다음 음절은 받침도
 *    없이 밀려난 초성+ㅜ·ㅡ입니다. 그 초성을 앞 음절 받침으로
 *    돌려 사전 말이 되고, 뒤가 사전 말·활용형·조사 형태로 인정될
 *    때만 바꿉니다.
 * 2) ㅜ로 끝나는 음절에 ㅜ가 또 눌려 ㅠ가 된 경우(후+ㅜ=휴).
 *    예: 수정휴확인 -> 수정후 확인
 *
 * 앞뒤가 인정되는 후보가 하나로 좁혀질 때만 바꿉니다.
 * 사전 조회는 음절 수의 몇 배라 확정 순간에도 키 반응을 늦추지
 * 않습니다.
 */
private fun mergedSpaceVowelSplitCorrection(word: String): String {
    if (word.length < 3 || isWeird(word)) return word
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords ||
        isSegmentedDictWord(word) || isParticleSegmentedWord(word) ||
        isOneSyllableParticleForm(word) || isNeunjiDeunjiForm(word) ||
        isRiEndingForm(word) || isEndingForm(word)
    ) {
        return word
    }
    val spaceVowels = KeyGeometry.nearSpaceVowels()
    val spaceVowelBases = setOf("ㅜ", "ㅡ")
    fun recognized(part: String): Boolean =
        part in koDict || part in exactProtectedWords ||
            part in wholeOnlyProtectedWords ||
            isSegmentedDictWord(part) ||
            isParticleSegmentedWord(part) ||
            isOneSyllableParticleForm(part) ||
            isNeunjiDeunjiForm(part) ||
            isRiEndingForm(part) ||
            isEndingForm(part)
    fun sideOk(part: String): Boolean =
        if (part.length >= 2) {
            recognized(part)
        } else {
            (part in koDict || part in exactProtectedWords) &&
                part !in particles
        }
    val boundAfter = setOf("후", "전", "때", "중")
    val found = mutableSetOf<String>()
    for (i in 1 until word.length) {
        val next = HangulComposer.decompose(word[i]) ?: continue
        if (next.third.isNotEmpty()) continue
        if (next.second !in spaceVowels) continue
        val prev = HangulComposer.decompose(word[i - 1]) ?: continue
        val right = word.substring(i + 1)
        if (right.isEmpty()) continue
        if (isWeird(right) || !sideOk(right)) continue
        // 1) 받침이 밀려난 경우
        if (prev.third.isEmpty() &&
            HangulComposer.canBeJongseong(next.first[0])
        ) {
            val hasBase = next.second in spaceVowelBases ||
                next.second == "ㅠ"
            if (hasBase) {
                val restored = HangulComposer.compose(
                    prev.first, prev.second, next.first
                )
                val left = word.substring(0, i - 1) + restored
                // 앞말이 한 글자면 하루하루 -> 할 하루처럼 제대로 친
                // 말이 나뉠 수 있어 양쪽이 두 글자 이상일 때만 나눕니다.
                if (!isWeird(left) && left.length >= 2 && sideOk(left)) {
                    found.add("$left $right")
                    if (found.size > 1) return word
                }
            }
        }
        // 2) ㅜ로 끝나는 음절에 ㅜ가 겹쳐 ㅠ가 된 경우
        if (next.second == "ㅠ") {
            val restored = HangulComposer.compose(next.first, "ㅜ")
            val before = word.substring(0, i)
            val left = before + restored
            if (!isWeird(left) && sideOk(left)) {
                found.add("$left $right")
                if (found.size > 1) return word
            } else if (before.isNotEmpty() && !isWeird(before) &&
                sideOk(before) && restored in boundAfter
            ) {
                found.add("$before $restored $right")
                if (found.size > 1) return word
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * v2.30: 사전에 없는 앞뒤 말도 구조가 분명한 스페이스 오타를 나눕니다.
 * 예: 좀저누백석(좀전 + 스페이스 ㅜ + 백석) -> 좀전 백석.
 *
 * 앞 음절에 받침이 없고, 다음 음절이 받침 없이 ㅜ·ㅡ·ㅠ·ㅢ로
 * 끝나는 모양만 봅니다. 받침을 앞 음절로 되돌리고 양쪽이 모두
 * 두 글자 이상인 정상 한글 음절일 때만 나눕니다. 나누다·하루가처럼
 * 양쪽이 짧은 정상 단어가 분해되는 것을 막기 위한 조건이고,
 * 한국어 빈도 목록에 있는 말은 제대로 친 말로 보고 건드리지 않습니다.
 * 일반 교정이 먼저 돌고, 고칠 수 있는 말이면 그 결과를 존중하기 위해
 * 이 함수는 일반 교정이 아무 후보도 찾지 못했을 때만 부릅니다.
 */
private fun structuralMergedSpaceSplit(word: String): String {
    if (word.length < 4 || isWeird(word)) return word
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords || isEndingForm(word) ||
        isSegmentedDictWord(word) || isParticleSegmentedWord(word) ||
        isNeunjiDeunjiForm(word) || isRiEndingForm(word) ||
        WordFrequency.isKnown(word)
    ) {
        return word
    }
    val spaceVowels = setOf("ㅜ", "ㅡ", "ㅠ", "ㅢ")
    val found = mutableSetOf<String>()
    for (i in 1 until word.length) {
        val next = HangulComposer.decompose(word[i]) ?: continue
        if (next.third.isNotEmpty()) continue
        if (next.second !in spaceVowels) continue
        val prev = HangulComposer.decompose(word[i - 1]) ?: continue
        if (prev.third.isNotEmpty()) continue
        if (!HangulComposer.canBeJongseong(next.first[0])) continue
        val right = word.substring(i + 1)
        if (isWeird(right)) continue
        val restored = HangulComposer.compose(
            prev.first, prev.second, next.first
        )
        val left = word.substring(0, i - 1) + restored
        if (!isPureHangul(left) || !isPureHangul(right)) continue
        if (left.length < 2 || right.length < 2) continue
        found.add("$left $right")
        if (found.size > 1) return word
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 낱자로 나눈 앞말·뒷말 한쪽의 오타를 고칩니다.
 * 예: 자루나오게 -> 잘나오게 (더 눌린 ㅜ 제거),
 *     자루 -> 잘, 면세푸무정보 -> 면세품정보,
 *     폰ㅇ에서 -> 폰에서 (낱자 ㅇ 제거),
 *     자동ㅇ로 -> 자동으로 (빠진 ㅡ 끼워 넣기),
 *     가겨오면 -> 가져오면 (자음 키 하나 교환),
 *     오라이누 -> 온라인 (밀린 ㄴ 받침 되돌리기),
 *     서버이서 -> 서버에서 (옆 모음 ㅣ를 ㅔ로 교환),
 *     정보느누웹이서 -> 정보는웹에서 (두 부분으로
 *     나눠 각각 고침)
 *
 * 이미 사전 말·나눠지는 말·조사 붙은 말이면 그대로
 * 둡니다. 키 하나 빼기 후보가 사전 말·나눠지는 말이거나
 * 조사 형태가 맞는 말이고 하나로 좁혀질 때만 먼저
 * 씁니다. 한 글자 후보(자루 -> 잘)도 사전에 있고
 * 조사가 아니면 인정합니다. 낱자로 나눈 맥락이 있을
 * 때만 두 글자 부분도 봅니다. 맥락 없는 태부 -> 탭
 * 같은 두 글자 말 전체는 하루 -> 할, 마루 -> 말처럼
 * 제대로 친 말과 헷갈려 전체 교정에서는 보지
 * 않습니다. 키 빼기로 안 되면 빠진 모음 끼워
 * 넣기, 밀린 ㄴ 받침, 자음 키 하나 교환, 옆 모음
 * 하나 교환 순으로 봅니다. 그래도 안 되면 두 글자
 * 이상씩 두 부분으로 나눠 각 부분을 같은 방식으로
 * 고쳐 보고, 두 부분 모두 실제로 고쳐져 사전 말·
 * 조사 붙은 말이 되고 후보가 하나로 좁혀질 때만
 * 씁니다(부분 안에서는 다시 나누지 않아 후보가
 * 폭발하지 않습니다).
 * 영문·숫자가 섞인 부분은 고치지 않습니다.
 * 후보 수는 부분 키 수의 제곱 남짓이라 확정 순간에도
 * 키 반응을 늦추지 않고, 부분 키 수가 24개를 넘으면
 * 보지 않습니다.
 */
private fun correctStrayPartCorrection(
    part: String,
    allowSegmented: Boolean = true
): String {
    if (part.length < 2) return part
    if (part in koDict || part in exactProtectedWords ||
        part in wholeOnlyProtectedWords ||
        isSegmentedDictWord(part) ||
        isParticleSegmentedWord(part) ||
        isOneSyllableParticleForm(part) ||
        isEndingForm(part)
    ) {
        return part
    }
    // v2.30: 구두점이 섞인 자모 입력은 사전 교정보다 먼저
    // 치환표·구두점 복원을 봅니다.
    koReplacementMap[part]?.let { right ->
        if (right != part && !right.contains(' ') && !isWeird(right)) {
            return right
        }
    }
    if (part.contains('.') && isWeird(part)) {
        val repaired = weirdPunctVowelRepair(part)
        if (repaired != part) return repaired
    }
    val presses = pressesForStrayPart(part)
    if (presses.size > 24) return part
    if (presses.any {
            it.length != 1 || it[0] !in 'ㄱ'..'ㅣ'
        }
    ) {
        return part
    }
    val found = mutableSetOf<String>()
    for (i in 1 until presses.size) {
        val candidatePresses = presses.toMutableList()
        candidatePresses.removeAt(i)
        val candidate = composePresses(candidatePresses)
        if (candidate != part && candidate.isNotEmpty() &&
            !isWeird(candidate) &&
            ((candidate in koDict && candidate !in particles) ||
                isStronglyRecognized(candidate) ||
                hasCorrectParticleForm(candidate))
        ) {
            found.add(candidate)
            if (found.size > 1) return part
        }
    }
    if (found.size == 1) return found.first()
    val inserted = singleVowelInsertCorrection(part, presses)
    if (inserted != part &&
        (inserted in koDict ||
            inserted in exactProtectedWords ||
            inserted in wholeOnlyProtectedWords ||
            isSegmentedDictWord(inserted) ||
            isParticleSegmentedWord(inserted))
    ) {
        return inserted
    }
    // v2.30: 빠진 받침 ㅁ을 끼워 넣습니다. 예: 거색해서 -> 검색해서
    val mieum = missingMieumBatchimCorrection(part, presses)
    if (mieum != part) return mieum
    // 빠진 ㅇ 받침을 끼워 넣습니다. 예: 자도으로 -> 자동으로
    val ieung = missingIeungBatchimCorrection(part, presses)
    if (ieung != part) return ieung
    val displaced = displacedNieunBatchimCorrection(part, presses)
    if (displaced != part) return displaced
    val substituted =
        onePressSubstitutionDictCorrection(part, presses)
    if (substituted != part) return substituted
    // 옆 모음 하나를 잘못 누른 경우입니다.
    // 예: 서버이서 -> 서버에서, 웹이서 -> 웹에서
    // (이서의 ㅣ 대신 위아래로 붙은 ㅔ를 눌러야
    // 했습니다). 후보가 사전 말·나눠지는 말이거나
    // 조사 형태가 맞는 말이고 하나로 좁혀질 때만
    // 바꿉니다.
    val adjacentVowelSwap = mapOf(
        "ㅔ" to listOf("ㅣ", "ㅐ"), "ㅣ" to listOf("ㅔ", "ㅏ"),
        "ㅐ" to listOf("ㅔ"),
        "ㅡ" to listOf("ㅜ", "ㅏ", "ㅗ"), "ㅜ" to listOf("ㅡ", "ㅗ"),
        "ㅏ" to listOf("ㅓ", "ㅡ", "ㅣ"), "ㅓ" to listOf("ㅏ"),
        "ㅗ" to listOf("ㅡ", "ㅜ")
    )
    val vowelFound = mutableSetOf<String>()
    for (i in presses.indices) {
        for (swap in adjacentVowelSwap[presses[i]].orEmpty()) {
            val candidatePresses = presses.toMutableList()
            candidatePresses[i] = swap
            val candidate = composePresses(candidatePresses)
            if (candidate != part &&
                candidate.length == part.length &&
                !isWeird(candidate) &&
                (isStronglyRecognized(candidate) ||
                    hasCorrectParticleForm(candidate))
            ) {
                vowelFound.add(candidate)
                if (vowelFound.size > 1) return part
            }
        }
    }
    if (vowelFound.size == 1) return vowelFound.first()
    // 붙여 친 두 부분에 오타가 하나씩 있는 경우입니다.
    // 예: 정보느누웹이서 -> 정보는웹에서
    // (정보느누 -> 정보는, 웹이서 -> 웹에서)
    // 두 글자 이상씩 나눈 자리마다 각 부분을 위와 같은
    // 방식으로 고쳐 보고, 두 부분 모두 실제로 고쳐져
    // 인식되는 말이 되고 후보가 하나로 좁혀질 때만
    // 씁니다. 한쪽만 고쳐지는 경우까지 인정하면
    // 들릴랑말랑이 들릴랑+말랑으로 나눠져
    // 들리랑말랑으로 바뀝니다. 부분 안에서는 다시
    // 나누지 않습니다.
    if (allowSegmented && part.length >= 4 && !isWeird(part)) {
        fun recognizedPart(candidate: String): Boolean =
            candidate in koDict ||
                candidate in exactProtectedWords ||
                candidate in wholeOnlyProtectedWords ||
                isSegmentedDictWord(candidate) ||
                isParticleSegmentedWord(candidate) ||
                isOneSyllableParticleForm(candidate) ||
                isNeunjiDeunjiForm(candidate)
        val segmentedFound = mutableSetOf<String>()
        for (i in 2 until part.length - 1) {
            val left = part.substring(0, i)
            val right = part.substring(i)
            if (right.length < 2) continue
            val correctedLeft = if (recognizedPart(left)) {
                left
            } else {
                correctStrayPartCorrection(left, false)
            }
            if (correctedLeft == left ||
                !recognizedPart(correctedLeft)
            ) continue
            val correctedRight = if (recognizedPart(right)) {
                right
            } else {
                correctStrayPartCorrection(right, false)
            }
            if (correctedRight == right ||
                !recognizedPart(correctedRight)
            ) continue
            val candidate = correctedLeft + correctedRight
            if (candidate != part) {
                segmentedFound.add(candidate)
                if (segmentedFound.size > 1) return part
            }
        }
        if (segmentedFound.size == 1) {
            return segmentedFound.first()
        }
    }
    return part
}

/**
 * 붙여 친 두 단어로 나눠지는 말의 받침 하나를 옆
 * 자음 키로 잘못 누른 입력을 고칩니다.
 * 예: 들리늦게 -> 들리는게 (들리+늦게로 나눠져
 * 보호에 걸리지만, 늦의 받침 ㅈ 대신 위아래로 붙은
 * ㄴ을 누르면 들리는게가 됩니다)
 *
 * 나눠지는 말은 아래 보호 검사에서 제대로 친 말로
 * 보고 그대로 두므로, 아래 조건을 모두 만족할 때만
 * 먼저 봅니다.
 * - 세 글자 이상이고 사전·보호 말에 통째로 있는
 *   말은 제외합니다.
 * - 받침 하나만 옆 자음 키로 바꿉니다. 초성·모음은
 *   건드리지 않습니다.
 * - 후보가 사전·보호 말에 통째로 있을 때만 인정하고,
 *   하나로 좁혀질 때만 바꿉니다. 나눠지는 후보까지
 *   인정하면 제대로 친 붙여 쓴 말이 바뀔 수 있습니다.
 * 검사는 음절 수의 여덟 배 남짓 사전 조회라 확정
 * 순간에도 키 반응을 늦추지 않습니다.
 */
private fun segmentedJongseongAdjacentCorrection(
    word: String
): String {
    if (word.length < 3 || isWeird(word)) return word
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords || isEndingForm(word)
    ) {
        return word
    }
    if (!isSegmentedDictWord(word)) return word
    val found = mutableSetOf<String>()
    for (pos in word.indices) {
        val dec = HangulComposer.decompose(word[pos]) ?: continue
        if (dec.third.isEmpty()) continue
        val finalPos = keyPositions[dec.third] ?: continue
        for ((key, other) in keyPositions) {
            if (key == dec.third) continue
            if (!HangulComposer.isConsonant(key[0])) continue
            if (!HangulComposer.canBeJongseong(key[0])) continue
            if (kotlin.math.abs(finalPos.first - other.first) > 1 ||
                kotlin.math.abs(finalPos.second - other.second) > 1.0
            ) continue
            val candidate = word.substring(0, pos) +
                HangulComposer.compose(dec.first, dec.second, key) +
                word.substring(pos + 1)
            if (candidate != word &&
                (candidate in koDict ||
                    candidate in exactProtectedWords ||
                    candidate in wholeOnlyProtectedWords)
            ) {
                found.add(candidate)
                if (found.size > 1) return word
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 는의 ㄴ이 앞 음절 받침으로 밀리고 ㅡ가 뒤에 더
 * 눌린 입력을 고칩니다.
 * 예: 나온느느것도 -> 나오는것도 (나오는의 는이
 * ㄴ 받침+느+느로 풀렸습니다)
 *
 * 누른 키 기록에서 ㄴ,ㄴ,ㅡ,ㄴ,ㅡ가 이어지는 자리만
 * ㄴ,ㅡ,ㄴ으로 되돌려 봅니다. 후보가 사전 말·
 * 나눠지는 말이거나 조사 형태가 맞는 말이고 하나로
 * 좁혀질 때만 바꿉니다. 나오는것도처럼 통째 보호
 * 말이 앞에 오고 사전 말이 뒤에 오는 후보도 여기서만
 * 인정합니다(나오는을 앞쪽 부품으로 일반적으로
 * 인정하면 정보는해요 -> 나오는해요 같은 비문 후보가
 * 인정됩니다). 원래 말이 사전 말이면 위 보호
 * 검사에서 이미 돌아가므로 제대로 친 말은 바뀌지
 * 않습니다. 검사는 키 수만큼의 사전 조회라 확정
 * 순간에도 키 반응을 늦추지 않습니다.
 */
private fun displacedNeunCorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length < 4 || isWeird(word)) return word
    if (presses.any {
            it.length != 1 || it[0] !in 'ㄱ'..'ㅣ'
        }
    ) {
        return word
    }
    val pattern = listOf("ㄴ", "ㄴ", "ㅡ", "ㄴ", "ㅡ")
    val found = mutableSetOf<String>()
    for (i in 0..presses.size - pattern.size) {
        if (presses.subList(i, i + pattern.size) != pattern) {
            continue
        }
        val candidatePresses = presses.subList(0, i) +
            listOf("ㄴ", "ㅡ", "ㄴ") +
            presses.subList(i + pattern.size, presses.size)
        val candidate = composePresses(candidatePresses)
        val wholeOnlyFront = (2 until candidate.length).any {
            candidate.substring(0, it) in
                wholeOnlyProtectedWords &&
                candidate.substring(it) in koDict
        }
        if (candidate != word &&
            candidate.length == word.length - 1 &&
            !isWeird(candidate) &&
            (isStronglyRecognized(candidate) ||
                hasCorrectParticleForm(candidate) ||
                wholeOnlyFront)
        ) {
            found.add(candidate)
            if (found.size > 1) return word
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 맞춤법성 한 키 교환 후보를 추천 줄에만 보여줍니다.
 * 예: 면서점 -> 면세점 (서의 ㅓ 대신 ㅔ를 눌러야
 * 했습니다. 두 키가 붙어 있지 않아 옆 키 오타로
 * 보고 자동 교체하지는 않습니다), 버꿀건 -> 바꿀건
 * (ㅓ 대신 옆 키 ㅏ), 맨트 -> 멘트 (ㅐ 대신 옆 키 ㅔ)
 *
 * 세 글자 이상에서, 첫 키가 아닌 키 하나를 다른 키로
 * 바꾼 후보가 인정되는 말(isSuggestionRecognized: 사전
 * 말, 추천 전용 말, 그 뒤에 건·조사가 붙은 형태)이고
 * 하나로 좁혀질 때만 후보로 돌려줍니다. 두 글자 말은
 * 맥락 없이 고치지 않는 기존 경계를 지켜, 후보가 추천
 * 전용 말 통째일 때만 보여줍니다(맨트 -> 멘트). 수장 ->
 * 수정처럼 사전 말 후보는 두 글자에서 만들지 않습니다.
 * 원래 말이 인정되는 말이면 제대로 친 말로 보고 후보를
 * 만들지 않습니다. 자동 경로에서는 쓰지 않습니다.
 * 검사는 키 수의 스물두 배 남짓 조회이고 추천 줄 계산은
 * 백그라운드에서 돌아 키 반응을 늦추지 않습니다.
 */
private fun suggestionOnePressSubstitutionCorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length < 2 || isWeird(word)) return word
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords ||
        isSegmentedDictWord(word) ||
        isParticleSegmentedWord(word) ||
        isOneSyllableParticleForm(word) ||
        isNeunjiDeunjiForm(word) || isRiEndingForm(word) ||
        isEndingForm(word) || isSuggestionRecognized(word)
    ) {
        return word
    }
    if (presses.any {
            it.length != 1 || it[0] !in 'ㄱ'..'ㅣ'
        }
    ) {
        return word
    }
    val found = mutableSetOf<String>()
    for (i in 1 until presses.size) {
        for (key in keyPositions.keys) {
            if (key == presses[i]) continue
            val candidatePresses = presses.toMutableList()
            candidatePresses[i] = key
            val candidate = composePresses(candidatePresses)
            val recognized = if (word.length == 2) {
                candidate in suggestionOnlyWords
            } else {
                isSuggestionRecognized(candidate)
            }
            if (candidate != word &&
                candidate.length == word.length &&
                !isWeird(candidate) && recognized
            ) {
                found.add(candidate)
                if (found.size > 1) return word
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 낱자가 섞인 말에서 키 하나를 빼거나 옆 키로 바꿔
 * 추천 전용 말이 되는 후보를 추천 줄에만 보여줍니다.
 * 예: 무로ㅓ -> 무료 (ㅛ를 치려다 ㅗ 다음에 ㅓ가
 * 눌렸습니다), 무료ㅓ -> 무료
 *
 * 확정 순간 자동 교정도 같은 후보를 인정하지만, 입력
 * 중 추천 줄에서는 백스페이스 근처 모음 후보(물서)보다
 * 먼저 보여주려고 따로 봅니다. 후보가 하나로 좁혀질
 * 때만 돌려줍니다. 검사는 키 수의 여덟 배 남짓 조회라
 * 추천 줄 계산에서 부담이 없습니다.
 */
private fun suggestionStrayCorrection(
    word: String,
    presses: List<String>
): String {
    if (!isWeird(word) || presses.size !in 2..24) return word
    val found = mutableSetOf<String>()
    for (i in presses.indices) {
        val removed = presses.toMutableList().apply { removeAt(i) }
        val candidate = composePresses(removed)
        if (candidate != word &&
            candidate in suggestionOnlyWords &&
            !isWeird(candidate)
        ) {
            found.add(candidate)
            if (found.size > 1) return word
        }
    }
    for (i in presses.indices) {
        val pos = keyPositions[presses[i]] ?: continue
        for ((key, other) in keyPositions) {
            if (key == presses[i]) continue
            if (kotlin.math.abs(pos.first - other.first) > 1 ||
                kotlin.math.abs(pos.second - other.second) > 1.5
            ) continue
            val swapped = presses.toMutableList()
            swapped[i] = key
            val candidate = composePresses(swapped)
            if (candidate != word &&
                candidate in suggestionOnlyWords &&
                !isWeird(candidate)
            ) {
                found.add(candidate)
                if (found.size > 1) return word
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 첫 음절에서 옆 키를 두 번 잘못 누른 후보를 추천
 * 줄에만 보여줍니다. 예: 앇는거야 -> 있는거야
 * (ㅣ 대신 옆 키 ㅏ, 받침 ㅅㅅ의 첫 ㅅ 대신 옆 키 ㄱ)
 *
 * 세 글자 이상에서, 첫 음절 키 기록 안에서 두 키를
 * 각각 붙은 키로 바꾼 후보가 인정되는 말이고 하나로
 * 좁혀질 때만 후보로 돌려줍니다. ㅅㅅ처럼 같은 자음을
 * 두 번 누른 기록은 다시 합치면 이ㅆ처럼 낱자가 남아,
 * 후보를 낱자 다시 합치기(normalizeJamo)로 음절로
 * 되돌려 봅니다. 원래 말이 인정되는 말이면 후보를
 * 만들지 않습니다. 자동 경로에서는 쓰지 않습니다.
 * 첫 음절 키는 최대 네 개라 검사는 수백 번 남짓 조회로
 * 끝나고 추천 줄 계산은 백그라운드에서 돕니다.
 */
private fun suggestionFirstSyllableTwoAdjacentCorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length < 3 || isWeird(word)) return word
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords ||
        isSegmentedDictWord(word) ||
        isParticleSegmentedWord(word) ||
        isOneSyllableParticleForm(word) ||
        isNeunjiDeunjiForm(word) || isRiEndingForm(word) ||
        isEndingForm(word) || isSuggestionRecognized(word)
    ) {
        return word
    }
    if (presses.size !in 2..24 || presses.any {
            it.length != 1 || it[0] !in 'ㄱ'..'ㅣ'
        }
    ) {
        return word
    }
    val first = HangulComposer.decompose(word[0]) ?: return word
    val doubleVowels = setOf(
        "ㅑ", "ㅒ", "ㅕ", "ㅖ", "ㅛ", "ㅠ",
        "ㅘ", "ㅙ", "ㅚ", "ㅝ", "ㅞ", "ㅟ", "ㅢ"
    )
    val doubleJong = setOf(
        "ㄲ", "ㅆ", "ㄳ", "ㄵ", "ㄶ", "ㄺ", "ㄻ",
        "ㄼ", "ㄽ", "ㄾ", "ㄿ", "ㅀ", "ㅄ"
    )
    var firstCount = 1 +
        (if (first.second in doubleVowels) 2 else 1)
    if (first.third.isNotEmpty()) {
        firstCount += if (first.third in doubleJong) 2 else 1
    }
    if (firstCount > presses.size) return word
    fun adjacentKeys(key: String): List<String> {
        val pos = keyPositions[key] ?: return emptyList()
        return keyPositions.filter { (other, otherPos) ->
            other != key &&
                kotlin.math.abs(pos.first - otherPos.first) <= 1 &&
                kotlin.math.abs(pos.second - otherPos.second) <= 1.0
        }.keys.toList()
    }
    val found = mutableSetOf<String>()
    for (i in 0 until firstCount) {
        for (j in i + 1 until firstCount) {
            for (keyI in adjacentKeys(presses[i])) {
                for (keyJ in adjacentKeys(presses[j])) {
                    val candidatePresses = presses.toMutableList()
                    candidatePresses[i] = keyI
                    candidatePresses[j] = keyJ
                    val candidate = normalizeJamo(
                        composePresses(candidatePresses)
                    )
                    if (candidate != word &&
                        candidate.length == word.length &&
                        !isWeird(candidate) &&
                        isSuggestionRecognized(candidate)
                    ) {
                        found.add(candidate)
                        if (found.size > 1) return word
                    }
                }
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * ㄴ 받침이 다음 음절로 밀려 이누·이느가 된 입력을
 * 고칩니다. 예: 오라이누 -> 온라인, 오라이느 -> 온라인,
 * 오라이누오프라인도 -> 온라인오프라인도
 * (온의 ㄴ이 빠지고 인의 ㄴ 뒤에 스페이스 대신
 * ㅜ·ㅡ가 눌려 누·느가 됐습니다)
 *
 * 누·느의 ㅜ·ㅡ를 빼고, 앞쪽 모음 뒤(받침 자리)에
 * ㄴ을 끼워 넣은 후보만 봅니다. 후보가 사전 말·
 * 나눠지는 말이거나 조사 형태가 맞는 말이고 하나로
 * 좁혀질 때만 바꿉니다. 원래 말이 사전 말이면 위
 * 보호 검사에서 이미 돌아가므로 제대로 친 말은
 * 바뀌지 않습니다. 검사는 키 수 제곱 남짓 사전
 * 조회라 확정 순간에도 키 반응을 늦추지 않습니다.
 */
private fun displacedNieunBatchimCorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length < 3 || isWeird(word)) return word
    if (presses.any {
            it.length != 1 || it[0] !in 'ㄱ'..'ㅣ'
        }
    ) {
        return word
    }
    val vowels = setOf("ㅏ", "ㅓ", "ㅗ", "ㅜ", "ㅡ", "ㅣ", "ㅐ", "ㅔ")
    val found = mutableSetOf<String>()
    for (deleteIndex in 2 until presses.size) {
        if (presses[deleteIndex] != "ㅜ" &&
            presses[deleteIndex] != "ㅡ"
        ) {
            continue
        }
        if (presses[deleteIndex - 1] != "ㄴ" ||
            presses[deleteIndex - 2] != "ㅣ"
        ) {
            continue
        }
        val base = presses.toMutableList()
        base.removeAt(deleteIndex)
        for (insertIndex in 1 until deleteIndex - 1) {
            if (base[insertIndex - 1] !in vowels) continue
            if (base[insertIndex] in vowels) continue
            val candidatePresses = base.toMutableList()
            candidatePresses.add(insertIndex, "ㄴ")
            val candidate = composePresses(candidatePresses)
            if (candidate != word &&
                candidate.length == word.length - 1 &&
                !isWeird(candidate) &&
                (isStronglyRecognized(candidate) ||
                    hasCorrectParticleForm(candidate))
            ) {
                found.add(candidate)
                if (found.size > 1) return word
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 자음 키 하나를 다른 자음 키로 잘못 누른 입력을
 * 고칩니다. 예: 가겨오면 -> 가져오면 (ㅈ 대신 두 칸
 * 옆 ㄱ을 눌렀습니다)
 *
 * 옆 키 교환(adjacentPressSwapCorrection)은 붙은 키만
 * 봐서 ㄱ과 ㅈ처럼 두 칸 떨어진 키는 보지 못합니다.
 * 그래서 세 글자 이상에서, 첫 키가 아닌 자음 키 하나를
 * 다른 자음 키로 바꾼 후보가 사전에 통째로 있고 하나로
 * 좁혀질 때만 바꿉니다. 나눠지는 후보(그거오면 같은
 * 그거+오면)까지 인정하면 엉뚱한 후보가 먼저 잡혀
 * 사전에 통째로 있는 후보만 봅니다. 원래 말이 사전
 * 말·나눠지는 말·조사 붙은 말이면 위 보호 검사에서
 * 이미 돌아가므로 제대로 친 말은 바뀌지 않습니다.
 * 검사는 키 수의 열네 배 남짓 사전 조회라 확정
 * 순간에도 키 반응을 늦추지 않습니다.
 */
private fun onePressSubstitutionDictCorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length < 3 || isWeird(word)) return word
    if (presses.any {
            it.length != 1 || it[0] !in 'ㄱ'..'ㅣ'
        }
    ) {
        return word
    }
    val consonants = keyPositions.keys.filter {
        HangulComposer.isConsonant(it[0])
    }
    val found = mutableSetOf<String>()
    for (i in 1 until presses.size) {
        if (!HangulComposer.isConsonant(presses[i][0])) continue
        for (key in consonants) {
            if (key == presses[i]) continue
            val candidatePresses = presses.toMutableList()
            candidatePresses[i] = key
            val candidate = composePresses(candidatePresses)
            if (candidate != word &&
                candidate.length == word.length &&
                !isWeird(candidate) && candidate in koDict
            ) {
                found.add(candidate)
                if (found.size > 1) return word
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 낱자가 섞인 뒷말의 키 기록을 만듭니다.
 * HangulComposer.pressesFor는 백스페이스용으로 ㅆ을
 * ㅅㅅ로 풀어, 그대로 다시 합치면 이ㅆㄴㄴ지가
 * 이ㅆ는지처럼 낱자가 남아 빠진 모음 후보를 인정하지
 * 못합니다. 쌍자음은 키 하나로 두고, 복합모음과
 * 겹받침만 성분으로 풉니다.
 */
private fun pressesForStrayPart(part: String): List<String> {
    val vowelSplit = mapOf(
        "ㅘ" to listOf("ㅗ", "ㅏ"), "ㅙ" to listOf("ㅗ", "ㅐ"),
        "ㅚ" to listOf("ㅗ", "ㅣ"), "ㅝ" to listOf("ㅜ", "ㅓ"),
        "ㅞ" to listOf("ㅜ", "ㅔ"), "ㅟ" to listOf("ㅜ", "ㅣ"),
        "ㅢ" to listOf("ㅡ", "ㅣ"), "ㅑ" to listOf("ㅏ", "ㅏ"),
        "ㅒ" to listOf("ㅐ", "ㅐ"), "ㅕ" to listOf("ㅓ", "ㅓ"),
        "ㅖ" to listOf("ㅔ", "ㅔ"), "ㅛ" to listOf("ㅗ", "ㅗ"),
        "ㅠ" to listOf("ㅜ", "ㅜ")
    )
    val jongSplit = mapOf(
        "ㄳ" to listOf("ㄱ", "ㅅ"), "ㄵ" to listOf("ㄴ", "ㅈ"),
        "ㄶ" to listOf("ㄴ", "ㅎ"), "ㄺ" to listOf("ㄹ", "ㄱ"),
        "ㄻ" to listOf("ㄹ", "ㅁ"), "ㄼ" to listOf("ㄹ", "ㅂ"),
        "ㄽ" to listOf("ㄹ", "ㅅ"), "ㄾ" to listOf("ㄹ", "ㅌ"),
        "ㄿ" to listOf("ㄹ", "ㅍ"), "ㅀ" to listOf("ㄹ", "ㅎ"),
        "ㅄ" to listOf("ㅂ", "ㅅ")
    )
    val presses = mutableListOf<String>()
    for (ch in part) {
        val dec = HangulComposer.decompose(ch)
        if (dec != null) {
            presses.add(dec.first)
            presses.addAll(vowelSplit[dec.second] ?: listOf(dec.second))
            if (dec.third.isNotEmpty()) {
                presses.addAll(jongSplit[dec.third] ?: listOf(dec.third))
            }
        } else {
            presses.addAll(
                vowelSplit[ch.toString()] ?: listOf(ch.toString())
            )
        }
    }
    return presses
}

/**
 * -는지·-든지 어미가 붙은 형태인지 봅니다.
 * 예: 있는지, 없는지, 오는지, 있든지
 *
 * 어간이 사전에 없어도 제대로 친 말로 보고 그대로
 * 둡니다. 예전에는 있는지 -> 있든지, 없는지 -> 없든지,
 * 오는지 -> 왜든지, 아는지 -> 안든지처럼 제대로 친
 * 말이 옆 키 후보로 바뀌었습니다. 후보를 인정하는
 * 쪽이 아니라 원래 말을 보호하고 나눈 뒷말을
 * 인정하는 쪽에만 쓰므로, 다른 말이 -는지 형태로
 * 바뀌는 일은 없습니다.
 * 대신 -는지로 끝나는 오타는 자동 교정하지 않습니다.
 */
private fun isNeunjiDeunjiForm(candidate: String): Boolean {
    if (candidate.length < 3 || isWeird(candidate)) return false
    if (candidate.endsWith("는지") ||
        candidate.endsWith("든지")
    ) {
        return true
    }
    // -는지 뒤에 조사·해요가 붙은 형태도 봅니다.
    // 예: 없는지해요, 있는지에서
    // 안 보면 없는지해요 -> 없는해요처럼 지가 떨어져
    // 나갑니다.
    val suffixes = setOf(
        "에서", "으로", "에게", "한테", "부터", "까지",
        "처럼", "보다", "해요", "입니다",
        "은", "는", "이", "가", "을", "를", "의",
        "도", "에", "만", "로", "와", "과", "랑"
    )
    for (ending in listOf("는지", "든지")) {
        val index = candidate.lastIndexOf(ending)
        if (index >= 1 &&
            candidate.substring(index + ending.length) in suffixes
        ) {
            return true
        }
    }
    return false
}

/**
 * 낱자 하나 앞말 자체에 오타가 있는 입력을 나눕니다.
 * 예: 자도으로ㅜ해줘 -> 자동으로 해줘, 자도으로ㅜ -> 자동으로
 *
 * strayJamoSplitCorrection은 앞뒤가 모두 사전 말일 때만
 * 나눕니다. 앞말에 오타까지 있으면(자도으로) 전체를 일반
 * 교정으로 봐야 해서 낱자를 포함한 후보가 수만 개로
 * 늘어나고 40ms 마감에 걸려 고치지 못할 수 있습니다.
 * 그래서 낱자가 정확히 하나이고, 뒷말이 사전 말이거나
 * 낱자가 맨 끝에 있을 때만, 앞말만 따로 일반 교정으로
 * 봅니다. 앞말을 띄어 쳤으면 어차피 같은 교정이 적용되는
 * 경우(자도으로 해줘 -> 자동으로 해줘)만 인정하므로
 * 제대로 친 말은 바뀌지 않습니다. 앞말이 이미 사전
 * 말이면 위 strayJamoSplitCorrection·끝 낱자 떼어 내기가
 * 먼저 처리하므로 여기서 보지 않습니다. 앞말이 세 글자
 * 미만이면 맥락 없이 고치지 않습니다(두ㅏ쪽은 기존
 * 교정이 뒤쪽으로 고칩니다).
 */
private fun strayJamoCorrectableSplitCorrection(
    word: String,
    deadline: Long
): String {
    val strayIndexes = word.indices.filter {
        word[it].code in 0x3131..0x3163
    }
    if (strayIndexes.size != 1) return word
    val index = strayIndexes.first()
    val left = word.substring(0, index)
    val right = word.substring(index + 1)
    if (left.length < 3 || isWeird(left)) return word
    fun recognized(part: String): Boolean =
        part in koDict || part in exactProtectedWords ||
            isSegmentedDictWord(part) ||
            isParticleSegmentedWord(part)
    if (right.isNotEmpty() &&
        (right.length < 2 || isWeird(right) || !recognized(right))
    ) {
        return word
    }
    if (recognized(left) || isEndingForm(left)) return word
    val corrected = generalFinalCorrection(
        left, HangulComposer.pressesFor(left), deadline
    )
    if (corrected == left || !recognized(corrected)) return word
    return if (right.isEmpty()) corrected else "$corrected $right"
}

/**
 * 조사 앞에 여분 음절이 하나 낀 입력을 고칩니다.
 * 예: 연결나이 -> 연결이
 *
 * 붙여 친 두 단어(연결+나이)로 나눠져 보호에 걸리는
 * 말만, 아래 조건을 모두 만족할 때만 봅니다.
 * - 네 글자 이상이고 사전에 통째로 있는 말은 제외합니다.
 * - 마지막 글자가 이·가·은·는·을·를 중 하나이고,
 *   그 앞 음절과 합친 말(나이)이 사전에 있습니다.
 * - 여분 음절 자체는 사전 단어가 아닙니다.
 *   같은것도의 것은 사전 단어라 제외됩니다.
 * - 여분 음절을 뺀 앞말이 사전 단어이고, 조사가 앞말
 *   받침 유무와 맞습니다(연결+이, 친구+가).
 * - 여분 음절의 초성·모음이 조사 음절의 초성·모음과
 *   같거나 옆 키입니다. 조사를 치려다 옆 키가 더
 *   눌린 것으로 보는 근거입니다.
 * 검사는 음절 몇 개만 보므로 확정 순간에도 키 반응을
 * 늦추지 않습니다.
 */
private fun extraSyllableBeforeParticleCorrection(
    word: String
): String {
    if (word.length < 4) return word
    if (word in koDict || word in exactProtectedWords ||
        isEndingForm(word)
    ) {
        return word
    }
    if (!isSegmentedDictWord(word)) return word
    val particle = word.last().toString()
    if (particle !in setOf("이", "가", "은", "는", "을", "를")) {
        return word
    }
    if (word.substring(word.length - 2) !in koDict) return word
    val extra = word[word.length - 2]
    if (extra.toString() in koDict) return word
    val stem = word.dropLast(2)
    if (stem !in koDict) return word
    val stemLast = HangulComposer.decompose(stem.last())
        ?: return word
    val needsBatchim = particle in setOf("이", "은", "을")
    if (needsBatchim != stemLast.third.isNotEmpty()) return word
    val extraDec = HangulComposer.decompose(extra) ?: return word
    val particleDec = HangulComposer.decompose(word.last())
        ?: return word
    fun adjacentOrSame(a: String, b: String): Boolean {
        if (a == b) return true
        val posA = keyPositions[a] ?: return false
        val posB = keyPositions[b] ?: return false
        return kotlin.math.abs(posA.first - posB.first) <= 1 &&
            kotlin.math.abs(posA.second - posB.second) <= 1.0
    }
    if (!adjacentOrSame(extraDec.first, particleDec.first)) {
        return word
    }
    if (!adjacentOrSame(extraDec.second, particleDec.second)) {
        return word
    }
    val candidate = stem + particle
    return if (isParticleSegmentedWord(candidate)) {
        candidate
    } else {
        word
    }
}

/**
 * 붙여 친 두 단어로 나눠지는 말의 마지막 음절 모음을
 * 옆 키로 잘못 누른 입력을 고칩니다.
 * 예: 플레이수 -> 플레이스 (플레이+수)
 *
 * 나눠지는 말은 아래 보호 검사에서 제대로 친 말로 보고
 * 그대로 두므로, 마지막 음절 모음 하나만 옆 모음으로
 * 바꿔 사전에 통째로 있는 단어가 될 때만 먼저 봅니다.
 * 후보가 사전 단어 두 개로 나눠지는 경우까지 인정하면
 * 제대로 친 플레이스가 플레이수(플레이+수)로 바뀌는
 * 반대 오교정이 생기므로, 후보는 사전에 통째로 있을
 * 때만 인정하고 하나로 좁혀질 때만 바꿉니다. 원래 말이
 * 사전에 통째로 있으면 보지 않고, 두 글자 말도 보지
 * 않습니다. 검사는 마지막 음절 모음 교환 세 개 남짓이라
 * 확정 순간에도 키 반응을 늦추지 않습니다.
 */
private fun segmentedFinalVowelSwapCorrection(
    word: String
): String {
    if (word.length < 3) return word
    if (word in koDict || word in exactProtectedWords ||
        isEndingForm(word)
    ) {
        return word
    }
    if (!isSegmentedDictWord(word)) return word
    val last = HangulComposer.decompose(word.last()) ?: return word
    val adjacentVowelSwap = mapOf(
        "ㅔ" to listOf("ㅣ", "ㅐ"), "ㅣ" to listOf("ㅔ", "ㅏ"),
        "ㅐ" to listOf("ㅔ"),
        "ㅡ" to listOf("ㅜ", "ㅏ", "ㅗ"), "ㅜ" to listOf("ㅡ", "ㅗ"),
        "ㅏ" to listOf("ㅓ", "ㅡ", "ㅣ"), "ㅓ" to listOf("ㅏ"),
        "ㅗ" to listOf("ㅡ", "ㅜ")
    )
    val found = mutableSetOf<String>()
    for (swap in adjacentVowelSwap[last.second].orEmpty()) {
        val candidate = word.dropLast(1) + HangulComposer.compose(
            last.first, swap, last.third
        )
        if (candidate != word && candidate in koDict) {
            found.add(candidate)
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 한 글자+사전 말로 나눠지는 말의 모음 하나를 옆 모음으로
 * 잘못 누른 입력을 고칩니다.
 * 예: 거것도 -> 그것도 (거+것도), 거게다가 -> 거기다가
 * (거+게다가)
 *
 * 나눠지는 말은 보호 검사에서 제대로 친 말로 보고 그대로
 * 두므로, 아래 조건을 모두 만족할 때만 먼저 봅니다.
 * - 세 글자 이상이고 사전에 통째로 있는 말은 제외합니다.
 * - 첫 글자가 사전 말이고 나머지도 사전 말인, 한 글자
 *   앞말로 나눠지는 말만 봅니다. 플레이수처럼 앞말이
 *   긴 말은 segmentedFinalVowelSwapCorrection이 봅니다.
 * - 모음 하나만 옆 모음으로 바꿉니다. ㅓ와 ㅡ도 위아래로
 *   붙은 키라 여기서만 함께 봅니다(거 -> 그). 일반 옆
 *   모음 교환까지 넓히면 제대로 친 말이 바뀔 수 있습니다.
 * - 후보가 사전에 통째로 있거나, 두 글자 이상 어간으로
 *   나눠지거나, 두 글자 이상 어간에 조사가 붙은 형태일
 *   때만 인정합니다. 그게다가(그+게다가)처럼 한 글자
 *   앞말로만 나눠지는 후보는 인정하지 않아, 거게다가가
 *   그게다가로 바뀌지 않습니다.
 * - 그런 후보가 하나로 좁혀질 때만 바꿉니다. 더그게
 *   (더+그게)는 후보가 없어 그대로 둡니다. 더 그게로
 *   제대로 친 말일 수 있기 때문입니다.
 * 검사는 음절 수의 세 배 남짓 사전 조회라 확정 순간에도
 * 키 반응을 늦추지 않습니다.
 */
private fun segmentedAnyVowelSwapCorrection(
    word: String
): String {
    if (word.length < 3) return word
    if (word in koDict || word in exactProtectedWords ||
        isEndingForm(word)
    ) {
        return word
    }
    if (isWeird(word)) return word
    val first = word.substring(0, 1)
    if (first !in koDict && first !in exactProtectedWords) {
        return word
    }
    if (word.substring(1) !in koDict) return word
    // 됐으로처럼 어간+조사로 제대로 친 말은 보지 않습니다.
    if (word.substring(1) in setOf(
            "에서", "으로", "에게", "한테",
            "부터", "까지", "처럼", "보다"
        )
    ) {
        return word
    }
    fun longerStem(candidate: String): Boolean {
        if (candidate in koDict) return true
        for (i in 2 until candidate.length) {
            val head = candidate.substring(0, i)
            if ((head in koDict || head in exactProtectedWords) &&
                candidate.substring(i) in koDict
            ) {
                return true
            }
        }
        if (candidate.length >= 3 &&
            candidate.takeLast(1) in particles
        ) {
            val stem = candidate.dropLast(1)
            // 어간이 사전에 통째로 있을 때만 인정합니다.
            // 나눠지는 어간까지 인정하면 그게다가가
            // 그게더가(그게+더+가)로 바뀝니다.
            if (stem.length >= 2 &&
                (stem in koDict || stem in exactProtectedWords)
            ) {
                return true
            }
        }
        val twoCharParticles = setOf(
            "에서", "으로", "에게", "한테",
            "부터", "까지", "처럼", "보다"
        )
        if (candidate.length >= 4 &&
            candidate.takeLast(2) in twoCharParticles
        ) {
            val stem = candidate.dropLast(2)
            // 어간이 사전에 통째로 있을 때만 인정합니다.
            // 나눠지는 어간까지 인정하면 그게다가가
            // 그게더가(그게+더+가)로 바뀝니다.
            if (stem.length >= 2 &&
                (stem in koDict || stem in exactProtectedWords)
            ) {
                return true
            }
        }
        return false
    }
    val adjacentVowelSwap = mapOf(
        "ㅔ" to listOf("ㅣ", "ㅐ"), "ㅣ" to listOf("ㅔ", "ㅏ"),
        "ㅐ" to listOf("ㅔ"),
        "ㅡ" to listOf("ㅜ", "ㅏ", "ㅗ", "ㅓ"),
        "ㅜ" to listOf("ㅡ", "ㅗ"),
        "ㅏ" to listOf("ㅓ", "ㅡ", "ㅣ"), "ㅓ" to listOf("ㅏ", "ㅡ"),
        "ㅗ" to listOf("ㅡ", "ㅜ")
    )
    val found = mutableSetOf<String>()
    for (pos in word.indices) {
        val dec = HangulComposer.decompose(word[pos]) ?: continue
        for (swap in adjacentVowelSwap[dec.second].orEmpty()) {
            val candidate = word.substring(0, pos) +
                HangulComposer.compose(dec.first, swap, dec.third) +
                word.substring(pos + 1)
            if (candidate != word && longerStem(candidate)) {
                found.add(candidate)
                if (found.size > 1) return word
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 조사 앞 어간에 모음 키가 하나 더 눌려 받침이 다음
 * 음절 초성으로 풀린 입력을 고칩니다.
 * 예: 내여기을 -> 내역을 (역의 ㄱ 뒤에 ㅣ가 더 눌려
 * 여기+을이 됐습니다)
 *
 * 내여기을은 내+여기+을로 나눠져 보호 검사에서 제대로
 * 친 말로 보므로, 아래 조건을 모두 만족할 때만 먼저
 * 봅니다.
 * - 네 글자 이상이고 한 글자 조사로 끝나며, 사전에
 *   통째로 있는 말은 제외합니다.
 * - 조사 앞 어간이 사전에 통째로 있지 않고 사전 단어
 *   두 개로만 나눠집니다. 어간이 사전 말이면(다르다가의
 *   다르다, 아니에서의 아니) 제대로 친 말로 보고
 *   건드리지 않습니다. 어간이 나눠지지도 않으면 보호
 *   검사에 걸리지 않아 기존 키 빼기 교정이 봅니다.
 * - 조사 음절보다 앞의 모음 키 하나만 빼고, 그 앞 키는
 *   자음, 그 앞은 모음이라 뺀 모음의 초성이 앞 음절
 *   받침으로 돌아가는 자리만 봅니다. 조사 음절 안의
 *   모음(으로의 ㅗ)을 빼면 가능으로 -> 가능을처럼
 *   제대로 친 말이 바뀌어 제외합니다.
 * - 후보 어간이 사전에 통째로 있고 조사 형태가 받침과
 *   맞으며, 그런 후보가 하나로 좁혀질 때만 바꿉니다.
 * 숫자가 섞인 입력은 보지 않습니다. 검사는 키 수만큼의
 * 사전 조회라 확정 순간에도 키 반응을 늦추지 않습니다.
 */
private fun extraVowelBeforeParticleCorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length < 4 || isWeird(word)) return word
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords || isEndingForm(word)
    ) {
        return word
    }
    if (word.takeLast(1) !in setOf("이", "은", "는", "을", "를")) {
        return word
    }
    val stem = word.dropLast(1)
    if (stem.length < 3 || stem in koDict ||
        stem in exactProtectedWords ||
        !isSegmentedDictWord(stem)
    ) {
        return word
    }
    if (presses.any { it.length != 1 || it[0] !in 'ㄱ'..'ㅣ' }) {
        return word
    }
    val vowels = setOf("ㅏ", "ㅓ", "ㅗ", "ㅜ", "ㅡ", "ㅣ", "ㅐ", "ㅔ")
    val lastPressCount =
        HangulComposer.pressesFor(word.takeLast(1)).size
    val found = mutableSetOf<String>()
    for (i in 2 until presses.size - lastPressCount) {
        if (presses[i] !in vowels) continue
        if (presses[i - 1] in vowels) continue
        if (presses[i - 2] !in vowels) continue
        val candidatePresses = presses.toMutableList()
        candidatePresses.removeAt(i)
        val candidate = composePresses(candidatePresses)
        if (candidate != word &&
            candidate.length == word.length - 1 &&
            candidate.takeLast(1) == word.takeLast(1) &&
            candidate.dropLast(1) in koDict &&
            hasCorrectParticleForm(candidate)
        ) {
            found.add(candidate)
            if (found.size > 1) return word
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 이 음절이 하나 더 낀 입력을 고칩니다.
 * 예: 확인이하는 -> 확인하는
 *
 * 확인이하는은 확인+이하+는으로 나눠져 보호 검사에서
 * 제대로 친 말로 보므로, 아래 조건을 모두 만족할 때만
 * 먼저 봅니다.
 * - 네 글자 이상이고 사전에 통째로 있는 말은 제외하며,
 *   원래 말이 사전 단어 두 개로 나눠지거나 조사 붙은
 *   형태로 인식되는 경우만 봅니다.
 * - 이 앞에 두 음절 이상, 뒤에 두 음절 이상이 있습니다.
 *   확인이처럼 이가 마지막인 말은 조사일 수 있어
 *   건드리지 않습니다.
 * - 이를 뺀 후보가 사전에 통째로 있을 때만 인정합니다.
 *   사람이하는처럼 이를 빼도 사전 말이 되지 않는 말은
 *   그대로 둡니다. 후보가 하나로 좁혀질 때만 바꿉니다.
 * 검사는 음절 수만큼의 사전 조회라 확정 순간에도 키
 * 반응을 늦추지 않습니다.
 */
private fun extraIeungSyllableCorrection(word: String): String {
    if (word.length < 4 || isWeird(word)) return word
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords || isEndingForm(word)
    ) {
        return word
    }
    if (!isSegmentedDictWord(word) &&
        !isParticleSegmentedWord(word)
    ) {
        return word
    }
    val found = mutableSetOf<String>()
    for (i in 2 until word.length - 2) {
        if (word[i] != '이') continue
        val candidate = word.substring(0, i) + word.substring(i + 1)
        if (candidate in koDict) {
            found.add(candidate)
            if (found.size > 1) return word
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 두 글자 말에서 ㅏ 대신 옆 키 ㅣ를 눌러야 했던 입력을
 * 고칩니다. 예: 확안 -> 확인, 사잔 -> 사진
 *
 * ㅏ와 ㅣ는 나란히 붙은 키지만, 두 글자 말 전체에
 * 허용하면 거가(거+가)가 거기가 됩니다. 아래 조건을
 * 모두 만족할 때만 바꿉니다.
 * - 원래 말이 사전 말·나눠지는 말·조사 붙은 말이
 *   아닙니다. 제대로 친 사전 단어는 건드리지 않습니다.
 * - 첫 글자가 사전 말이 아니고 둘째 글자가 조사가
 *   아닙니다.
 * - ㅏ 하나만 ㅣ로 바꾼 후보가 사전에 통째로 있고,
 *   하나로 좁혀질 때만 바꿉니다.
 * 검사는 키 수만큼의 사전 조회라 확정 순간에도 키
 * 반응을 늦추지 않습니다.
 */
private fun adjacentAtoICorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length != 2 || isWeird(word)) return word
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords ||
        isSegmentedDictWord(word) || isParticleSegmentedWord(word)
    ) {
        return word
    }
    if (word.substring(0, 1) in koDict ||
        word.substring(0, 1) in exactProtectedWords
    ) {
        return word
    }
    if (word.takeLast(1) in particles) return word
    val found = mutableSetOf<String>()
    for (i in presses.indices) {
        if (presses[i] != "ㅏ") continue
        val candidatePresses = presses.toMutableList()
        candidatePresses[i] = "ㅣ"
        val candidate = composePresses(candidatePresses)
        if (candidate != word && candidate.length == 2 &&
            candidate in koDict
        ) {
            found.add(candidate)
            if (found.size > 1) return word
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 맨 앞 낱자 자음이 앞 음절 받침으로 남고 그 앞 음절이
 * 통째로 빠진 입력을 고칩니다.
 * 예: 몇명 ㄴ지 -> 몇명 인지 (인지의 ㅇㅣ가 빠지고
 * 받침 ㄴ만 낱자로 남았습니다)
 *
 * - 맨 앞 글자가 받침으로 쓸 수 있는 낱자 자음이고,
 *   나머지는 낱자가 섞이지 않은 음절만 봅니다.
 * - ㅇ에 단모음을 붙이고 낱자를 받침으로 넣은 후보가
 *   사전에 통째로 있을 때만 인정합니다. ㅋ보드처럼
 *   후보가 사전에 없는 말은 기존 교정이 그대로 봅니다.
 * - 그런 후보가 하나로 좁혀질 때만 바꿉니다.
 * 검사는 단모음 여덟 개만큼의 사전 조회라 확정
 * 순간에도 키 반응을 늦추지 않습니다.
 */
private fun strayInitialBatchimCorrection(word: String): String {
    if (word.length < 2) return word
    val first = word.first().toString()
    if (first !in setOf(
            "ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄹ", "ㅁ", "ㅂ", "ㅅ",
            "ㅆ", "ㅇ", "ㅈ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"
        )
    ) {
        return word
    }
    val rest = word.substring(1)
    if (isWeird(rest)) return word
    val found = mutableSetOf<String>()
    for (vowel in listOf("ㅏ", "ㅓ", "ㅗ", "ㅜ", "ㅡ", "ㅣ", "ㅐ", "ㅔ")) {
        val candidate = HangulComposer.compose("ㅇ", vowel, first) +
            rest
        if (candidate in koDict) {
            found.add(candidate)
            if (found.size > 1) return word
        }
    }
    return if (found.size == 1) found.first() else word
}

/** 후보가 사전에 통째로 있거나 사전 단어 두 개로 나뉘는지 봅니다. */
private fun isStronglyRecognized(candidate: String): Boolean =
    candidate in koDict || candidate in exactProtectedWords ||
        candidate in wholeOnlyProtectedWords ||
        isSegmentedDictWord(candidate)

/**
 * 조사 붙은 후보의 조사 형태가 어간 받침과 맞는지 봅니다.
 * 예: 추가를(추가+를)은 받침이 없어 를이 맞아 인정하고,
 * 자동로(자동+로)는 받침 뒤라 으로여야 해 제외합니다.
 * 자도으로를 키 하나 빼기로 자동로로 고치면 안 되기
 * 때문입니다.
 */
private fun hasCorrectParticleForm(candidate: String): Boolean {
    if (!isParticleSegmentedWord(candidate)) return false
    val twoCharParticles = setOf(
        "에서", "에게", "한테", "부터", "까지", "처럼", "보다"
    )
    if (candidate.length >= 4 &&
        candidate.takeLast(2) in twoCharParticles
    ) {
        return true
    }
    if (candidate.length >= 4 && candidate.takeLast(2) == "으로") {
        val dec = HangulComposer.decompose(
            candidate[candidate.length - 3]
        ) ?: return false
        return dec.third.isNotEmpty() && dec.third != "ㄹ"
    }
    if (candidate.length >= 3 &&
        candidate.takeLast(1) in particles
    ) {
        val dec = HangulComposer.decompose(
            candidate[candidate.length - 2]
        ) ?: return false
        val hasBatchim = dec.third.isNotEmpty()
        return when (candidate.takeLast(1)) {
            "이", "은", "을", "과" -> hasBatchim
            "가", "는", "를", "와" -> !hasBatchim
            "로" -> !hasBatchim || dec.third == "ㄹ"
            else -> true
        }
    }
    return false
}

/**
 * ㅇ 받침 뒤에 ㅇ 초성 음절이 이어져 ㅇ 키가 두 번
 * 눌려야 하는 자리에서 한 번만 눌린 입력을 고칩니다.
 * 예: 명려어 -> 명령어, 명려어를 -> 명령어를
 *
 * - 세 글자 이상, 낱자가 섞이지 않은 말만 봅니다.
 *   두 글자 말(서인 -> 성인 같은 경우)은 맥락 없이
 *   고치지 않는 기존 경계를 유지합니다.
 * - 누른 ㅇ 자리 앞에 ㅇ를 하나 끼워 넣은 후보만 봅니다.
 *   앞 음절에 이미 받침이 있으면 낱자가 섞인 후보가 돼
 *   제외되므로, 제대로 친 명령어 같은 말은 바뀌지
 *   않습니다. 원래 말이 사전 말·나눠지는 말·조사 붙은
 *   말이면 보지 않습니다.
 * - 후보가 사전 말·나눠지는 말이거나 조사 형태가 맞는
 *   조사 붙은 말이고, 하나로 좁혀질 때만 바꿉니다.
 * 검사는 ㅇ 키 자리만큼의 사전 조회라 확정 순간에도
 * 키 반응을 늦추지 않습니다.
 */
private fun missingIeungBatchimCorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length < 3 || isWeird(word)) return word
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords ||
        isSegmentedDictWord(word) || isParticleSegmentedWord(word) ||
        isNeunjiDeunjiForm(word) || isRiEndingForm(word) ||
        isEndingForm(word)
    ) {
        return word
    }
    val found = mutableSetOf<String>()
    for (i in 1 until presses.size) {
        if (presses[i] != "ㅇ") continue
        val candidatePresses = presses.toMutableList()
        candidatePresses.add(i, "ㅇ")
        val candidate = composePresses(candidatePresses)
        if (candidate != word && candidate.length == word.length &&
            !isWeird(candidate) &&
            (isStronglyRecognized(candidate) ||
                hasCorrectParticleForm(candidate) ||
                isCompoundEndingCandidate(candidate) ||
                isOneSyllableParticleForm(candidate))
        ) {
            found.add(candidate)
            if (found.size > 1) return word
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * ㄹ 받침으로 끝나는 사전 어간 뒤에 리가 붙은 말의
 * 어간입니다. 예: 만들리 -> 만들
 *
 * 만들리 자체가 미래 활용형일 수 있어 자동 교체하지
 * 않고, 추천 줄 후보로만 씁니다. 어간이 사전에 있고
 * 두 글자 이상이며 ㄹ 받침으로 끝날 때만 인정합니다.
 * 들리처럼 사전에 통째로 있는 말은 어간을 돌려주지
 * 않습니다.
 */
private fun riStem(word: String): String? {
    if (word.length < 3 || !word.endsWith("리") || isWeird(word)) {
        return null
    }
    // 만+들리처럼 사전 단어 두 개로 나눠지는 말이어도
    // 어간 후보는 봅니다. 사전에 통째로 있거나 조사
    // 붙은 말만 제외합니다.
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords ||
        isParticleSegmentedWord(word)
    ) {
        return null
    }
    val stem = word.dropLast(1)
    if (stem.length < 2 || stem !in koDict) return null
    val dec = HangulComposer.decompose(stem.last()) ?: return null
    return if (dec.third == "ㄹ") stem else null
}

/**
 * ㄹ 받침 사전 어간 뒤 리 활용형인지 봅니다.
 * 예: 만들리, 만들리라, 만들리면, 만들리니, 만들리요
 *
 * 제대로 친 활용형이 옆 모음 교환으로 만들리만·
 * 만들아니처럼 바뀌지 않게 보호합니다. 어간 조건은
 * riStem과 같습니다.
 */
private fun isRiEndingForm(word: String): Boolean {
    if (riStem(word) != null) return true
    for (ending in listOf("리라", "리면", "리니", "리요", "리다")) {
        if (!word.endsWith(ending)) continue
        val stem = word.dropLast(ending.length)
        if (stem.length < 2 || stem !in koDict) continue
        val dec = HangulComposer.decompose(stem.last()) ?: continue
        if (dec.third == "ㄹ") return true
    }
    return false
}

/**
 * 사전 어간(두 글자 이상) 뒤에 동사 어미가 붙은 형태인지
 * 봅니다. 예: 만들+고, 오타+나면, 조합+해서, 확인+하지,
 * 확인+하면서, 만들+지만, 폴더만들+고
 *
 * 사전에 통째로 없는 활용형이 옆 모음 교환·순서 바꾸기
 * 후보로 바뀌지 않게 원래 말 보호에만 씁니다. 후보를
 * 인정하는 쪽까지 넓히면 오타 입력이 어간+어미 형태의
 * 후보로 바뀌어, 끝 낱자를 떼어 낸 말 인정에만 함께
 * 씁니다. 어간은 사전 단어이거나 사전 단어 두 개를
 * 붙여 친 말이어야 합니다.
 */
private fun isEndingForm(word: String): Boolean {
    if (word in commonVerbForms) return true
    if (word.length < 3 || isWeird(word)) return false
    for (ending in verbEndings) {
        if (!word.endsWith(ending)) continue
        val stem = word.dropLast(ending.length)
        if (stem.length < 2) continue
        if (stem in koDict || stem in exactProtectedWords ||
            stem in wholeOnlyProtectedWords ||
            isSegmentedDictWord(stem)
        ) {
            return true
        }
    }
    // 해주거나·보여주는·알려주거나처럼 보조용언 어간
    // (-어/아 주-) 뒤에 어미가 붙은 형태도 제대로 친
    // 말로 봅니다. 이 꼴이 없어 해주거나 -> 해줘내,
    // 해주고 -> 해죽고, 해주는 -> 해줘는처럼 제대로 친
    // 말이 바뀌었습니다. 어간 인정은 isAuxiliaryJuStem의
    // 좁은 조건을 따릅니다.
    for (ending in auxiliaryJuEndings) {
        if (!word.endsWith(ending)) continue
        if (isAuxiliaryJuStem(word.dropLast(ending.length))) {
            return true
        }
    }
    return false
}

/**
 * 보조용언 어간(-어/아 주-)인지 봅니다. 예: 해주, 보여주,
 * 알려주
 *
 * 주는 사전 부품으로 넣으면 주거나·주자 같은 형태까지
 * 나눠 보게 돼 넣지 않고, 주 앞부분이 사전·보호 말로
 * 인정되거나 앞부분+줘·앞부분+주세요가 사전에 있을 때만
 * 어간으로 인정합니다(해는 사전 말, 보여줘는 사전 말,
 * 알려는 통째 보호 말). 주 앞 음절은 받침 없는
 * -어/아 꼴이어야 합니다. 검사는 사전 조회 몇 번이라
 * 확정 순간에도 키 반응을 늦추지 않습니다.
 */
private fun isAuxiliaryJuStem(stem: String): Boolean {
    if (stem.length < 2 || !stem.endsWith("주")) return false
    val head = stem.dropLast(1)
    val dec = HangulComposer.decompose(head.last()) ?: return false
    if (dec.third.isNotEmpty()) return false
    if (dec.second !in setOf(
            "ㅏ", "ㅓ", "ㅐ", "ㅔ", "ㅗ", "ㅜ",
            "ㅑ", "ㅕ", "ㅛ", "ㅠ", "ㅒ", "ㅖ"
        )
    ) {
        return false
    }
    return head in koDict || head in exactProtectedWords ||
        head in wholeOnlyProtectedWords ||
        isSegmentedDictWord(head) ||
        head + "줘" in koDict ||
        head + "줘" in wholeOnlyProtectedWords ||
        head + "주세요" in koDict
}

// 보조용언 어간 뒤에 붙는 어미입니다. 원래 말 보호에만
// 씁니다.
private val auxiliaryJuEndings = listOf(
    "거나", "든지", "면서", "지만", "거든", "더라", "도록",
    "려고", "라고", "세요", "네요", "군요", "지",
    "네", "죠", "는", "던", "게", "자"
)

private val verbEndings = listOf(
    "고", "면", "나면", "해서", "하면", "하고", "하지",
    "해줘", "서", "하며", "하지만", "하니까",
    "하는데", "하거나", "하든지", "하더라", "하네요",
    "하죠", "하군요", "하라고", "하려고", "하도록",
    "하세요", "하면서", "하거든", "하더니", "하는",
    "하던", "하네", "하군", "죠", "려고", "도록", "네",
    "군요", "거나", "든지", "더라", "지만", "면서",
    "거든", "더니", "던", "라고", "까요", "네요",
    // 생기게·줄게처럼 어간 뒤에 -게가 붙은 형태도 제대로
    // 친 말로 봅니다. 어간이 사전 말일 때만이라 아무 말이나
    // 이 형태로 인정되지는 않습니다.
    "게",
    // 신청하자·알려주고·적용하는것이처럼 사전 어간 뒤에
    // -하자·-주고·-하는것이 꼴이 붙은 형태도 제대로 친
    // 말로 봅니다. 이 꼴이 없어 신청하자 -> 신청여자,
    // 확인하자 -> 확인여자처럼 제대로 친 말이 바뀌었고,
    // 산청하자·아려주고·적용하느느것이 후보를 인정할
    // 기준도 없었습니다. 어간이 사전 말일 때만입니다.
    "하자", "주고", "주자",
    "하는것이", "하는것도", "하는것을", "하는것은",
    "하는것만", "하는것", "하는거야", "하는건",
    "한것이", "한것도", "한것을", "한것은",
    "할것이", "할것도", "할것을", "할것은"
)

/**
 * 교정 후보로 인정하는 복합 어미 형태인지 봅니다.
 * 예: 신청+하자, 알려+주고, 적용+하는것이
 *
 * isEndingForm 전체를 후보 인정에 쓰면 죠·네요 같은 짧은
 * 어미 후보까지 인정돼 줄여요 -> 줄여죠, 보여주세요 ->
 * 보여줘네요처럼 제대로 친 말이 바뀝니다. 그래서 후보
 * 인정은 -하자·-주고·-하는것이 꼴만으로 좁힙니다.
 * 어간은 사전 단어이거나 사전 단어 두 개를 붙여 친
 * 말이어야 합니다.
 */
private fun isCompoundEndingCandidate(candidate: String): Boolean {
    if (candidate.length < 3 || isWeird(candidate)) return false
    val endings = listOf(
        "하자", "주고", "주자",
        "하는것이", "하는것도", "하는것을", "하는것은",
        "하는것만", "하는것", "하는거야", "하는건",
        "한것이", "한것도", "한것을", "한것은",
        "할것이", "할것도", "할것을", "할것은"
    )
    for (ending in endings) {
        if (!candidate.endsWith(ending)) continue
        val stem = candidate.dropLast(ending.length)
        if (stem.length < 2) continue
        if (stem in koDict || stem in exactProtectedWords ||
            stem in wholeOnlyProtectedWords ||
            isSegmentedDictWord(stem)
        ) {
            return true
        }
    }
    // 보조용언 어간 뒤 어미 형태도 후보로 인정합니다.
    // 예: 하주거나 -> 해주거나(ㅏ 대신 위 칸 ㅐ),
    // 아려주거나 -> 알려주거나. 후보 인정은 어미를
    // 좁혀 죠·네요·요 같은 짧은 어미는 빼고, 어간은
    // isAuxiliaryJuStem 조건을 따릅니다. 원래 말이
    // 제대로 친 형태이면 isEndingForm 보호에서 먼저
    // 돌아가므로 바뀌지 않습니다.
    val auxiliaryEndings = listOf(
        "거나", "든지", "면서", "지만", "고", "면", "는",
        "지", "게", "도록", "려고"
    )
    for (ending in auxiliaryEndings) {
        if (!candidate.endsWith(ending)) continue
        if (isAuxiliaryJuStem(candidate.dropLast(ending.length))) {
            return true
        }
    }
    return false
}

/**
 * 통째로만 보호하는 말 뒤에 조사가 붙은 형태인지 봅니다.
 * 예: 이거+도, 저거+는, 알려+도
 *
 * 원래 말 보호에만 씁니다. 후보 인정(isParticleSegmentedWord)
 * 까지 넓히면 줄여요 -> 줄여와, 즐거운 -> 즐겨은처럼
 * 제대로 친 말이 후보로 바뀝니다.
 */
private fun isWholeOnlyParticleForm(word: String): Boolean {
    if (word.length < 3 || isWeird(word)) return false
    // v2.30: 두 글자 이상 조사(에게·에서·으로…)와 거기에 도·만이
    // 붙은 꼴도 보호합니다. 예: 모두에게, 아무에게도, 이후에도
    val multiParticles = listOf(
        "에게도", "에게만", "에게", "한테도", "한테", "에서도", "에서만",
        "에서", "으로도", "으로", "부터는", "부터", "까지는", "까지",
        "처럼은", "처럼", "보다는", "보다", "에도", "에만"
    )
    for (suffix in multiParticles) {
        if (!word.endsWith(suffix)) continue
        val stem = word.dropLast(suffix.length)
        if (stem.length >= 2 &&
            (stem in koDict || stem in exactProtectedWords ||
                stem in wholeOnlyProtectedWords || isSegmentedDictWord(stem))
        ) {
            return true
        }
    }
    if (word.takeLast(1) !in particles) return false
    return word.dropLast(1) in wholeOnlyProtectedWords
}

/**
 * 키 하나만 옆 키로 잘못 누른 입력을 고칩니다.
 * 예: 녕령어 -> 명령어 (ㄴ 대신 옆 키 ㅁ),
 * 난들려고 -> 만들려고, 있었으년 -> 있었으면 (ㄴ 대신 ㅁ)
 *
 * 일반 교정은 세 글자 말의 첫 키 교환을 보지 않고,
 * 후보가 수만 개로 늘어 40ms 마감에 걸릴 수 있습니다.
 * 실제로 붙은 키 하나만 바꾼 후보를 먼저 봅니다.
 * - 세 글자 이상만 봅니다. 두 글자 말(수장·전화)은
 *   맥락 없이 고치지 않는 기존 경계를 유지합니다.
 * - 후보가 사전에 통째로 있거나 사전 단어 두 개로
 *   나눠질 때만 인정합니다. 조사만 붙은 후보까지
 *   인정하면 세타끼가 세탁기 대신 세탁이(세탁+이)로
 *   바뀝니다.
 * - 그런 후보가 하나로 좁혀질 때만 바꿉니다. 원래 말이
 *   사전 말·나눠지는 말·조사 붙은 말이면 위 보호
 *   검사에서 이미 돌아가므로 제대로 친 말은 바뀌지
 *   않습니다. 모여줘는 사전에 통째로 있어 보호되고
 *   보여줘로 바뀌지 않습니다.
 * 검사는 키 수의 여덟 배 남짓 사전 조회라 확정 순간에도
 * 키 반응을 늦추지 않습니다.
 */
private fun adjacentPressSwapCorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length < 3 || isWeird(word)) return word
    val found = mutableSetOf<String>()
    for (i in presses.indices) {
        val pos = keyPositions[presses[i]] ?: continue
        for ((key, other) in keyPositions) {
            if (key == presses[i]) continue
            if (kotlin.math.abs(pos.first - other.first) > 1 ||
                kotlin.math.abs(pos.second - other.second) > 1.0
            ) continue
            val candidatePresses = presses.toMutableList()
            candidatePresses[i] = key
            val candidate = composePresses(candidatePresses)
            if (candidate != word &&
                candidate.length == word.length &&
                !isWeird(candidate) &&
                (isStronglyRecognized(candidate) ||
                    isCompoundEndingCandidate(candidate))
            ) {
                found.add(candidate)
                if (found.size > 1) return word
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 키 하나가 더 눌린 입력을 고칩니다.
 * 예: 여해으동영상 -> 여행동영상 (ㅡ가 더 눌림),
 * 추가르루 -> 추가를 (ㅜ가 더 눌림),
 * 로그이느하면 -> 로그인하면 (ㅡ가 더 눌림)
 *
 * 긴 말은 일반 교정이 키 수 제한(14개)에 걸려 보지
 * 못하고, 짧은 말도 후보가 수만 개로 늘어 40ms 마감에
 * 걸릴 수 있습니다. 키 하나만 빼는 후보를 먼저 봅니다.
 * - 세 글자 이상만 보고, 첫 키는 빼지 않습니다. 첫 키를
 *   빼면 제대로 친 말의 첫 글자가 사라질 수 있습니다.
 * - 후보가 사전 말·나눠지는 말이거나, 조사 형태가
 *   받침과 맞는 조사 붙은 말일 때만 인정합니다.
 *   자동로 같은 형태는 제외해 자도으로 -> 자동으로
 *   일반 교정을 가리지 않습니다.
 * - 그런 후보가 하나로 좁혀질 때만 바꿉니다.
 * 검사는 키 수만큼의 사전 조회라 확정 순간에도 키
 * 반응을 늦추지 않습니다.
 */
private fun singlePressDeletionCorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length < 3) return word
    val found = mutableSetOf<String>()
    for (i in 1 until presses.size) {
        val candidatePresses = presses.toMutableList()
        candidatePresses.removeAt(i)
        val candidate = composePresses(candidatePresses)
        if (candidate != word && candidate.length >= 2 &&
            !isWeird(candidate) &&
            (isStronglyRecognized(candidate) ||
                hasCorrectParticleForm(candidate) ||
                isCompoundEndingCandidate(candidate) ||
                isOneSyllableParticleForm(candidate))
        ) {
            found.add(candidate)
            if (found.size > 1) return word
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 옆 모음 교환 하나에 키 하나가 더 눌린 입력을 고칩니다.
 * 예: 가보누틀 -> 기본틀 (ㅏ를 ㅣ로, 더 눌린 ㅜ 제거)
 *
 * 일반 교정으로 보면 두 단계 후보가 수만 개로 늘어
 * 40ms 마감에 걸릴 수 있습니다. 모음 교환과 키 빼기
 * 조합만 먼저 봅니다.
 * - 네 글자 이상, 낱자가 섞이지 않은 말만 봅니다.
 * - 첫 키는 빼지 않고, 바꾼 키 자체를 빼는 경우는
 *   키 하나 빼기와 같아 보지 않습니다.
 * - 후보 인정 조건은 singlePressDeletionCorrection과
 *   같고, 하나로 좁혀질 때만 바꿉니다.
 * 검사는 키 수의 제곱 남짓 사전 조회라 확정 순간에도
 * 키 반응을 늦추지 않습니다.
 */
private fun vowelSwapDeletionCorrection(
    word: String,
    presses: List<String>
): String {
    if (word.length < 4 || isWeird(word)) return word
    val adjacentVowelSwap = mapOf(
        "ㅔ" to listOf("ㅣ", "ㅐ"), "ㅣ" to listOf("ㅔ", "ㅏ"),
        "ㅐ" to listOf("ㅔ"),
        "ㅡ" to listOf("ㅜ", "ㅏ", "ㅗ"), "ㅜ" to listOf("ㅡ", "ㅗ"),
        "ㅏ" to listOf("ㅓ", "ㅡ", "ㅣ"), "ㅓ" to listOf("ㅏ"),
        "ㅗ" to listOf("ㅡ", "ㅜ")
    )
    val found = mutableSetOf<String>()
    for (swapIndex in presses.indices) {
        for (swap in adjacentVowelSwap[presses[swapIndex]].orEmpty()) {
            val swapped = presses.toMutableList()
            swapped[swapIndex] = swap
            for (deleteIndex in 1 until swapped.size) {
                if (deleteIndex == swapIndex) continue
                val candidatePresses = swapped.toMutableList()
                candidatePresses.removeAt(deleteIndex)
                val candidate = composePresses(candidatePresses)
                if (candidate != word && candidate.length >= 2 &&
                    !isWeird(candidate) &&
                    (isStronglyRecognized(candidate) ||
                        hasCorrectParticleForm(candidate) ||
                        isCompoundEndingCandidate(candidate) ||
                        isOneSyllableParticleForm(candidate))
                ) {
                    found.add(candidate)
                    if (found.size > 1) return word
                }
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 두 글자 말에서 첫 글자 받침이 하나 더 붙고 둘째 글자
 * 초성이 옆 키로 잘못 눌린 입력을 고칩니다.
 * 예: 작두 -> 자주 (받침 ㄱ 제거, ㄷ을 옆 키 ㅈ으로)
 *
 * 모음과 첫 글자 초성은 그대로 두고, 둘째 글자에
 * 받침이 없을 때만 봅니다. 모음을 바꾸는 후보를 만들지
 * 않으므로 전화 -> 전혀처럼 제대로 친 짧은 말이
 * 바뀌지 않고, 첫 글자에 받침이 없는 수장·시장·가구도
 * 보지 않습니다. 둘째 글자가 조사인 말(볼이·길이·
 * 손이·봄이·달이·없이)도 보지 않습니다. 명사에 조사가
 * 붙은 제대로 친 말이 보기·기기·소리·다리·어디로
 * 바뀌기 때문입니다. 사전 후보가 하나로 좁혀질 때만
 * 바꿉니다. 후보는 옆 키 열 개 남짓이라 확정 순간에도
 * 키 반응을 늦추지 않습니다.
 */
private fun batchimAdjacentInitialCorrection(
    word: String
): String {
    if (word.length != 2) return word
    if (word[1].toString() in particles) return word
    val first = HangulComposer.decompose(word[0]) ?: return word
    val second = HangulComposer.decompose(word[1]) ?: return word
    if (first.third.isEmpty() || second.third.isNotEmpty()) {
        return word
    }
    val secondPos = keyPositions[second.first] ?: return word
    val found = mutableSetOf<String>()
    for ((key, other) in keyPositions) {
        if (key == second.first) continue
        if (!HangulComposer.isConsonant(key[0])) continue
        if (kotlin.math.abs(secondPos.first - other.first) > 1 ||
            kotlin.math.abs(secondPos.second - other.second) > 1.0
        ) continue
        val candidate = HangulComposer.compose(
            first.first, first.second
        ) + HangulComposer.compose(key, second.second)
        if (candidate != word && candidate in koDict) {
            found.add(candidate)
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 모음 키 하나, 또는 ㅇ으로 시작하는 음절 하나가 빠진
 * 입력인지 봅니다. 자리마다 단모음 하나, 또는 ㅇ+단모음을
 * 끼워 넣어 사전 단어, 사전 단어 두 개, 사전 단어+조사가
 * 되는 후보가 하나뿐일 때만 그 후보를 돌려줍니다.
 * 예: 열려있ㄴㄴ데 -> 열려있는데, 섭쪽 -> 서버쪽,
 *     업그레드 -> 업그레이드 (ㅇㅣ 음절이 통째로 빠짐)
 * 후보 수는 자리 수의 여덟 배 남짓이라 확정 순간에도
 * 키 반응을 늦추지 않고, 후보가 둘 이상이면 바로 멈춥니다.
 */
private fun singleVowelInsertCorrection(
    word: String,
    presses: List<String>
): String {
    // 한 글자 말은 맥락 없이 고치지 않습니다.
    // 예: 낭 뒤에 ㅣ를 넣으면 나이가 되지만, 난·낮·밤 중
    // 어느 쪽인지 알 수 없어 그대로 둡니다.
    if (word.length < 2) return word
    val found = mutableSetOf<String>()
    val vowels = listOf("ㅏ", "ㅓ", "ㅗ", "ㅜ", "ㅡ", "ㅣ", "ㅐ", "ㅔ")
    for (i in 1..presses.size) {
        // ㅐ·ㅔ도 빠질 수 있습니다. 예: 업글이드 -> 업그레이드
        // 후보가 하나로 좁혀질 때만 바꾸므로 제대로 친 말은 그대로 둡니다.
        for (key in vowels) {
            val candidatePresses = presses.toMutableList()
            candidatePresses.add(i, key)
            val candidate = composePresses(candidatePresses)
            if (candidate != word && !isWeird(candidate) &&
                (candidate in koDict ||
                    candidate in exactProtectedWords ||
                    candidate in wholeOnlyProtectedWords ||
                    isSegmentedDictWord(candidate) ||
                    isParticleSegmentedWord(candidate))
            ) {
                found.add(candidate)
                if (found.size > 1) return word
            }
        }
        // ㅇ으로 시작하는 음절이 통째로 빠진 경우입니다.
        // 예: 업그레드 -> 업그레이드 (ㅇㅣ가 빠짐)
        // 두 글자 말은 가드 -> 가이드처럼 제대로 친 말과
        // 헷갈릴 수 있어 세 글자 이상에서만 봅니다.
        if (word.length >= 3) {
            for (key in vowels) {
                val candidatePresses = presses.toMutableList()
                candidatePresses.add(i, "ㅇ")
                candidatePresses.add(i + 1, key)
                val candidate = composePresses(candidatePresses)
                if (candidate != word && !isWeird(candidate) &&
                    (candidate in koDict ||
                        isSegmentedDictWord(candidate) ||
                        isParticleSegmentedWord(candidate))
                ) {
                    found.add(candidate)
                    if (found.size > 1) return word
                }
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/** 끝에 홀로 남은 낱자 하나를 떼어 낸 말입니다. 없으면 null입니다. */
private fun trailingJamoTrimmed(word: String): String? {
    if (word.length < 2) return null
    if (word.last().code !in 0x3131..0x3163) return null
    val trimmed = word.dropLast(1)
    return if (trimmed.isNotEmpty() && !isWeird(trimmed)) trimmed else null
}

/**
 * 앞뒤에 붙어 남은 낱자를 모두 떼어 낸 가운데 말입니다.
 * 예: ㅇ아니ㅇㄴ -> 아니. 가운데에 낱자가 남아 있거나
 * 떼어 낼 낱자가 없으면 null입니다.
 */
private fun strayJamoTrimmed(word: String): String? {
    val core = word.trim { it.code in 0x3131..0x3163 }
    if (core.isEmpty() || core == word || isWeird(core)) return null
    return core
}

/** 후보가 사전 단어 두 개로 나뉘는지 봅니다. 예: 같은+것도, 수정+되면 */
private fun isSegmentedDictWord(candidate: String): Boolean {
    // 뒤쪽이 한 글자여도 봅니다. 예: 서버+쪽
    // 앞쪽이 한 글자 부사여도 봅니다. 예: 더+작게
    // 뒤쪽이 한 글자뿐이면 앞쪽은 두 글자 이상이어야 합니다.
    for (i in 1 until candidate.length) {
        if (i == 1 && candidate.length - i < 2) continue
        if ((candidate.substring(0, i) in koDict ||
                candidate.substring(0, i) in exactProtectedWords) &&
            candidate.substring(i) in koDict
        ) {
            return true
        }
    }
    return false
}

// 한 글자 조사입니다. 사전 단어 뒤에 조사가 붙은 형태는
// 사전에 통째로 없어도 제대로 친 말로 봅니다. 예: 여행+은
private val particles = setOf(
    "은", "는", "이", "가", "을", "를", "의",
    "도", "에", "만", "로", "와", "과", "랑"
)

/**
 * 한 글자 사전 말에 조사가 붙은 두 글자 말인지 봅니다.
 * 예: 탭을, 폰을, 탭이, 폰은
 *
 * 탭·폰을 사전에 넣은 뒤 탭을 -> 탭으로처럼 제대로 친
 * 말이 바뀌지 않게 원래 말 보호에만 씁니다. 후보를
 * 인정하는 쪽(isParticleSegmentedWord)까지 넓히면
 * 고리 -> 갈이(갈+이), 알리 -> 알의(알+의)처럼 제대로
 * 친 말이 후보로 바뀌어, 후보 인정에는 쓰지 않습니다.
 * 조사 형태가 어간 받침과 맞을 때만 인정합니다.
 * 예: 탭를·폰를처럼 형태가 틀린 말은 인정하지 않습니다.
 */
private fun isOneSyllableParticleForm(candidate: String): Boolean {
    if (candidate.length != 2) return false
    if (candidate.takeLast(1) !in particles) return false
    val stem = candidate.dropLast(1)
    if (stem !in koDict && stem !in exactProtectedWords) {
        return false
    }
    val dec = HangulComposer.decompose(stem.last())
        ?: return false
    val hasBatchim = dec.third.isNotEmpty()
    return when (candidate.takeLast(1)) {
        "이", "은", "을", "과" -> hasBatchim
        "가", "는", "를", "와" -> !hasBatchim
        "로" -> !hasBatchim || dec.third == "ㄹ"
        else -> true
    }
}

/** 후보가 사전 단어(또는 사전 단어 두 개)+조사인지 봅니다. */
private fun isParticleSegmentedWord(candidate: String): Boolean {
    if (candidate.length < 3) return false
    if (candidate.takeLast(1) in particles) {
        val stem = candidate.dropLast(1)
        if (stem in koDict || stem in exactProtectedWords ||
            isSegmentedDictWord(stem)) return true
    }
    // -는지 어미도 봅니다. 예: 있는+지, 없는+지
    // 어간(있는·없는)이 사전에 있을 때만 인정합니다.
    // 거ㅜ이ㅆㄴㄴ지처럼 모음이 빠진 뒷말을 고친 후보
    // (있는지)를 인정하는 데 씁니다.
    if (candidate.length >= 3 && candidate.endsWith("는지")) {
        val stem = candidate.dropLast(1)
        if (stem in koDict || stem in exactProtectedWords ||
            isSegmentedDictWord(stem)) return true
    }
    // 에서·으로처럼 두 글자 조사도 봅니다.
    // 예: 서버확인+에서, 자동으로(자동+으로)
    val twoCharParticles = setOf(
        "에서", "으로", "에게", "한테", "부터", "까지", "처럼", "보다"
    )
    if (candidate.length >= 4 &&
        candidate.takeLast(2) in twoCharParticles
    ) {
        val stem = candidate.dropLast(2)
        if (stem in koDict || stem in exactProtectedWords ||
            isSegmentedDictWord(stem)) return true
    }
    // 사전 말 뒤에 붙는 말하기 꼴(-이라더·-이라고 등)도 봅니다.
    // 예: 면세점이라더 (면시점이라더 -> 면세점이라더).
    // 어간이 사전 말일 때만이라 아무 말이나 이 꼴로 인정되지는 않습니다.
    val speechSuffixes = setOf(
        "이라더", "이라던", "이라더니", "이라더라", "이라고",
        "이라는", "이라서", "이라도", "이라면", "이라니", "이라며"
    )
    for (suffix in speechSuffixes) {
        if (candidate.endsWith(suffix)) {
            val stem = candidate.dropLast(suffix.length)
            if (stem in koDict || stem in exactProtectedWords ||
                isSegmentedDictWord(stem)) return true
        }
    }
    return false
}

/**
 * 옆 모음을 여러 번 헷갈리고 낱자가 섞인 입력을 고칩니다.
 *
 * ㅏ/ㅓ, ㅔ/ㅣ, ㅡ/ㅜ는 붙어 있는 키라 한 단어에서 두 번
 * 이상 헷갈릴 수 있습니다. 일반 교정(키 빼기·옆 키·순서
 * 바꾸기 조합)으로 보면 세 번 고쳐야 해 후보가 너무 많아지고
 * 40ms 제한에 걸립니다. 그래서 옆 모음 교환 조합과 키 하나
 * 빼기만으로 후보를 만들고, 사전 단어이거나 사전 단어 두 개,
 * 또는 거기에 조사가 붙은 형태일 때만 인정합니다.
 * 예: 사바허ㅏㄱ인에서 -> 서버확인에서
 *     (ㅏ를 ㅓ로 두 번 바꾸고 낱자를 만든 ㅓ를 빼고 ㅗ를 넣음)
 * 낱자가 섞인 깨진 입력에서만 쓰고, 후보가 하나로 좁혀질
 * 때만 바꿉니다. 제대로 친 단어는 이 경로에 오지 않습니다.
 */
private fun adjacentVowelStrayCorrection(
    word: String,
    presses: List<String>,
    deadline: Long = System.currentTimeMillis() + 40
): String {
    if (!isWeird(word) || word.length < 4) return word
    if (presses.size < 6 || presses.size > 16) return word
    val swap = mapOf(
        "ㅏ" to "ㅓ", "ㅓ" to "ㅏ",
        "ㅔ" to "ㅣ", "ㅣ" to "ㅔ",
        "ㅡ" to "ㅜ", "ㅜ" to "ㅡ"
    )
    val swappable = presses.indices.filter { swap.containsKey(presses[it]) }
    if (swappable.isEmpty() || swappable.size > 12) return word
    val found = mutableSetOf<String>()
    // 교환은 세 번까지만 봅니다. 조사(에서)까지 붙으면 바꿀 수
    // 있는 모음이 7개가 되는데, 전부 조합하면 후보가 폭발하고
    // 예전 상한(6개)에 걸려 사바허ㅏㄱ인에서를 고치지 못했습니다.
    // 키 하나 빼기(안 빼는 경우 포함), 복합모음 첫 키(ㅘ의 ㅗ,
    // ㅝ의 ㅜ) 끼워 넣기만 봅니다. 학인 -> 확인처럼 ㅗ가 빠진 경우입니다.
    // 교환 횟수가 적은 조합부터 봅니다. 마감 시간이 지나도 이미
    // 찾은 후보가 하나뿐이면 그 후보를 씁니다. 예전에는 찾은
    // 후보를 버리고 원래 단어를 돌려줬습니다.
    val masks = (0 until (1 shl swappable.size))
        .filter { Integer.bitCount(it) <= 3 }
        .sortedBy { Integer.bitCount(it) }
    for ((maskIndex, mask) in masks.withIndex()) {
        if (maskIndex % 16 == 0 &&
            System.currentTimeMillis() > deadline
        ) {
            return if (found.size == 1) found.first() else word
        }
        val swapped = presses.toMutableList()
        for ((bit, index) in swappable.withIndex()) {
            if (mask and (1 shl bit) != 0) {
                swapped[index] = swap.getValue(swapped[index])
            }
        }
        for (removeIndex in -1 until swapped.size) {
            val base = if (removeIndex < 0) {
                swapped
            } else {
                swapped.toMutableList().apply { removeAt(removeIndex) }
            }
            val variants = mutableListOf(base)
            for (i in base.indices) {
                when (base[i]) {
                    "ㅏ", "ㅐ" -> variants.add(
                        base.toMutableList().apply { add(i, "ㅗ") }
                    )
                    "ㅓ", "ㅔ" -> variants.add(
                        base.toMutableList().apply { add(i, "ㅜ") }
                    )
                }
            }
            for (variant in variants) {
                val candidate = composePresses(variant)
                if (candidate == word || isWeird(candidate)) continue
                // 조사 형태가 받침과 맞는 후보만 인정합니다.
                // 수동ㅇ로에서 낱자 ㅇ를 빼면 수동로(수동+로)가
                // 되지만 받침 뒤라 으로여야 해 제외하고,
                // 빠진 ㅡ를 끼워 넣는 교정이 수동으로로
                // 고치게 합니다.
                if (candidate in koDict ||
                    isSegmentedDictWord(candidate) ||
                    hasCorrectParticleForm(candidate)
                ) {
                    found.add(candidate)
                    if (found.size > 1) return word
                }
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 같은 자음을 두 번 누른 입력의 다른 해석을 봅니다.
 *
 * 조합기는 받침 뒤 같은 자음을 쌍자음 초성으로 넘겨서
 * 학교(ㅎㅏㄱㄱㅛ)를 하꾜로, 닫다를 다따로 만듭니다.
 * 같은 키 기록은 받침+초성(학+교)으로도, 쌍받침+ㅇ초성
 * (밖+에, 있+어)으로도 읽힐 수 있습니다. 원래 단어가
 * 사전에 없고 다른 해석이 사전(또는 사전+조사)에 있을
 * 때만 그 해석으로 바꿉니다. 시프트로 친 쌍자음은 의도한
 * 입력이라 기록에 같은 단자음 두 번이 없으면 건드리지
 * 않습니다. 예: 오타때(ㄷㄷ)는 오탇대가 사전에 없어 그대로.
 */
private fun reinterpretDoubleConsonant(
    word: String,
    presses: List<String>
): String {
    val doubleMap = mapOf(
        "ㄱ" to "ㄲ", "ㄷ" to "ㄸ", "ㅂ" to "ㅃ", "ㅅ" to "ㅆ", "ㅈ" to "ㅉ"
    )
    val hasDoublePress = (0 until presses.size - 1).any { i ->
        presses[i] == presses[i + 1] && doubleMap.containsKey(presses[i])
    }
    if (!hasDoublePress) return word
    if (word in koDict || word in exactProtectedWords ||
        isSegmentedDictWord(word) || isParticleSegmentedWord(word)
    ) {
        return word
    }
    val singleOf = doubleMap.entries.associate { (k, v) -> v to k }
    val found = mutableSetOf<String>()
    for (i in 0 until word.length - 1) {
        val first = HangulComposer.decompose(word[i]) ?: continue
        val second = HangulComposer.decompose(word[i + 1]) ?: continue
        // 겹받침 뒤에 같은 단자음 초성이 온 경우입니다.
        // 날씨(ㄴㅏㄹㅅㅅㅣ)는 첫 ㅅ이 겹받침 ㄽ으로
        // 합쳐져 낤시가 되고, 글쎄·진짜요도 긄세·짅자요가
        // 됩니다. 겹받침의 뒤 자음을 쌍자음 초성으로
        // 넘긴 후보가 사전에 있을 때만 인정합니다.
        // 값싸다처럼 겹받침이 원래 받침인 말은 후보
        // (갑싸다)가 사전에 없어 그대로 둡니다.
        val split = HangulComposer.splitJongseong(first.third)
        if (split != null && second.first == split.second &&
            doubleMap.containsKey(split.second)
        ) {
            val head = word.substring(0, i) +
                HangulComposer.compose(
                    first.first, first.second, split.first
                )
            val tail = word.substring(i + 2)
            val candidates = listOf(
                // 겹받침의 뒤 자음을 쌍자음 초성으로 넘긴 해석: 낤시 -> 날씨,
                // 긄세 -> 글쎄. 예: 줄게(줄+ㄱ+ㄱ+ㅔ)를 쥴게? 아니면
                // 줅게 -> 줄께처럼 되는 해석입니다.
                head + HangulComposer.compose(
                    doubleMap.getValue(split.second),
                    second.second, second.third
                ) + tail,
                // 겹받침의 뒤 자음을 그대로 다음 음절 초성으로
                // 읽는 해석입니다. 받침 ㄱ·ㄱ 기록에서는 첫 자음이
                // 받침에 남고 둘째가 초성으로 넘어가는 2벌식 입력
                // 방식이라, 예: 줅게 -> 줄게.
                head + HangulComposer.compose(
                    split.second, second.second, second.third
                ) + tail
            )
            for (candidate in candidates) {
                if (candidate != word &&
                    (candidate in koDict ||
                        isSegmentedDictWord(candidate) ||
                        isParticleSegmentedWord(candidate))
                ) {
                    found.add(candidate)
                }
            }
            continue
        }
        if (first.third.isNotEmpty()) continue
        val single = singleOf[second.first] ?: continue
        val candidates = mutableListOf(
            // 받침 + 단자음 초성: 하꾜 -> 학교, 다따 -> 닫다
            word.substring(0, i) +
                HangulComposer.compose(first.first, first.second, single) +
                HangulComposer.compose(single, second.second, second.third) +
                word.substring(i + 2)
        )
        if (second.first == "ㄲ" || second.first == "ㅆ") {
            // 쌍받침 + ㅇ 초성: 바께 -> 밖에, 이써 -> 있어
            candidates.add(
                word.substring(0, i) +
                    HangulComposer.compose(
                        first.first, first.second, second.first
                    ) +
                    HangulComposer.compose("ㅇ", second.second, second.third) +
                    word.substring(i + 2)
            )
        }
        // 받침 한 키만 옆 키를 잘못 누른 경우도 봅니다.
        // 예: 가끈 -> 가끔 (받침 ㄴ 대신 옆 키 ㅁ)
        // 원래 말에서만, 받침이 있는 음절의 받침을 옆 키
        // 자음으로 바꿔 봅니다. 다른 해석 후보에서도 만들면
        // 자께 -> 작게와 갈게가 함께 나와 어느 쪽인지 모릅니다.
        val adjacentFinals = mutableListOf<String>()
        for (base in listOf(word)) {
            for (pos in base.indices) {
                val dec = HangulComposer.decompose(base[pos])
                    ?: continue
                if (dec.third.isEmpty()) continue
                val finalPos = keyPositions[dec.third] ?: continue
                for ((key, other) in keyPositions) {
                    if (key == dec.third) continue
                    if (kotlin.math.abs(finalPos.first - other.first) > 1 ||
                        kotlin.math.abs(finalPos.second - other.second) > 1.0
                    ) continue
                    if (!HangulComposer.canBeJongseong(key[0])) continue
                    adjacentFinals.add(
                        base.substring(0, pos) +
                            HangulComposer.compose(
                                dec.first, dec.second, key
                            ) +
                            base.substring(pos + 1)
                    )
                }
            }
        }
        for (candidate in candidates + adjacentFinals) {
            if (candidate != word &&
                (candidate in koDict || isSegmentedDictWord(candidate) ||
                    isParticleSegmentedWord(candidate))
            ) {
                found.add(candidate)
            }
        }
    }
    return if (found.size == 1) found.first() else word
}

/**
 * 더·안·못 같은 한 글자 부사가 붙어 친 말을 띄어 씁니다.
 * 교정으로 바뀐 말에만 쓰므로 더하기처럼 제대로 친
 * 합성어는 건드리지 않습니다. 예: 더작게 -> 더 작게
 */
private fun adverbSpacing(candidate: String): String {
    if (candidate in koDict) return candidate
    for (prefix in listOf("더", "안", "못")) {
        if (candidate.startsWith(prefix) &&
            candidate.length > prefix.length + 1
        ) {
            val rest = candidate.substring(prefix.length)
            if (rest in koDict) return "$prefix $rest"
        }
    }
    return candidate
}

/**
 * 며누로 끝나는 입력을 면 조건형으로 고칩니다.
 * 예: 빨랐으며누 -> 빨랐으면, 하며누 -> 하면,
 *     수장되며누 -> (수장되면) -> 수정되면
 * 바꾼 말이 사전에 없으면 일반 교정을 한 번 더 보고,
 * 그래도 없으면 며누 자체가 정상 어미가 아니므로
 * 조건형으로 확정합니다.
 */
private fun myeonuCorrection(word: String, deadline: Long): String {
    if (word.length < 3 || !word.endsWith("며누")) return word
    val candidate = word.dropLast(2) + "면"
    if (candidate in koDict || isSegmentedDictWord(candidate) ||
        isParticleSegmentedWord(candidate)
    ) {
        return candidate
    }
    val chained = generalFinalCorrection(
        candidate, HangulComposer.pressesFor(candidate), deadline
    )
    return if (chained != candidate) chained else candidate
}

/**
 * 흔한 동사 어간·활용형과 명사+조사 형태를 모아 둔 목록입니다.
 * 사전에 통째로 없는 활용형(알아먹잖아·고쳐줬으면·한다고)을
 * 제대로 친 말로 보호하고, 긴 붙은 말의 구간 후보로 씁니다.
 * 특정 오타를 외우는 표가 아니라 어간×어미 조합이라 비슷한
 * 활용형에도 그대로 적용됩니다.
 */
private val commonStemForms = listOf(
    "알아먹", "알아먹어", "고치", "고쳐", "먹", "먹어", "알", "알아",
    "모르", "몰라", "하", "해", "되", "돼", "있", "있어", "없", "없어",
    "보", "봐", "가", "오", "와", "주", "줘", "받", "받아", "만들",
    "만들어", "찾", "찾아", "읽", "읽어", "쓰", "써", "듣", "들어",
    "말하", "말해", "생각하", "생각해", "확인하", "확인해", "수정하",
    "수정해", "적용하", "적용해", "사용하", "사용해", "필요하", "필요해",
    "가능하", "가능해", "좋아하", "좋아해", "원하", "원해", "시작하",
    "시작해", "끝나", "만나", "배우", "배워", "가르치", "가르쳐",
    "느끼", "느껴", "웃", "울", "자", "일어나", "앉", "앉아", "서",
    "걷", "걸어", "뛰", "놀", "일하", "일해", "공부하", "공부해",
    "얘기하", "얘기해", "대답하", "대답해", "설명하", "설명해",
    "이해하", "이해해", "기억하", "기억해", "잊", "잊어", "넣", "넣어",
    "빼", "열", "열어", "닫", "닫아", "켜", "끄", "꺼", "사", "팔",
    "입", "입어", "벗", "벗어", "마시", "마셔", "타", "내리", "내려",
    "오르", "올라", "보여주", "보여줘", "알려주", "알려줘", "해주",
    "해줘", "도와주", "도와줘", "치", "쳐", "맞", "맞아", "틀리",
    "틀려", "같", "같아", "다르", "달라", "크", "커", "작", "작아",
    "많", "많아", "적", "적어", "좋", "좋아", "싫", "싫어", "쉽",
    "쉬워", "어렵", "어려워", "빠르", "빨라", "느리", "느려"
)

private val commonEndings = listOf(
    "잖아", "잖아요", "는", "은", "는걸", "는걸로", "는것", "는거",
    "을", "를", "에", "에서", "에게", "도", "만", "으로", "로", "고",
    "으면", "해줘", "줬어",
    "줬으면", "었어", "았어", "겠어", "거야", "걸로", "수",
    "면서", "니까", "더라", "습니다", "합니다",
    "인데", "는데", "은데", "거든", "기로", "도록", "려고", "자",
    "세요", "네요", "군요", "는 지", "는지", "은지", "을지", "거예요",
    "테니까", "겠다", "겠다고", "었다", "았다", "었으면", "았으면",
    "었는데", "았는데", "고서", "거나", "든지", "더라도", "라도",
    "라면", "라고", "라는", "처럼", "보다", "부터",
    "까지", "조차", "마저", "밖에", "대로", "만큼", "같이",
    "에서도", "에게도", "으로도", "로도", "에도", "만으로", "도요",
    "는것도", "는것을", "는것은", "는것만", "한것", "할것", "할게",
    "할수", "해야", "해야지", "해야해", "해야돼", "해야죠",
    "하면", "되면", "가면", "오면", "주면", "해주면", "적용하면"
)

private val commonVerbForms = setOf(
    "한다", "한다고", "한다면", "하는데", "하는", "하는걸", "하는걸로",
    "한", "할", "할게", "했다", "했어", "했으면", "했는데", "된다",
    "된다고", "되는", "된", "될", "있다", "있다고", "있는", "있는걸",
    "없다", "없다고", "없는", "간다", "간다고", "가는", "온다",
    "온다고", "오는", "본다", "본다고", "보는", "먹는다", "먹는",
    "먹는걸", "잔다", "자는", "웃는다", "운다", "안다", "아는",
    "모른다", "모르는", "준다", "주는", "받는다", "받는", "만든다",
    "만드는", "찾는다", "찾는", "읽는다", "읽는", "쓴다", "쓰는",
    "듣는다", "듣는", "말한다", "말하는", "생각한다", "생각하는",
    "확인한다", "확인하는", "수정한다", "수정하는", "적용한다",
    "적용하는", "사용한다", "사용하는", "시작한다", "시작하는",
    "끝난다", "끝나는", "만난다", "만나는", "배운다", "배우는",
    "느낀다", "느끼는", "일어난다", "일어나는", "앉는다", "앉는",
    "걷는다", "걷는", "뛴다", "뛰는", "논다", "노는", "일한다",
    "일하는", "공부한다", "공부하는", "얘기한다", "얘기하는",
    "대답한다", "대답하는", "설명한다", "설명하는", "이해한다",
    "이해하는", "기억한다", "기억하는", "넣는다", "넣는", "뺀다",
    "빼는", "연다", "여는", "닫는다", "닫는", "켠다", "켜는",
    "끈다", "끄는", "산다", "사는", "판다", "파는", "입는다",
    "입는", "벗는다", "벗는", "마신다", "마시는", "탄다", "타는",
    "내린다", "내리는", "오른다", "오르는", "고친다", "고치는",
    "알아먹는다", "알아먹는", "알아먹는걸", "알아먹는걸로",
    "다", "더", "또", "곧", "잘", "못", "안", "왜", "뭐", "그",
    "이", "저", "내", "네", "제", "우리", "너", "나", "여기", "거기",
    "저기", "어디", "언제", "어떻게", "무엇", "누구", "얼마", "몇",
    "이거", "저거", "그거", "이것", "저것", "그것", "지금", "오늘",
    "내일", "어제", "아주", "너무", "정말", "진짜", "아마", "혹시",
    "쳐도", "쳐서", "쳐야", "친다", "치는", "맞다", "맞는", "틀리다",
    "틀리는", "같다", "같은", "다르다", "다른", "크다", "큰",
    "작다", "작은", "많다", "많은", "적다", "적은", "좋다", "좋은",
    "싫다", "싫은", "쉽다", "쉬운", "어렵다", "어려운", "빠르다",
    "빠른", "느리다", "느린", "넌", "나는", "너는", "우리는",
    "저는", "그는", "그녀는", "이건", "저건", "그건", "이거는",
    "저거는", "그거는", "여기서", "저기서", "거기서", "어디서",
    "여기에", "저기에", "거기에", "어디에", "여기로", "저기로",
    "거기로", "어디로", "그런식으로", "이런식으로", "저런식으로",
    "어떤식으로", "무슨식으로", "고쳐줘", "보여줘", "알려줘", "도와줘",
    "해주고", "해주는", "해주지만", "해주게", "해주거든",
    "해주요", "해주네", "네한테", "저한테", "생기게", "있는지"
)

private val commonForms: Set<String> by lazy {
    val forms = mutableSetOf<String>()
    forms.addAll(koDict)
    forms.addAll(OovDictionary.words)
    forms.addAll(exactProtectedWords)
    forms.addAll(wholeOnlyProtectedWords)
    forms.addAll(commonVerbForms)
    forms.addAll(
        listOf(
            "에서", "에서도", "에게", "에게도", "으로", "으로도", "로",
            "로도", "은", "는", "이", "가", "을", "를", "의", "도",
            "에", "에도", "만", "와", "과", "랑", "처럼", "보다",
            "부터", "까지", "에서는", "에게는", "으로는", "에요",
            "이에요", "예요", "입니다", "걸로", "것으로", "것", "수",
            "게", "대로", "만큼", "같이", "뿐", "밖에", "조차", "마저"
        )
    )
    // 어간×어미 조합을 모두 만들면 후보가 수만 개로 늘어
    // 마감에 걸립니다. 어간과 어미를 따로 구간으로 봅니다.
    forms.addAll(commonStemForms)
    forms.addAll(commonEndings.filter { !it.contains(' ') })
    forms
}

private val verbLikeForms: Set<String> by lazy {
    commonForms.filter { form ->
        form in commonVerbForms ||
            commonStemForms.any { stem ->
                form.startsWith(stem) && form.length > stem.length
            }
    }.toSet()
}

/** 첫 세 자모별 형태 색인입니다. 구간 후보를 첫 세 키가 같거나 붙은 것만 봅니다. */
private val commonFormsByFirstJamo:
    Map<Pair<String, Int>, List<Pair<String, String>>> by lazy {
    val map =
        mutableMapOf<Pair<String, Int>, MutableList<Pair<String, String>>>()
    for (form in commonForms) {
        val jamo = pressJamo(form)
        if (jamo.length < 3) continue
        map.getOrPut(jamo.substring(0, 3) to jamo.length) {
            mutableListOf()
        }.add(form to jamo)
    }
    map
}

private val shortCommonForms: List<Pair<String, String>> by lazy {
    commonForms.map { it to pressJamo(it) }.filter { it.second.length < 3 }
}

private fun adjacentJamo(a: String, b: String): Boolean {
    if (a == b) return true
    val doubleOf = mapOf(
        "ㄲ" to "ㄱ", "ㄸ" to "ㄷ", "ㅃ" to "ㅂ", "ㅆ" to "ㅅ", "ㅉ" to "ㅈ"
    )
    if (doubleOf[a] == b || doubleOf[b] == a) return true
    val pa = keyPositions[a] ?: return false
    val pb = keyPositions[b] ?: return false
    return kotlin.math.abs(pa.first - pb.first) <= 1 &&
        kotlin.math.abs(pa.second - pb.second) <= 1.0
}

/** 음절을 실제 누른 키 단위로 풉니다. ㅕ는 ㅓ 두 번, ㅝ는 ㅜ+ㅓ입니다. */
private fun pressJamo(text: String): String {
    val expand = mapOf(
        'ㅑ' to "ㅏㅏ", 'ㅒ' to "ㅐㅐ", 'ㅕ' to "ㅓㅓ", 'ㅖ' to "ㅔㅔ",
        'ㅛ' to "ㅗㅗ", 'ㅠ' to "ㅜㅜ", 'ㅘ' to "ㅗㅏ", 'ㅙ' to "ㅗㅐ",
        'ㅚ' to "ㅗㅣ", 'ㅝ' to "ㅜㅓ", 'ㅞ' to "ㅜㅔ", 'ㅟ' to "ㅜㅣ",
        'ㅢ' to "ㅡㅣ", 'ㄲ' to "ㄱㄱ", 'ㄸ' to "ㄷㄷ", 'ㅃ' to "ㅂㅂ",
        'ㅆ' to "ㅅㅅ", 'ㅉ' to "ㅈㅈ", 'ㄳ' to "ㄱㅅ", 'ㄵ' to "ㄴㅈ",
        'ㄶ' to "ㄴㅎ", 'ㄺ' to "ㄹㄱ", 'ㄻ' to "ㄹㅁ", 'ㄼ' to "ㄹㅂ",
        'ㄽ' to "ㄹㅅ", 'ㄾ' to "ㄹㅌ", 'ㄿ' to "ㄹㅍ", 'ㅀ' to "ㄹㅎ",
        'ㅄ' to "ㅂㅅ"
    )
    val sb = StringBuilder()
    for (ch in jamoSequence(text)) {
        sb.append(expand[ch] ?: ch.toString())
    }
    return sb.toString()
}

/** 자모 단위 가중 편집 거리입니다. 옆 키·쌍자음·스페이스 옆 모음 삭제는 싸게 봅니다. */
private val nearJamoKeys: Map<String, List<String>> by lazy {
    val all = keyPositions.keys + listOf("ㄲ", "ㄸ", "ㅃ", "ㅆ", "ㅉ")
    all.associateWith { key -> all.filter { adjacentJamo(it, key) } }
}

private val adjacentJamoChars: Map<Char, Set<Char>> by lazy {
    val map = mutableMapOf<Char, MutableSet<Char>>()
    for ((a, pa) in keyPositions) {
        for ((b, pb) in keyPositions) {
            if (a == b) continue
            if (kotlin.math.abs(pa.first - pb.first) <= 1 &&
                kotlin.math.abs(pa.second - pb.second) <= 1.5
            ) {
                map.getOrPut(a[0]) { mutableSetOf() }.add(b[0])
            }
        }
    }
    map
}

private fun weightedJamoEdit(
    typed: String,
    target: String,
    cap: Double = Double.MAX_VALUE
): Double {
    val n = typed.length
    val m = target.length
    var prev = DoubleArray(m + 1) { it * 0.9 }
    var cur = DoubleArray(m + 1)
    for (i in 1..n) {
        cur[0] = i * 0.9
        for (j in 1..m) {
            val a = typed[i - 1]
            val b = target[j - 1]
            val subCost = when {
                a == b -> 0.0
                adjacentJamoChars[a]?.contains(b) == true -> {
                    val pa = keyPositions[a.toString()]
                    val pb = keyPositions[b.toString()]
                    if (pa != null && pb != null &&
                        pa.first != pb.first &&
                        kotlin.math.abs(pa.second - pb.second) > 0.5
                    ) {
                        0.9
                    } else {
                        0.6
                    }
                }
                else -> 1.0
            }
            val deleteCost = when {
                a == 'ㅜ' || a == 'ㅡ' -> 0.4
                i > 1 && typed[i - 2] == a -> 0.3
                else -> 0.9
            }
            val insertCost = when {
                b == 'ㅇ' -> 0.6
                j > 1 && target[j - 2] == b -> 0.3
                b == 'ㅗ' && j < m && target[j] == 'ㅏ' -> 0.3
                b == 'ㅜ' && j < m && target[j] == 'ㅓ' -> 0.3
                else -> 0.9
            }
            cur[j] = minOf(
                prev[j] + deleteCost,
                cur[j - 1] + insertCost,
                prev[j - 1] + subCost
            )
        }
        if (cur.min() > cap) return cap + 1
        val tmp = prev
        prev = cur
        cur = tmp
    }
    return prev[m]
}

/** 구간 교정 색인을 배경에서 미리 만들어 첫 확정 순간을 늦추지 않습니다. */
fun warmUpSegmentedCorrection() {
    commonForms.size
    commonFormsByFirstJamo.size
    verbLikeForms.size
    shortCommonForms.size
    // 구간 교정 코드 경로까지 배경에서 미리 돌려 둡니다.
    segmentedLongCorrection(
        "여기서ㅜ확인ㅜ해줘",
        System.currentTimeMillis() + 5000
    )
    segmentedLongCorrection(
        "알아넉느누걸로",
        System.currentTimeMillis() + 5000
    )
    repeat(5) {
        segmentedLongCorrection(
            "여기서ㅜ확인ㅜ해줘",
            System.currentTimeMillis() + 5000
        )
        segmentedLongCorrection(
            "알아넉느누걸로",
            System.currentTimeMillis() + 5000
        )
    }
}

/**
 * 조사 로/으로의 받침 조건을 고칩니다. 받침(ㄹ 제외) 뒤에는
 * 으로, 받침이 없거나 ㄹ 받침 뒤에는 로가 붙습니다.
 * 예: 그런식로 -> 그런식으로, 학교으로 -> 학교로
 * 바꾼 말이 흔한 형태·나눠지는 말일 때만 적용합니다.
 */
private fun particleAllomorphCorrection(word: String): String {
    if (isWeird(word) || word in commonForms) return word
    fun recognized(candidate: String): Boolean =
        candidate in commonForms || isSegmentedDictWord(candidate) ||
            isParticleSegmentedWord(candidate)
    if (word.endsWith("으로") && word.length >= 4) {
        val stem = word.dropLast(2)
        val dec = HangulComposer.decompose(stem.last()) ?: return word
        if (dec.third.isEmpty() || dec.third == "ㄹ") {
            val candidate = stem + "로"
            if (recognized(candidate)) return candidate
        }
        return word
    }
    if (word.endsWith("로") && word.length >= 3) {
        val stem = word.dropLast(1)
        val dec = HangulComposer.decompose(stem.last()) ?: return word
        if (dec.third.isNotEmpty() && dec.third != "ㄹ") {
            val candidate = stem + "으로"
            if (recognized(candidate)) return candidate
        }
    }
    return word
}

/**
 * 길게 붙여 친 말을 구간으로 나눠 각 구간을 흔한 형태와
 * 맞춰 고칩니다. 사람이 문맥으로 알아듣는 방식처럼, 구간마다
 * 옆 키·빠진 받침·스페이스 대신 눌린 ㅜ를 허용하되 전체
 * 비용이 낮고 후보가 하나로 좁혀질 때만 바꿉니다.
 * 예: 여기서ㅜ오타ㅜ쳐도 -> 여기서 오타 쳐도
 *     따구알아먹잔ㄹ아 -> 다 알아먹잖아
 *     고처즈ㅓㅆ며누한다고 -> 고쳐줬으면 한다고
 *     알아넉느누걸로 -> 알아먹는걸로
 * 제대로 친 말은 구간 비용 0으로 나눠지면 그대로 둡니다.
 * 검사는 마감 시간을 공유해 키 반응을 늦추지 않습니다.
 */
/** 흔한 형태 구간으로 정확히 나눠지는 말인지 봅니다. */
private fun isExactCommonSegmentation(word: String): Boolean {
    if (word in commonForms) return true
    if (isWeird(word)) return false
    val reachable = BooleanArray(word.length + 1)
    reachable[0] = true
    for (start in word.indices) {
        if (!reachable[start]) continue
        for (end in start + 1..minOf(word.length, start + 7)) {
            val part = word.substring(start, end)
            if (part in commonForms &&
                (part.length >= 2 || part in particles ||
                    part in setOf("다", "그", "넌"))
            ) {
                reachable[end] = true
            }
        }
    }
    return reachable[word.length]
}

private data class SegmentOption(
    val text: String,
    val cost: Double,
    val segments: Int,
    val verbLike: Boolean,
    val edited: Boolean,
    val lastWasEnding: Boolean = false
)

/** 구간 후보 정렬입니다. 비용이 같으면 빈도 높은 형태가 먼저입니다. */
private val segmentOptionOrder: Comparator<SegmentOption> =
    compareBy<SegmentOption>(
        { it.cost },
        { WordFrequency.rank(it.text) },
        { it.text }
    )

private val segmentOptionCache =
    mutableMapOf<String, List<SegmentOption>>()

private fun segmentedLongCorrection(word: String, deadline: Long): String {
    if (word.length < 4 || word.length > 14) return word
    if (word.any { it.isDigit() }) return word
    if (CorrectionGuard.isBlocked(word)) return word
    if (word in commonForms) return word
    if (isExactCommonSegmentation(word)) return word

    fun isVerbLike(form: String): Boolean = form in verbLikeForms

    val attachHeads = setOf(
        "걸로", "것", "수", "게", "대로", "만큼", "같이", "뿐",
        "밖에", "으로", "에서", "에게", "에서도", "에게도"
    )

    // 구간 문자열마다 후보 상위 3개를 캐시합니다.
    val segmentCache = segmentOptionCache
    fun segmentOptions(segment: String): List<SegmentOption> {
        segmentCache[segment]?.let { return it }
        if (System.currentTimeMillis() > deadline) return emptyList()
        val typedJamo = pressJamo(segment)
        val first = typedJamo.firstOrNull()?.toString() ?: return emptyList()
        fun nearKeys(key: String): List<String> =
            nearJamoKeys[key].orEmpty()
        val firstKeys = nearKeys(first)
        val secondKeys = nearKeys(typedJamo.getOrNull(1)?.toString() ?: "")
        val thirdKeys = nearKeys(typedJamo.getOrNull(2)?.toString() ?: "")
        val options = mutableListOf<SegmentOption>()
        if (segment in commonForms) {
            val exact = listOf(
                SegmentOption(segment, 0.0, 1, isVerbLike(segment), false)
            )
            segmentCache[segment] = exact
            return exact
        }
        val candidateForms = mutableListOf<Pair<String, String>>()
        candidateForms.addAll(
            shortCommonForms.filter {
                adjacentJamo(it.second.first().toString(), first)
            }
        )
        // 첫 세 자모 중 한 자리만 옆 키로 잘못 누른 후보까지 봅니다.
        // 세 자리를 모두 흔들면 후보가 수천 개로 늘어 마감에 걸립니다.
        val typedFirst3 = typedJamo.padEnd(3, ' ').substring(0, 3)
        val lookupKeys = mutableSetOf(typedFirst3)
        for (key in firstKeys) {
            lookupKeys.add(key + typedFirst3.substring(1))
        }
        for (key in secondKeys) {
            lookupKeys.add(
                typedFirst3.substring(0, 1) + key +
                    typedFirst3.substring(2)
            )
        }
        for (key in thirdKeys) {
            lookupKeys.add(typedFirst3.substring(0, 2) + key)
        }
        for (lookupKey in lookupKeys) {
            for (len in typedJamo.length - 2..typedJamo.length + 2) {
                candidateForms.addAll(
                    commonFormsByFirstJamo[lookupKey to len].orEmpty()
                )
            }
        }
        run {
            for ((form, formJamo) in candidateForms) {
                if (form == segment) continue
                if (formJamo.length >= 3 &&
                    kotlin.math.abs(formJamo.length - typedJamo.length) > 2
                ) {
                    continue
                }
                // 한 글자 구간은 정확히 맞는 말만 인정합니다.
                if (segment.length == 1) continue
                val cap = maxOf(2.2, typedJamo.length * 0.4)
                val typedLast = typedJamo.last().toString()
                val formLast = formJamo.last().toString()
                if (!adjacentJamo(typedLast, formLast) &&
                    typedLast !in setOf("ㅜ", "ㅡ", "ㄹ") &&
                    formLast !in setOf("ㅇ", "ㅜ", "ㅡ")
                ) {
                    continue
                }
                val cost = weightedJamoEdit(typedJamo, formJamo, cap)
                if (cost > cap) continue
                val singlePenalty = if (form.length == 1 &&
                segment.length >= 2 && form !in particles &&
                form !in commonEndings &&
                form !in setOf("다", "그", "넌")
            ) {
                1.6
            } else {
                0.0
            }
            val bonus = if (form in setOf(
                        "다", "그", "넌", "여기",
                        "거기", "저기", "지금", "오늘", "잘", "못", "안"
                    )
                ) {
                    1.3
                } else {
                    0.0
                }
                options.add(
                    SegmentOption(
                        form, cost - bonus + singlePenalty, 1,
                        isVerbLike(form), true
                    )
                )
            }
        }
        // v2.29: 비용이 같으면 빈도 높은 형태를 우선으로 남깁니다.
        val result = options.sortedWith(segmentOptionOrder).take(5)
        if (System.currentTimeMillis() <= deadline) {
            segmentCache[segment] = result
        }
        return result
    }

    // 위치마다 상위 후보 3개를 유지해 1·2위 간격을 봅니다.
    val bestAt = Array(word.length + 1) { mutableListOf<SegmentOption>() }
    bestAt[0].add(SegmentOption("", 0.0, 0, false, false))
    for (start in word.indices) {
        if (bestAt[start].isEmpty()) continue
        if (System.currentTimeMillis() > deadline) return word
        // 스페이스 대신 눌린 낱자 ㅜ·ㅡ는 띄어쓰기로 봅니다.
        val ch = word[start]
        if (ch == 'ㅜ' || ch == 'ㅡ' || ch == 'ㅠ' || ch == 'ㅢ') {
            for (base in bestAt[start]) {
                if (base.text.isEmpty()) continue
                val next = SegmentOption(
                    base.text + " ", base.cost + 0.4, base.segments,
                    base.verbLike, true
                )
                bestAt[start + 1].add(next)
            }
            bestAt[start + 1] = bestAt[start + 1]
                .distinctBy { it.text }.sortedBy { it.cost }.take(3)
                .toMutableList()
            continue
        }
        for (end in start + 1..minOf(word.length, start + 6)) {
            val segment = word.substring(start, end)
            if (segment.length == 1 && segment !in particles &&
                segment !in setOf("다", "그", "넌")
            ) {
                continue
            }
            for (option in segmentOptions(segment)) {
                for (base in bestAt[start]) {
                    val separator = when {
                        base.text.isEmpty() || base.text.endsWith(" ") -> ""
                        option.text in attachHeads ||
                            option.text in commonEndings -> ""
                        option.verbLike &&
                            listOf(
                                "으면", "면", "고", "서", "지", "네",
                                "요", "다", "잖아", "는데", "니까",
                                "거나", "든지", "라고", "면서"
                            ).any {
                                base.text.substringAfterLast(" ")
                                    .endsWith(it)
                            } -> " "
                        word.any {
                            it in setOf('ㅜ', 'ㅡ', 'ㅠ', 'ㅢ')
                        } && (option.verbLike || base.verbLike) -> " "
                        base.text in setOf("다", "그", "넌", "나", "너") -> " "
                        else -> ""
                    }
                    val next = SegmentOption(
                        base.text + separator + option.text,
                        base.cost + option.cost +
                            if (base.segments > 0 &&
                                option.text !in commonEndings &&
                                option.text !in attachHeads
                            ) {
                                1.0
                            } else if (base.lastWasEnding &&
                                option.text in commonEndings
                            ) {
                                1.0
                            } else {
                                0.0
                            } +
                            if (separator == " ") 0.1 else 0.0,
                        base.segments + 1,
                        option.verbLike,
                        base.edited || option.edited,
                        option.text in commonEndings
                    )
                    bestAt[end].add(next)
                }
            }
            bestAt[end] = bestAt[end]
                .distinctBy { it.text }.sortedBy { it.cost }.take(3)
                .toMutableList()
        }
    }
    val finals = bestAt[word.length]
        .filter { it.text.isNotBlank() }
        .sortedWith(segmentOptionOrder)
    if (finals.isEmpty()) return word
    val best = finals.first()
    // 구간 비용 0으로 나눠지는 말은 제대로 친 말입니다.
    if (!best.edited || best.cost == 0.0) return word
    if (best.text.replace(" ", "") == word) return word
    val threshold = 1.0 + word.length * 0.55
    if (best.cost > threshold) return word
    val second = finals.getOrNull(1)
    if (second != null && second.cost - best.cost < 0.25) return word
    return best.text.trim()
}

/**
 * 확정 순간에만 쓰는 일반 교정입니다.
 *
 * 누른 키 기록에서 키 하나 빼기, 옆 키로 바꾸기, 이웃한 두 키
 * 순서 바꾸기, 빠진 키 끼워 넣기를 조합해 사전에 있는 후보를
 * 찾습니다. 끼워 넣기는 이웃 키를 한 번 더 누른 경우와
 * 복합모음이 되는 경우만 봅니다. 예: 자도으로 -> 자동으로
 * (받침 ㅇ 하나가 빠짐), 건련 -> 관련 (ㅓ를 ㅏ로 바꾸고
 * 앞에 ㅗ를 끼워 넣어 ㅘ). 끼워 넣기가 없으면 빠진 키가 있는
 * 오타는 키 수가 모자라 후보 자체를 만들 수 없습니다.
 * 제대로 친 단어가 이상하게 바뀌지 않게 조건을 좁혔습니다.
 * - 원래 단어가 사전에 있으면 건드리지 않습니다.
 * - 두 글자 이상, 누른 키 6개 이상만 봅니다. 시장->시작 같은
 *   짧은 단어 오교정 방지.
 * - 세 글자 이하에서는 키를 끼워 넣은 후보만 인정합니다.
 *   전화->전혀처럼 제대로 친 짧은 단어가 옆 키 후보로
 *   바뀌는 것을 막습니다.
 * - 첫 키는 바꾸지 않고, 옆 키는 열 차이 1.0까지만 봅니다.
 *   프로그램->으로그래 같은 오교정 방지.
 * - 후보가 사전에 있거나 사전 단어 두 개로 나뉠 때만 인정합니다.
 *   사전 단어+한 글자 조사(여행+은)도 인정하되, 사전·두 단어
 *   후보가 있으면 그쪽을 먼저 씁니다. 예: 자도으로 -> 자동으로
 *   (자동+로 같은 조사 후보가 함께 나와도 자동으로가 이깁니다)
 * - 원래 단어가 사전 단어 두 개나 사전 단어+조사로 나뉘면
 *   제대로 친 말로 보고 건드리지 않습니다.
 *   예: 수정되면, 여행은, 키보드는
 * - 같은 깊이에서 후보가 둘 이상이면 어느 쪽인지 모르므로
 *   바꾸지 않습니다.
 * 낱자가 섞인 깨진 입력은 세 번까지, 아니면 두 번까지 고칩니다.
 * 예: 갗ㅇ느갓도 -> 같은것도 (ㅊ->ㅌ, ㄴㅡ 순서, ㅏ->ㅓ)
 *     수장되며누 -> 수정되면 (ㅏ->ㅓ, 끝 ㅜ 빼기)
 *     여행으누 -> 여행은 (끝 ㅜ 빼기, 여행+은)
 */
private fun generalFinalCorrection(
    word: String,
    presses: List<String>,
    deadline: Long = System.currentTimeMillis() + 40
): String {
    if (word.length < 2 || word in koDict ||
        word in exactProtectedWords ||
        word in wholeOnlyProtectedWords ||
        isEndingForm(word)) return word
    if (isSegmentedDictWord(word) || isParticleSegmentedWord(word)) {
        return word
    }
    // 사전 단어 뒤에 한 글자가 붙은 말(회의+실, 비행기+표)은
    // 제대로 친 말로 보고 건드리지 않습니다.
    if (word.length >= 3) {
        val stem = word.dropLast(1)
        if (stem in koDict || isSegmentedDictWord(stem)) return word
    }
    if (presses.size < 4 || presses.size > 14) return word
    val maxDepth = if (isWeird(word)) 3 else 2
    var frontier: List<Pair<List<String>, Int>> = listOf(presses to 0)
    val seen = mutableSetOf(presses)
    var deadlineChecks = 0
    for (depth in 1..maxDepth) {
        // 교정 계산이 키 눌림을 먹지 않게 시간과 후보 수를 제한합니다.
        if (System.currentTimeMillis() > deadline) return word
        if (frontier.size > 3000) frontier = frontier.take(3000)
        val found = mutableSetOf<String>()
        val foundSegmented = mutableSetOf<String>()
        val foundParticle = mutableSetOf<String>()
        val next = mutableListOf<Pair<List<String>, Int>>()
        for ((current, insertsUsed) in frontier) {
            val variants = mutableListOf<Pair<List<String>, Int>>()
            // 첫 키도 옆 키를 잘못 누를 수 있습니다. 네 글자
            // 이상에서만, 옆 키 교환만 봅니다. 예: 거바말고 ->
            // 서버말고 (ㄱ을 ㅅ으로, ㅏ를 ㅓ로). 짧은 말과
            // 첫 키 빼기·끼워 넣기는 보지 않아 제대로 친
            // 단어가 바뀌지 않게 합니다.
            if (word.length >= 4) {
                val firstPos = keyPositions[current[0]]
                if (firstPos != null) {
                    for ((key, other) in keyPositions) {
                        if (key == current[0]) continue
                        if (kotlin.math.abs(firstPos.first - other.first) > 1 ||
                            kotlin.math.abs(firstPos.second - other.second) > 1.0
                        ) continue
                        variants.add(
                            current.toMutableList().apply { this[0] = key } to
                                insertsUsed
                        )
                    }
                }
            }
            for (i in 1 until current.size) {
                // 키 하나 빼기
                variants.add(current.toMutableList().apply { removeAt(i) } to insertsUsed)
                // 옆 키로 바꾸기
                val pos = keyPositions[current[i]]
                if (pos != null) {
                    for ((key, other) in keyPositions) {
                        if (key == current[i]) continue
                        if (kotlin.math.abs(pos.first - other.first) > 1 ||
                            kotlin.math.abs(pos.second - other.second) > 1.0
                        ) continue
                        variants.add(current.toMutableList().apply { this[i] = key } to insertsUsed)
                    }
                }
                // 이웃한 두 키 순서 바꾸기
                if (i + 1 < current.size && current[i] != current[i + 1]) {
                    variants.add(current.toMutableList().apply {
                        val tmp = this[i]
                        this[i] = this[i + 1]
                        this[i + 1] = tmp
                    } to insertsUsed)
                }
                // 빠진 키 끼워 넣기: 이웃 키를 한 번 더 누른 경우와
                // 복합모음이 되는 경우만 봅니다.
                val insertKeys = mutableSetOf(current[i - 1], current[i])
                // 자음 사이에 빠진 모음도 끼워 넣습니다. 예: 숮ㅇ -> 수정
                // 빠진 받침·초성 ㅇ도 봅니다. 예: 배끄란드로 -> 백그라운드로
                // ㅐ·ㅔ도 빠질 수 있습니다. 예: 업글이드 -> 업그레이드
                insertKeys.addAll(listOf("ㅓ", "ㅏ", "ㅣ", "ㅡ", "ㅜ", "ㅗ", "ㅐ", "ㅔ", "ㅇ"))
                // 받침 뒤에 와야 할 초성이 통째로 빠진 경우입니다.
                // 예: 게이맸는데 -> 게임했는데 (ㅎ), 아노이게 ->
                // 안보이게 (ㅂ). 자음 뒤 모음 앞에서만, 네 글자
                // 이상에서만 봅니다.
                val vowels = setOf(
                    "ㅏ", "ㅐ", "ㅑ", "ㅒ", "ㅓ", "ㅔ", "ㅕ", "ㅖ",
                    "ㅗ", "ㅛ", "ㅜ", "ㅠ", "ㅡ", "ㅣ"
                )
                if (word.length >= 4 && current[i] in vowels &&
                    current[i - 1] !in vowels
                ) {
                    insertKeys.addAll(
                        listOf("ㅂ", "ㅎ", "ㄴ", "ㄱ", "ㄷ", "ㅅ", "ㅈ")
                    )
                }
                compoundVowelBefore[current[i]]?.let { insertKeys.addAll(it) }
                compoundVowelAfter[current[i - 1]]?.let { insertKeys.addAll(it) }
                // 낱자가 섞인 깨진 입력과 다섯 글자 이상 긴 말은
                // 키가 두 개 빠져도 봅니다. 예: ㅍ롬ㅍ트 -> 프롬프트
                // (ㅡ 두 개), 배끄란드로 -> 백그라운드로 (ㅇ, ㅜ).
                // 짧은 말은 한 개만 봐서 제대로 친 단어가 바뀌지
                // 않게 하고, 40ms 제한이 키 눌림을 지킵니다.
                val maxInserts = if (isWeird(word) || word.length >= 5) 2 else 1
                if (insertsUsed < maxInserts) {
                    for (key in insertKeys) {
                        variants.add(
                            current.toMutableList().apply { add(i, key) } to
                                insertsUsed + 1
                        )
                    }
                }
            }
            // 맨 끝에서 빠진 키도 같은 방식으로 끼워 넣습니다.
            val endKeys = mutableSetOf(current.last())
            compoundVowelAfter[current.last()]?.let { endKeys.addAll(it) }
            val maxEndInserts = if (isWeird(word) || word.length >= 5) 2 else 1
            if (insertsUsed < maxEndInserts) {
                for (key in endKeys) {
                    variants.add(
                        current.toMutableList().apply { add(key) } to
                            insertsUsed + 1
                    )
                }
            }
            for ((variant, variantInserts) in variants) {
                // 단계 시작에서만 검사하면 한 단계 계산이 길어져
                // 키 눌림이 늦어질 수 있어, 루프 안에서도 주기적으로
                // 마감 시간을 검사합니다. 넘으면 고치지 않고 둡니다.
                if (++deadlineChecks % 256 == 0 &&
                    System.currentTimeMillis() > deadline
                ) {
                    // 이미 찾은 후보가 하나로 좁혀졌으면 버리지 않습니다.
                    return when {
                        found.size == 1 -> found.first()
                        found.isEmpty() && foundSegmented.size == 1 ->
                            foundSegmented.first()
                        found.isEmpty() && foundSegmented.isEmpty() &&
                            foundParticle.size == 1 -> foundParticle.first()
                        else -> word
                    }
                }
                if (!seen.add(variant)) continue
                next.add(variant to variantInserts)
                val candidate = composePresses(variant)
                // 세 글자 이하에서는 키를 끼워 넣은 후보만
                // 인정합니다. 사전 후보라는 이유만으로 같은
                // 키 수 후보를 인정하면 전화 -> 전혀, 수장 -> 수정
                // 처럼 제대로 친 짧은 단어가 바뀝니다. 옆 모음
                // 교환(스정 -> 수정)은 위의 전용 경로에서 봅니다.
                // 같은 자음 두 번 기록은 받침+초성으로도 읽힙니다.
                // 예: 배끄라운드로 -> 백그라운드로. 후보 자체가
                // 사전에 없어도 다른 해석이 사전에 있으면 그쪽을
                // 후보로 봅니다.
                val effectiveCandidate = if (candidate != word &&
                    !isWeird(candidate)
                ) {
                    reinterpretDoubleConsonant(candidate, variant)
                } else {
                    candidate
                }
                // 세 글자 말은 한 키만 옆 키로 잘못 누른 경우
                // (depth 1, 같은 키 수)까지만 인정합니다.
                // 예: 통핮앱 -> 통합앱 (ㅈ 대신 ㅂ)
                // 두 글자 말과 키를 뺀 후보는 여전히 제외해
                // 전화·수장 같은 제대로 친 짧은 단어를 지킵니다.
                if (effectiveCandidate != word &&
                    (word.length >= 4 || variant.size > presses.size ||
                        (word.length == 3 && depth == 1 &&
                            variant.size == presses.size)) &&
                    effectiveCandidate.length >= word.length - 1 &&
                    !isWeird(effectiveCandidate)
                ) {
                    val candidate = effectiveCandidate
                    // 사전에 통째로 있는 후보를 두 단어로 나뉘는
                    // 후보보다 먼저 인정합니다. 예: 아노이게 ->
                    // 안보이게(사전)와 안고이게(안고+이게)가 함께
                    // 나와도 안보이게를 씁니다.
                    if (candidate in koDict) {
                        found.add(candidate)
                    } else if (isSegmentedDictWord(candidate) ||
                        isCompoundEndingCandidate(candidate)
                    ) {
                        foundSegmented.add(candidate)
                    } else if (isParticleSegmentedWord(candidate)) {
                        foundParticle.add(candidate)
                    }
                }
            }
        }
        if (found.size == 1) return found.first()
        if (found.size > 1) return word
        if (foundSegmented.size == 1) return foundSegmented.first()
        if (foundSegmented.size > 1) return word
        if (foundParticle.size == 1) return foundParticle.first()
        if (foundParticle.size > 1) return word
        frontier = next
    }
    return word
}


/**
 * 사용자 추가 사전(경량 오버레이)입니다. InputGuard 검증을
 * 통과한 단어만 얹고, OOV 근사 검색·완성 후보·원래 말 보호에
 * 씁니다. 차단(학습 금지) 단어는 여기서도 제외합니다.
 */
@Volatile
private var userDictionary: Set<String> = emptySet()

fun loadUserDictionary(rawText: String?): Int {
    val result = InputGuard.parseDictionaryImport(rawText)
    userDictionary = result.words
        .filter { word ->
            word.none { it.isDigit() } &&
                !CorrectionGuard.isBlocked(word)
        }
        .toSet()
    oovIndex = null
    return userDictionary.size
}

fun userDictionarySize(): Int = userDictionary.size

/**
 * 영타↔한타 변환 추천 후보입니다. 자동 교체는 하지 않습니다.
 * 원문이 영문 사전에 없고 변환 결과가 사전에 정확히 있을 때만
 * 추천 줄 1순위로 보여줍니다. git·build·api 같은 기술 용어는
 * 변환 결과가 사전에 없거나 영문 사전에 있어 건드리지 않습니다.
 */
fun layoutSuggestion(word: String): String? {
    if (CorrectionGuard.isBlocked(word)) return null
    if (word.length < 2 || word.any { it.isDigit() }) return null
    if (LayoutConverter.isEnglishOnly(word)) {
        if (word.lowercase() in enDict) return null
        val converted = LayoutConverter.englishToKorean(word)
        if (converted == word || isWeird(converted)) return null
        // v2.29: 사전·확장 목록에 없어도 한국어 빈도 상위 6,000개에
        // 있는 말이면 영타 변환 추천을 보여줍니다. (추천 줄 후보로만
        // 쓰고 자동 교체는 하지 않습니다)
        return if (isRecognizedWord(converted) ||
            converted in OovDictionary.words ||
            WordFrequency.isKnown(converted)
        ) {
            converted
        } else {
            null
        }
    }
    if (LayoutConverter.isKoreanOnly(word) && isWeird(word)) {
        // 낱자가 깨진 한글 입력만 영타로 봅니다. 제대로 친
        // 한글 단어를 영문으로 바꾸라고 권하지 않습니다.
        val converted = LayoutConverter.koreanToEnglish(word)
        return if (converted.lowercase() in enDict) converted else null
    }
    return null
}

/**
 * v2.31: 영문 오타는 브랜드 이름 목록을 외우는 대신, QWERTY 물리 인접 키
 * 거리와 영어 빈도 목록(EnglishFrequency, FrequencyWords MIT 상위 10,000)
 * 점수로 고릅니다.
 *
 * 이미 아는 영단어(enDict·EnglishFrequency)와 아래 고유명사 목록에 있는
 * 말은 절대 바꾸지 않습니다. 고유명사 목록은 빈도 목록에 없는 브랜드명만
 * 남긴 최소 데이터입니다(17개 -> 9개).
 */
private val englishProperNouns: Set<String> = setOf(
    "cgv", "github", "naver", "kakao", "gmail",
    "upload", "iphone", "tesla", "chrome"
)

private val qwertyRows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")

private fun enKeyPosition(ch: Char): Pair<Int, Int>? {
    for (r in qwertyRows.indices) {
        val c = qwertyRows[r].indexOf(ch)
        if (c >= 0) return r to c
    }
    return null
}

/** QWERTY에서 물리적으로 붙은 이웃 키입니다(같은 줄 옆·위아래 줄 대각). */
private fun enKeyboardNeighbors(ch: Char): List<Pair<Char, Double>> {
    val pos = enKeyPosition(ch) ?: return emptyList()
    val row = pos.first
    val col = pos.second
    val out = ArrayList<Pair<Char, Double>>(6)
    for (r in maxOf(0, row - 1)..minOf(qwertyRows.lastIndex, row + 1)) {
        val line = qwertyRows[r]
        for (c in col - 1..col + 1) {
            if (r == row && c == col) continue
            if (c !in line.indices) continue
            val cost = if (r == row) 0.35 else 0.45
            out.add(line[c] to cost)
        }
    }
    return out
}

private fun englishKnownWord(word: String): Boolean =
    word in enDict || EnglishFrequency.isKnown(word) ||
        word in englishProperNouns

private fun englishRank(word: String): Int {
    val direct = EnglishFrequency.rank(word)
    if (direct != EnglishFrequency.UNKNOWN) return direct
    return if (word in englishProperNouns || word in enDict) 5000 else EnglishFrequency.UNKNOWN
}

private fun englishNeighborSuggestion(word: String): String? {
    if (word.length < 3 || word.length > 16) return null
    if (!word.all { it in 'a'..'z' }) return null
    if (englishKnownWord(word)) return null
    if (CorrectionGuard.isBlocked(word)) return null
    // 자리마다 QWERTY 이웃 키로 바꾼 후보를 모아, 아는 영단어인 것만
    // 남기고 (키 거리, 빈도 순위)로 정렬합니다.
    val found = LinkedHashMap<String, Double>()
    for (i in word.indices) {
        for ((neighbor, cost) in enKeyboardNeighbors(word[i])) {
            val candidate = word.substring(0, i) + neighbor +
                word.substring(i + 1)
            if (candidate == word) continue
            if (!englishKnownWord(candidate)) continue
            val old = found[candidate]
            if (old == null || cost < old) found[candidate] = cost
        }
    }
    if (found.isEmpty()) return null
    val sorted = found.entries.sortedWith(
        compareBy(
            { it.value },
            { englishRank(it.key) },
            { it.key.length },
            { it.key }
        )
    )
    val best = sorted.first()
    val second = sorted.getOrNull(1)
    // 같은 키 거리에 더 흔한 후보가 있으면 답을 좁힐 수 없어 권하지 않습니다.
    if (second != null && second.value <= best.value + 1e-9 &&
        englishRank(second.key) < englishRank(best.key)
    ) {
        return null
    }
    if (second != null && second.value < best.value) return null
    return best.key
}

/** 제대로 친 말로 인정하는지 봅니다. (OOV 판별 앞단) */
private fun isRecognizedWord(word: String): Boolean =
    word in koDict || word in userDictionary ||
        word in exactProtectedWords ||
        word in wholeOnlyProtectedWords ||
        word in suggestionOnlyWords ||
        word in GeneralTypoEngine.lexicon ||
        isSegmentedDictWord(word) || isParticleSegmentedWord(word) ||
        isOneSyllableParticleForm(word) || isNeunjiDeunjiForm(word) ||
        isRiEndingForm(word) || isEndingForm(word)

data class OovCandidate(val word: String, val cost: Double)

/**
 * OOV 근사 검색입니다. 확정·추천 시점에 원래 말이 사전·보호·
 * 조사·어미 형태 어디에도 걸리지 않는 미등록어(OOV)일 때만
 * 자모 시퀀스 근사 검색을 돌립니다.
 *
 * 비용 함수에 터치 좌표계를 통합했습니다.
 * - 이웃 키(경계 0.35칸 안쪽 후보와 같은 좌표계) 치환: 낮은 비용
 * - 백스페이스/스페이스 인접 모음 삽입·삭제: 중간 이하 비용
 * - 인접 두 키 전치: 중간 비용
 * - 키 중앙 탭으로 보이는 치환·일반 삽입삭제: 높은 비용
 * 후보 사전은 koDict + 추천 전용 + 확장 목록(약 1,000단어)입니다.
 * 2~3만 단어 Trie는 만들지 않았고, 자모 길이·첫 자모로 미리
 * 걸러 빔처럼 상위 후보만 남기는 방식으로 같은 자리에서 동작하게
 * 했습니다. 마감(기본 40ms)을 넘기면 그때까지 찾은 후보만 씁니다.
 *
 * v2.29: 오픈소스 한국어 빈도 목록(WordFrequency, hermitdave/
 * FrequencyWords MIT 상위 6,000개)을 동점 정렬에 넣었습니다.
 * 자모 비용이 똑같은 후보가 둘 이상이면 더 흔히 쓰는 말이 1위가
 * 됩니다. 새 후보를 만들거나 자동 교체 기준(비용·마진)을 낮추지는
 * 않으므로 원래 보수적인 교정 범위는 그대로입니다.
 * 또한 터치 좌표가 누른 키 경계에 걸린 자리는 이웃 키 치환 비용을
 * 조금 더 낮춰(×0.8) 먼저 보게 했습니다. (키 중앙 탭은 그대로)
 */
private val neighborJamoCache = HashMap<String, Set<String>>()

/** 이웃 키 집합을 한 번만 계산해 재사용합니다. (OOV 비용 함수용) */
private fun neighborJamo(key: String): Set<String> =
    neighborJamoCache.getOrPut(key) {
        KeyGeometry.neighbors(key, maxDistance = 1f).toSet()
    }

// v2.29: OOV 가중 편집 거리 안쪽 루프에서 글자->문자열 변환과
// 이웃 집합 조회를 매번 새로 하지 않도록 글자 단위로 캐시합니다.
private val neighborJamoCharCache = HashMap<Char, Set<String>>()
private val jamoCharText = HashMap<Char, String>()

private fun jamoText(c: Char): String = jamoCharText.getOrPut(c) { c.toString() }

private fun neighborJamoOf(c: Char): Set<String> =
    neighborJamoCharCache.getOrPut(c) { neighborJamo(jamoText(c)) }

/** ㅔ↔ㅣ, ㅡ↔ㅜ, ㅐ↔ㅔ, ㅏ↔ㅣ 처럼 손가락이 헷갈리기 쉬운 모음 쌍입니다. */
private fun isConfusableVowelPair(x: Char, y: Char): Boolean =
    (x == 'ㅔ' && y == 'ㅣ') || (x == 'ㅣ' && y == 'ㅔ') ||
        (x == 'ㅡ' && y == 'ㅜ') || (x == 'ㅜ' && y == 'ㅡ') ||
        (x == 'ㅐ' && y == 'ㅔ') || (x == 'ㅔ' && y == 'ㅐ') ||
        (x == 'ㅏ' && y == 'ㅣ') || (x == 'ㅣ' && y == 'ㅏ')

/** 쌍모음·쌍자음을 실제 키 위치로 되돌립니다. 예: ㅛ->ㅗ, ㄲ->ㄱ */
private fun baseJamoOf(key: Char): Char = when (key) {
    'ㅑ' -> 'ㅏ'; 'ㅒ' -> 'ㅐ'; 'ㅕ' -> 'ㅓ'; 'ㅖ' -> 'ㅔ'
    'ㅛ' -> 'ㅗ'; 'ㅠ' -> 'ㅜ'
    'ㄲ' -> 'ㄱ'; 'ㄸ' -> 'ㄷ'; 'ㅃ' -> 'ㅂ'; 'ㅆ' -> 'ㅅ'; 'ㅉ' -> 'ㅈ'
    else -> key
}

/**
 * SymSpell(MIT, wolfgarbe/SymSpell) 방식 자모 삭제 인덱스입니다.
 * 사전 단어의 자모 시퀀스에서 최대 2개를 지운 변형을 미리
 * 만들어 두고, 조회할 때도 같은 변형을 만들어 겹치는 단어를
 * 유력 후보로 먼저 봅니다. 삭제 인덱스만으로는 가중 비용이
 * 낮은 편집 거리 3 후보(예: 이웃 키 치환 3회)를 놓칠 수
 * 있어, 첫 자모 이웃 버킷의 나머지 단어도 이어서 봅니다.
 * 마감 안에 다 보면 기존 전체 스캔과 같은 후보가 나오고,
 * 마감이 먼저 오면 유력 후보부터 본 상태로 끊깁니다.
 * 자모 시퀀스는 인덱스에 캐시해 후보마다 다시 풀지 않습니다.
 */
private class OovIndex(
    val jamoByWord: Map<String, String>,
    val deleteIndex: Map<String, List<String>>,
    val firstJamoBuckets: Map<String, List<String>>
)

@Volatile
private var oovIndex: OovIndex? = null

/** 자모 시퀀스에서 최대 [depth]개를 지운 변형 집합입니다. */
private fun jamoDeletes(jamo: String, depth: Int): Set<String> {
    var frontier = setOf(jamo)
    val all = HashSet<String>()
    repeat(depth) {
        val next = HashSet<String>()
        for (variant in frontier) {
            for (i in variant.indices) {
                next.add(variant.removeRange(i, i + 1))
            }
        }
        all.addAll(next)
        frontier = next
    }
    return all
}

private fun buildOovIndex(): OovIndex {
    val dictionary = koDict + suggestionOnlyWords +
        OovDictionary.words + userDictionary
    val jamoByWord = HashMap<String, String>(dictionary.size)
    val deleteIndex = HashMap<String, ArrayList<String>>()
    val buckets = HashMap<String, ArrayList<String>>()
    for (candidate in dictionary) {
        val candJamo = jamoSequence(candidate)
        if (candJamo.isEmpty()) continue
        jamoByWord[candidate] = candJamo
        buckets.getOrPut(candJamo[0].toString()) { ArrayList() }
            .add(candidate)
        for (variant in jamoDeletes(candJamo, 2)) {
            deleteIndex.getOrPut(variant) { ArrayList() }
                .add(candidate)
        }
    }
    return OovIndex(jamoByWord, deleteIndex, buckets)
}

private fun oovIndex(): OovIndex {
    oovIndex?.let { return it }
    synchronized(this) {
        oovIndex?.let { return it }
        val built = buildOovIndex()
        oovIndex = built
        return built
    }
}

fun oovCandidates(
    word: String,
    touches: List<Pair<Float, Float>?>? = null,
    deadlineMs: Long = System.currentTimeMillis() + 40,
    presses: List<String>? = null
): List<OovCandidate> {
    if (word.length < 2 || word.length > 12) return emptyList()
    if (word.any { it.isDigit() }) return emptyList()
    if (CorrectionGuard.isBlocked(word)) return emptyList()
    if (isRecognizedWord(word)) return emptyList()
    val target = jamoSequence(word)
    if (target.length < 3) return emptyList()
    val nearBackspace = KeyGeometry.nearBackspaceVowels()
    val nearSpace = KeyGeometry.nearSpaceVowels()
    // 터치 경계 단서가 있으면 이웃 키 치환 비용을 더 낮춥니다.
    val hasTouchEvidence = touches?.any { it != null } == true
    val neighborCost = if (hasTouchEvidence) 0.3 else 0.45
    // 자모 자리별로 손가락이 키 경계에 걸친 터치가 있는지 봅니다.
    // 누른 키 기록과 자모 시퀀스가 1:1로 맞을 때만(복합모음·쌍받침
    // 없이 한 번 누름 = 한 자모) 적용합니다.
    val boundaryPositions = boundaryTouchPositions(
        presses, touches, target
    )
    val index = oovIndex()
    // 1) 삭제 인덱스로 유력 후보를 먼저 모읍니다.
    val priority = LinkedHashSet<String>()
    index.deleteIndex[target]?.let { priority.addAll(it) }
    for (variant in jamoDeletes(target, 2)) {
        index.deleteIndex[variant]?.let { priority.addAll(it) }
    }
    // 2) 첫 자모가 같거나 이웃 키인 나머지 버킷을 이어 봅니다.
    val firstA = target[0].toString()
    val rest = ArrayList<String>()
    val firstKeys = neighborJamo(firstA) + firstA
    for (key in firstKeys) {
        index.firstJamoBuckets[key]?.let { bucket ->
            for (candidate in bucket) {
                if (candidate !in priority) rest.add(candidate)
            }
        }
    }
    val best = ArrayList<OovCandidate>()
    var checked = 0
    for (candidate in priority + rest) {
        if (candidate == word) continue
        if (kotlin.math.abs(candidate.length - word.length) > 2) {
            continue
        }
        if (++checked % 64 == 0 &&
            System.currentTimeMillis() > deadlineMs
        ) {
            break
        }
        val candJamo = index.jamoByWord[candidate] ?: continue
        if (kotlin.math.abs(candJamo.length - target.length) > 2) {
            continue
        }
        // 첫 자모가 같거나 이웃 키일 때만 봅니다. (기존 가지치기)
        val firstB = candJamo[0].toString()
        if (firstA != firstB && firstB !in neighborJamo(firstA)) {
            continue
        }
        val cost = weightedJamoDistance(
            target, candJamo, neighborCost, nearBackspace, nearSpace,
            boundaryPositions
        )
        if (cost <= 1.6) {
            best.add(OovCandidate(candidate, cost))
            best.sortWith(oovCandidateOrder)
            while (best.size > 5) best.removeAt(best.lastIndex)
        }
    }
    return best.sortedWith(oovCandidateOrder)
}

/**
 * OOV 후보 정렬입니다. 비용이 낮은 순서가 먼저이고, 비용이 같으면
 * 한국어 빈도 순위가 높은 말(작은 rank)이 먼저입니다.
 * v2.29: 예전에는 비용이 같은 후보의 순서가 사전 Set 순서에 따라
 * 달라졌는데, 이제는 더 흔히 쓰는 말이 추천 1순위가 됩니다.
 */
private val oovCandidateOrder: Comparator<OovCandidate> =
    compareBy<OovCandidate>(
        { it.cost },
        { WordFrequency.rank(it.word) },
        { it.word.length },
        { it.word }
    )

/**
 * 누른 키와 터치 좌표가 자모 자리와 1:1로 맞을 때, 손가락이 키 경계
 * 0.35칸 안쪽에 걸려 이웃 키가 후보에 오른 자리를 표시합니다.
 * 예를 들어 ㅂ의 오른쪽 경계를 눌렀으면 그 자리가 true입니다.
 * 자리 수가 다르거나(복합모음 등) 경계 터치가 없으면 null입니다.
 */
private fun boundaryTouchPositions(
    presses: List<String>?,
    touches: List<Pair<Float, Float>?>?,
    target: String
): BooleanArray? {
    if (presses == null || touches == null) return null
    if (presses.size != touches.size) return null
    if (presses.size != target.length) return null
    var any = false
    val out = BooleanArray(target.length)
    for (i in presses.indices) {
        val press = presses[i]
        if (press.length != 1 || press[0] != target[i]) continue
        val touch = touches[i] ?: continue
        val near = KeyGeometry.touchNeighbors(
            press, touch.first, touch.second
        )
        if (near.isNotEmpty()) {
            out[i] = true
            any = true
        }
    }
    return if (any) out else null
}

/** 가중 자모 편집 거리입니다. 전치(인접 두 키 바꿈)도 봅니다. */
private fun weightedJamoDistance(
    a: String,
    b: String,
    neighborCost: Double,
    nearBackspace: Set<String>,
    nearSpace: Set<String>,
    boundaryPositions: BooleanArray? = null
): Double {
    fun insertCost(ch: Char): Double =
        if (jamoText(ch) in nearBackspace || jamoText(ch) in nearSpace) {
            0.5
        } else {
            0.9
        }
    fun substituteCost(position: Int, x: Char, y: Char): Double {
        if (x == y) return 0.0
        // ㅔ↔ㅣ, ㅡ↔ㅜ, ㅐ↔ㅔ, ㅏ↔ㅣ 한 쌍은 기존 예외와 같게
        // 낮은 비용으로 봅니다. (v2.29: 자리마다 setOf를 새로 만들던
        // 것을 글자 비교로 바꿔 OOV 검색 안에서 할당을 줄였습니다)
        if (isConfusableVowelPair(x, y)) return 0.4
        val ys = jamoText(y)
        return if (ys in neighborJamoOf(x) ||
            jamoText(baseJamoOf(y)) in neighborJamoOf(baseJamoOf(x))
        ) {
            // v2.29: 손가락이 이 자리의 키 경계에 걸쳐 눌렸으면
            // 이웃 키 치환 비용을 조금 더 낮춰 유력 후보로 봅니다.
            if (boundaryPositions != null &&
                position < boundaryPositions.size &&
                boundaryPositions[position]
            ) {
                neighborCost * 0.8
            } else {
                neighborCost
            }
        } else {
            1.0
        }
    }
    val n = a.length
    val m = b.length
    var prevPrev = DoubleArray(m + 1)
    var prev = DoubleArray(m + 1)
    var cur = DoubleArray(m + 1)
    for (j in 0..m) prev[j] = (0 until j).sumOf { insertCost(b[it]) }
    for (i in 1..n) {
        cur[0] = (0 until i).sumOf { insertCost(a[it]) }
        for (j in 1..m) {
            var bestCost = minOf(
                prev[j] + insertCost(a[i - 1]),
                cur[j - 1] + insertCost(b[j - 1]),
                prev[j - 1] + substituteCost(
                    i - 1, a[i - 1], b[j - 1]
                )
            )
            if (i > 1 && j > 1 &&
                a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]
            ) {
                bestCost = minOf(bestCost, prevPrev[j - 2] + 0.6)
            }
            cur[j] = bestCost
        }
        val tmp = prevPrev
        prevPrev = prev
        prev = cur
        cur = tmp
    }
    return prev[m]
}

/**
 * OOV 추천 후보입니다. 애매하면 추천 줄에만 보여줍니다.
 * 비용이 너무 크면 후보를 내지 않습니다.
 */
fun oovSuggestion(
    word: String,
    presses: List<String> = emptyList(),
    touches: List<Pair<Float, Float>?>? = null
): String? {
    val candidates = oovCandidates(word, touches, presses = presses)
    val first = candidates.firstOrNull() ?: return null
    return if (first.cost <= 1.1) first.word else null
}

/**
 * OOV 자동 교체 후보입니다. 백그라운드에서 돌리고, 커서 앞이
 * 아직 원문+공백일 때만 교체하는 가드와 함께 씁니다.
 * 1위 비용이 낮고 2위와 마진이 충분하며, 낱자가 섞였거나
 * 터치 단서가 있을 때만 자동 교체합니다. 맞춤법성 오타는
 * 여기서 자동 교체하지 않고 추천 줄로만 보냅니다.
 */
fun oovAutoCorrection(
    word: String,
    presses: List<String> = emptyList(),
    touches: List<Pair<Float, Float>?>? = null
): String? {
    val candidates = oovCandidates(word, touches, presses = presses)
    val first = candidates.firstOrNull() ?: return null
    val secondCost = candidates.getOrNull(1)?.cost ?: Double.MAX_VALUE
    val hasEvidence = isWeird(word) ||
        touches?.any { it != null } == true
    if (!hasEvidence) return null
    if (first.cost > 0.5) return null
    if (secondCost - first.cost < 0.35) return null
    return first.word
}


// =====================================================================
// v2.31 일반 오타 교정 엔진 연결
// 특정 낱말 1:1 치환표 대신, 누른 키의 인접 관계(KeyGeometry)와
// 모음·받침 편집 규칙으로 후보를 만들고 사전(koDict·WordFrequency·
// OovDictionary·일반 어휘)과 형태 규칙으로 확인합니다.
// =====================================================================

/** 점(.) 초성 약어(ㅌ.ㄱ)를 펼칠 때 보는 낱말 목록입니다. */
private val engineAbbrevVocabulary: Set<String> by lazy {
    koDict + exactProtectedWords + wholeOnlyProtectedWords +
        suggestionOnlyWords + GeneralTypoEngine.lexicon +
        OovDictionary.words + userDictionary
}

/**
 * 일반 엔진이 목표 낱말로 인정하는 "단단한" 후보인지 봅니다.
 * 통째 사전 말·활용형·조사 붙은 꼴·어미 붙은 꼴입니다. 자동 교정은
 * 이 등급만 씁니다.
 */
private fun engineStrongTarget(candidate: String): Boolean {
    if (candidate in koDict || candidate in GeneralTypoEngine.lexicon ||
        candidate in exactProtectedWords || candidate in wholeOnlyProtectedWords ||
        candidate in suggestionOnlyWords || candidate in OovDictionary.words ||
        candidate in userDictionary || candidate in commonVerbForms ||
        WordFrequency.isKnown(candidate)
    ) {
        return true
    }
    if (isEndingForm(candidate) || isCompoundEndingCandidate(candidate) ||
        hasCorrectParticleForm(candidate) || isSegmentedDictWord(candidate) ||
        isParticleSegmentedWord(candidate) || isNeunjiDeunjiForm(candidate) ||
        isOneSyllableParticleForm(candidate) || isRiEndingForm(candidate) ||
        isSuggestionRecognized(candidate)
    ) {
        return true
    }
    return engineAffixed(candidate) || engineInflected(candidate)
}

/**
 * 자동 교정에 쓸 수 있는 "단단한" 후보입니다. 추천 전용 말
 * (suggestionOnlyWords)·빈도 목록에만 있는 말·두 사전 말의 합성일
 * 뿐인 후보·형태만 맞는 합성은 뺍니다. 예: 가줘 -> 가져(빈도 목록에만
 * 있는 말)나 숙소 -> 수고(수+고 합성)는 자동으로 바꾸지 않습니다.
 */
private fun engineAutoStrong(candidate: String): Boolean {
    if (candidate in suggestionOnlyWords) return false
    for (stem in suggestionOnlyWords) {
        if (candidate.length > stem.length && candidate.startsWith(stem)) return false
    }
    if (candidate in koDict || candidate in GeneralTypoEngine.lexicon ||
        candidate in exactProtectedWords || candidate in wholeOnlyProtectedWords ||
        candidate in OovDictionary.words || candidate in userDictionary ||
        candidate in commonVerbForms
    ) {
        return true
    }
    if (isEndingForm(candidate) || isCompoundEndingCandidate(candidate) ||
        hasCorrectParticleForm(candidate) || isParticleSegmentedWord(candidate) ||
        isNeunjiDeunjiForm(candidate) || isOneSyllableParticleForm(candidate) ||
        isRiEndingForm(candidate)
    ) {
        return true
    }
    return engineAffixed(candidate) || engineInflected(candidate)
}

/** 일반 엔진이 목표 낱말로 인정하는지 봅니다. (추천에서는 두 단어 합성도 허용) */
private fun engineIsTarget(candidate: String): Boolean {
    return engineStrongTarget(candidate) || engineSegmented(candidate)
}

/** 뒤에 조사·어미가 붙은 꼴인지 봅니다. 예: 싶은+건, 아무+에게도 */
private fun engineAffixed(candidate: String): Boolean {
    if (candidate.length < 2) return false
    for (i in 1 until candidate.length) {
        val left = candidate.substring(0, i)
        val right = candidate.substring(i)
        if (!engineKnownPart(left)) continue
        if (right in engineSuffixes && left.length >= 2) return true
        if (right in particles && left.length >= 2) return true
        if (right in commonEndings && left.length >= 2) return true
        if (left in commonStemForms && right in commonEndings) return true
    }
    return false
}

/** 조사가 어간 받침과 맞는 꼴인지 봅니다. 예: 아무에게도, 우유가, 학교로 */
private val engineParticleSuffixes = listOf(
    "에게서", "한테서", "에게도", "에게만", "에게는", "에게",
    "에서도", "에서만", "에서는", "에서",
    "으로도", "으로만", "으로는", "으로",
    "부터는", "까지는", "처럼은", "보다는", "한테도", "한테",
    "부터", "까지", "처럼", "보다", "에도", "에만", "에는",
    "도", "만", "은", "는", "이", "가", "을", "를", "의", "에", "로", "와", "과", "랑"
)

private fun engineParticleFormValid(stem: String, suffix: String): Boolean {
    if (stem.isEmpty()) return false
    val dec = HangulComposer.decompose(stem.last()) ?: return false
    val hasBatchim = dec.third.isNotEmpty()
    return when (suffix) {
        "이", "은", "을", "과" -> hasBatchim
        "가", "는", "를", "와" -> !hasBatchim
        "로" -> !hasBatchim || dec.third == "ㄹ"
        "으로" -> hasBatchim && dec.third != "ㄹ"
        "으로도", "으로만", "으로는" -> hasBatchim && dec.third != "ㄹ"
        else -> true
    }
}

/** 정상어 보호에만 쓰는 좁은 조사·어미 확인입니다. (수저아·플레이수처럼 아직 고칠 말은 빼려고 좁힙니다) */
private fun engineProtectAffixed(word: String): Boolean {
    if (word.length < 3) return false
    for (i in 1 until word.length) {
        val left = word.substring(0, i)
        val right = word.substring(i)
        if (!engineKnownPart(left)) continue
        if (right in engineParticleSuffixes) {
            if (engineParticleFormValid(left, right)) return true
            // 조사가 어간 받침과 맞지 않으면(학교으로) 보호하지 않고
            // 기존 조사 교정(학교로)에 맡깁니다.
            continue
        }
        if (left in wholeOnlyProtectedWords || left in exactProtectedWords) {
            if (right in engineSuffixes || right in commonEndings) return true
        }
        if (right.length >= 2 && right in engineSuffixes) return true
        if (right.length >= 2 && right in commonEndings) return true
    }
    return false
}

/**
 * 후보 정렬 등급입니다.
 * 0 = 통째 사전 말(koDict·일반 어휘·빈도 목록·활용형 사전)
 * 1 = 어미·조사·활용형태로 인정되는 말
 * 2 = 두 사전 말의 합성일 뿐인 말
 */
private fun engineTier(candidate: String): Int {
    if (candidate in koDict || candidate in GeneralTypoEngine.lexicon ||
        candidate in exactProtectedWords || candidate in wholeOnlyProtectedWords ||
        candidate in suggestionOnlyWords || candidate in OovDictionary.words ||
        candidate in userDictionary || candidate in commonVerbForms ||
        WordFrequency.isKnown(candidate)
    ) {
        return 0
    }
    if (engineStrongTarget(candidate)) return 1
    return 2
}

/** 사전 말·일반 어휘·빈도 목록에 있는 부분인지 봅니다. */
private fun engineKnownPart(part: String): Boolean =
    part in koDict || part in GeneralTypoEngine.lexicon ||
        part in OovDictionary.words || part in exactProtectedWords ||
        part in wholeOnlyProtectedWords || WordFrequency.isKnown(part)

/** 흔히 붙는 조사·어미입니다. (일반 엔진 후보 확인용) */
private val engineSuffixes = setOf(
    "은", "는", "을", "를", "이", "가", "의", "도", "에", "만", "로",
    "와", "과", "랑", "건", "거", "게", "게요", "거야", "요", "지",
    "고", "면", "서", "다", "던", "죠", "네", "군", "자", "야", "어", "아",
    "에서", "에서도", "에게", "에게도", "에게는", "에서는", "으로", "으로도",
    "으로는", "에도", "에만", "에는", "부터", "까지", "처럼", "보다",
    "한테", "한테도", "입니다", "이에요", "예요", "거예요", "거든", "는데"
)

/**
 * 사전 부분 두 개가 이어진 말인지 봅니다. 예: 최소+화면,
 * 싶은+건(빈도 목록의 싶은 + 어미 건).
 */
private fun engineSegmented(candidate: String): Boolean {
    if (candidate.length < 2) return false
    for (i in 1 until candidate.length) {
        val left = candidate.substring(0, i)
        val right = candidate.substring(i)
        if (engineKnownPart(left) && engineKnownPart(right)) return true
    }
    return false
}

/**
 * 사전 어간의 활용형인지 봅니다. 예: 올라가(빈도)+ㄴ -> 올라간,
 * 올라가+는 -> 올라가는, 올라가+다 -> 올라가다
 */
private fun engineInflected(candidate: String): Boolean {
    if (candidate.length < 3) return false
    if (candidate.endsWith("다")) {
        val stem = candidate.dropLast(1)
        if (stem.length >= 2 && engineKnownPart(stem)) return true
    }
    // 받침 ㄴ·ㄹ 관형사형: 어간 마지막 음절에 받침만 붙은 꼴.
    val last = HangulComposer.decompose(candidate.last()) ?: return false
    if (last.third == "ㄴ" || last.third == "ㄹ") {
        val bare = HangulComposer.compose(last.first, last.second)
        val stem = candidate.dropLast(1) + bare
        if (stem.length >= 2 && engineKnownPart(stem)) return true
    }
    return false
}

/** 후보 정렬에 쓰는 빈도 순위입니다. 목록에 없으면 맨 뒤로 갑니다. */
private fun engineRank(word: String): Int {
    val direct = WordFrequency.rank(word)
    if (direct != WordFrequency.UNKNOWN) return direct
    var best = WordFrequency.UNKNOWN
    for (i in 1 until word.length) {
        val left = word.substring(0, i)
        if (engineKnownPart(left)) {
            best = minOf(best, WordFrequency.rank(left))
        }
    }
    return best
}

/**
 * 확정 순간 자동 교정입니다. 기존 보수 규칙을 따라 모음 교환·받침
 * ㅁ/ㅇ 삽입·키 삭제처럼 이미 자동 허용하던 연산이면서, 비슷한 비용의
 * 다른 후보가 없고 비용이 0.95 이하일 때만 바꿉니다.
 */
private fun legacyProtectedForEngine(word: String): Boolean =
    isSegmentedDictWord(word) || isParticleSegmentedWord(word) ||
        isOneSyllableParticleForm(word) || isNeunjiDeunjiForm(word) ||
        isRiEndingForm(word) || isEndingForm(word) ||
        isSuggestionRecognized(word) || isWholeOnlyParticleForm(word) ||
        isCompoundEndingCandidate(word) || (word != "할수" && word in commonForms)

private fun generalEngineCorrection(
    word: String,
    presses: List<String>
): String? {
    if (word.isEmpty() || word.any { it.isDigit() }) return null
    if (presses.size < 2 || presses.size > 14) return null
    // 기존 확정 보호 검사가 지키던 정상어(수장·서비·한두·칼라)는
    // 엔진 자동 교정에서도 건드리지 않습니다.
    if (legacyProtectedForEngine(word)) return null
    val matches = GeneralTypoEngine.findMatches(
        word, presses, maxCost = 0.95,
        deadlineMs = System.currentTimeMillis() + 15,
        isTarget = { engineIsTarget(it) },
        rankOf = { engineRank(it) },
        tierOf = { engineTier(it) },
        narrowAutoOnly = word.length < 3
    )
    if (matches.isEmpty()) return null
    val strong = matches.filter { engineAutoStrong(it.word) }
    if (strong.isEmpty()) return null
    val best = matches.filter {
        it.autoEligible && !it.risky && engineAutoStrong(it.word)
    }.minWithOrNull(
        compareBy({ it.cost }, { engineTier(it.word) }, { engineRank(it.word) }, { it.word })
    ) ?: return null
    if (best.cost > 0.95) return null
    val rival = strong.firstOrNull { it.word != best.word }
    if (rival != null && rival.cost < best.cost + 0.25) return null
    return best.word
}

/** 추천 줄 후보입니다. 비용이 낮고 빈도가 높은 1순위 후보를 보여줍니다. */
private fun generalEngineSuggestion(
    word: String,
    presses: List<String>
): String? {
    if (word.isEmpty() || word.any { it.isDigit() }) return null
    if (presses.size < 2 || presses.size > 14) return null
    // 추천 전용 말(멘트·바꿀…)이 이미 제대로 된 형태면 더 제안하지 않습니다.
    if (isSuggestionRecognized(word) && word !in koDict) {
        for (stem in suggestionOnlyWords) {
            if (word.startsWith(stem)) return null
        }
    }
    val matches = GeneralTypoEngine.findMatches(
        word, presses, maxCost = 1.0,
        deadlineMs = System.currentTimeMillis() + 35,
        isTarget = { engineIsTarget(it) },
        rankOf = { engineRank(it) },
        tierOf = { engineTier(it) }
    )
    val strong = matches.filter { !it.risky && engineStrongTarget(it.word) }
    if (strong.isEmpty()) return null
    val minCost = strong.minOf { it.cost }
    // 비용이 가장 낮은 후보에서 0.36 이내에 더 확실한(통째 사전 말)
    // 후보가 있으면 그쪽을 보여줍니다.
    // 예: 채소화면 -> 채소+하면(형태, 0.55)보다 최소화면(사전 말, 0.90)
    val close = strong.filter { it.cost <= minCost + 0.36 + 1e-9 }
    return close.minWithOrNull(
        compareBy(
            { engineTier(it.word) },
            { it.cost },
            { engineRank(it.word) },
            { it.word }
        )
    )?.word
}

/**
 * v2.31: 사전·빈도 목록에 있는 흔한 정상어인지 봅니다.
 * 자동 교정과 추천 모두에서 원래 말을 지키는 데 씁니다.
 * - 사전(koDict·OovDictionary·일반 어휘·보호 목록)에 있는 말
 * - WordFrequency 상위 6,000개에 있는 말
 * - 같은 말을 두 번 이은 꼴: 하루하루 (하루 in WordFrequency)
 * - 흔한 어근: 정확 (정확히·정확한·정확하게가 WordFrequency에 있음)
 */
private val engineRootSuffixes = listOf(
    "히", "게", "한", "하게", "하고", "하면", "해서", "하다", "해",
    "은", "는", "을", "를", "이", "가", "도", "만", "에", "으로", "로",
    "와", "과", "의", "부터", "까지", "처럼", "보다"
)

private fun isCommonKnownWord(word: String): Boolean {
    if (word.isEmpty()) return false
    // 맞춤법 치환표에 있는 말(할수 -> 할 수, 안되 -> 안 돼)은 보호하지 않고
    // 기존 치환 경로가 처리하게 둡니다.
    koReplacementMap[word]?.let { if (it != word) return false }
    if (word in koDict || word in exactProtectedWords ||
        word in wholeOnlyProtectedWords || word in suggestionOnlyWords ||
        word in GeneralTypoEngine.lexicon || word in OovDictionary.words ||
        word in userDictionary || word in commonVerbForms
    ) {
        return true
    }
    if (WordFrequency.isKnown(word)) return true
    if (isEndingForm(word) || isCompoundEndingCandidate(word)) return true
    // 조사·어미가 붙은 꼴: 아무에게도(아무+에게도), 오후에는(오후+에는)
    if (engineProtectAffixed(word)) return true
    if (word.length >= 4 && word.length % 2 == 0) {
        val half = word.substring(0, word.length / 2)
        if (half == word.substring(word.length / 2) &&
            (WordFrequency.isKnown(half) || half in koDict)
        ) {
            return true
        }
    }
    if (word.length >= 2) {
        var knownForms = 0
        for (suffix in engineRootSuffixes) {
            if (WordFrequency.isKnown(word + suffix)) {
                knownForms++
                if (knownForms >= 2) return true
            }
        }
    }
    return false
}
}
