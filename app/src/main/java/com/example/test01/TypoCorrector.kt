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
"됬" to "됐", "됍" to "됨", "됬다" to "됐다", "됬어" to "됐어",
"몇일" to "며칠", "오랫만" to "오랜만", "금새" to "금세",
"어떻해" to "어떻게", "역활" to "역할", "할께" to "할게",
"갈께" to "갈게", "올께" to "올게", "줄께" to "줄게", "볼께" to "볼게",
"해븓고" to "해보고", "븓고" to "보고", "븓요" to "봐요",
"않되" to "안 돼", "안되" to "안 돼", "않돼" to "안 돼",
"되요" to "돼요", "됬요" to "됐어요",
"왠지" to "왠지", "웬지" to "왠지", "왠만" to "웬만",
"깨끗히" to "깨끗이", "솔직히" to "솔직히", "솔직이" to "솔직히",
"일일히" to "일일이", "틈틈히" to "틈틈이", "곰곰히" to "곰곰이",
"어의없" to "어이없", "희안" to "희한", "문안" to "무난",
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
"같이" to "같이", "가치" to "같이",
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

fun correct(text: String): String {
if (text.isBlank()) return text

var result = text
for ((wrong, right) in koReplacements) {
if (result.contains(wrong)) result = result.replace(wrong, right)
}
if (result != text) return result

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
}
