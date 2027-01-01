# 제3자 오픈소스 고지 (test01 · 오타없는 키보드)

v2.29에서 검토·채택한 오픈소스와 고지입니다. 앱 안에서는
`app/src/main/assets/licenses/FrequencyWords-MIT.txt`와 설정 화면 맨 아래
문구로도 확인할 수 있습니다.

## 채택

### 1. FrequencyWords — 한국어·영어 빈도 목록 (MIT)
- 저장소: https://github.com/hermitdave/FrequencyWords
- 라이선스: MIT License, Copyright (c) 2016 Hermit Dave
- 사용 파일: `content/2018/ko/ko_50k.txt`
  (영어 자막·웹 대화 기반 한국어 빈도 목록 50,000개, `낱말 빈도` 형식)
- 앱에 담은 것: 한글 2~8음절 상위 6,000개를 빈도 순서 그대로
  `app/src/main/java/com/example/test01/WordFrequency.kt`에 넣었습니다.
  원본 파일 전체(695KB)를 넣지 않고 순위 조회에 필요한 낱말만 담았습니다.
- v2.31 추가 — 같은 저장소의 `content/2018/en/en_50k.txt`에서 소문자
  알파벳 2~14글자 상위 10,000개를 뽑아
  `app/src/main/java/com/example/test01/EnglishFrequency.kt`에 넣었습니다.
  영문 오타 후보의 빈도 순위와 이미 아는 영단어 보호 판정에 씁니다.
  같은 `assets/licenses/FrequencyWords-MIT.txt` 라이선스가 적용됩니다.
- 쓰는 곳 (모두 "고르는 순서"에만 쓰고 후보를 새로 만들지 않습니다):
  - `TypoCorrector.completions` — 완성 후보를 빈도 높은 말부터
  - `TypoCorrector.oovCandidates` — 비용이 같은 OOV 후보의 동점 정렬
  - `TypoCorrector.segmentedLongCorrection` — 비용이 같은 구간 후보 정렬
  - `TypoCorrector.layoutSuggestion` — 영타→한타 변환 결과가 흔한 말이면 추천
- 자동 교체 문턱(비용·1·2위 마진)과 사전 보호 목록은 바꾸지 않았습니다.

### 2. SymSpell — 대칭 삭제(symmetric delete) 철자 검색 (MIT)
- 저장소: https://github.com/wolfgarbe/SymSpell (MIT, ★3.5k)
- v2.27에서 자모 단위 삭제 인덱스·첫 자모 버킷을 클린룸으로 구현해
  `oovCandidates`에 이미 적용했습니다. 코드를 복사하지 않았고 알고리즘
  (낱말에서 최대 2개 자모를 지운 변형을 미리 색인해 조회어의 삭제
  변형과 겹치는 낱말을 먼저 보는 방식)만 참고했습니다.
- v2.29에서는 인덱스 경로의 가중 자모 편집 거리 안쪽 루프에서 매 셀마다
  `setOf(...)`를 새로 만들던 것을 글자 비교·글자 단위 캐시로 바꿔
  OOV 검색 시간을 줄였습니다.

### 3. AOSP LatinIME ProximityInfo — 키 근접 보정 개념 (Apache-2.0)
- https://android.googlesource.com/platform/packages/inputmethods/LatinIME/
  (`ProximityInfo.java`, Copyright (C) 2011 The Android Open Source Project,
  Apache License 2.0)
- 코드를 가져오지 않았고, "손가락이 닿은 좌표에서 가까운 키를 후보로
  본다"는 개념만 참고했습니다. test01은 자체 `KeyGeometry` 격자(8칸)로
  v2.20부터 터치 이웃 키를, v2.29부터 키 경계 터치 자리의 이웃 키 치환
  비용을 조금 더 낮추는 방식으로 적용했습니다.

## 검토 후 제외

| 후보 | 라이선스 / 규모 | 제외 이유 |
| --- | --- | --- |
| LeanBitLab/LeanType | GPL-3.0, ★1.3k | 카피레프트. 기존 v2.19에서도 참고만 하고 클린룸으로 구현. 코드 복사 불가 |
| toss/es-hangul | MIT, ★1.9k | JavaScript 전용. 자모 분해·조합은 이미 `HangulComposer`가 IME 조합 상태까지 담당 |
| gtri/bk-tree | Apache-2.0, ★31, 2013년 이후 중단 | 가중 자모 편집 거리는 삼각부등식을 만족하지 않아 BK-tree 가지치기가 안전하지 않고, SymSpell 삭제 인덱스로 이미 같은 목적을 달성 |
| rspeer/wordfreq | NOASSERTION(혼합 데이터 라이선스) | 데이터 라이선스가 깔끔하지 않고 배포 크기 과다 |
| caocaochan/shiberu-yomitan | 라이선스 없음 | 라이선스 파일이 없어 재배포 불가 |
| Ink-14/KKORI, woo6183210-glitch/hangul-spellchecker | 라이선스 없음 | 라이선스 없음. 규칙 기반 맞춤법 검사기로 IME 즉시 교정과 목적이 다름 |
| kexplo/koach, hkjeon13/spellchecker-korean, hanspell 계열 | 라이선스 표기 없음 / 온라인 맞춤법 API | 네이버·부산대 맞춤법 서버 호출(hanspell) 방식이라 오프라인·저지연 요구와 맞지 않음 |
| 형태소 분석기·대용량 사전(mecab-ko-dic·Kiwi 계열) | 수십 MB 이상 사전 | 키보드 IME 예산(수십 ms, APK 약 6MB)에 비해 사전·분석 비용이 너무 큼 |
| mammothb/symspellpy | MIT, ★876 | Python 포트. 알고리즘 참고만 하고 Kotlin으로 직접 구현 |
