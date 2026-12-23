# API 규격 v1

- 주소 앞부분 `/v1`, JSON(UTF-8). 헤더 `X-Install-Id`: 앱이 만든 무작위 UUID, 요청 제한과 재방문 측정에 사용
- 앱이 출시된 뒤에는 응답에 항목을 더하기만 한다. 업데이트하지 않은 앱이 계속 쓰므로, 항목을 빼거나 뜻을 바꾸려면 `/v2`를 만든다
- 오류는 `application/problem+json`이고 `code`로 구분한다
- 서버가 단어를 정리한다: 앞뒤 공백 제거, NFC, 한글 1~20자
- `score`는 코사인 유사도 x 100, 소수 둘째 자리. 음수도 나온다. 화면의 정수 % 표시는 앱이 맡는다
- `rank`는 정답을 뺀 순위. 1000위 밖이면 null

| 요청 | 본문 | 200 응답 |
|---|---|---|
| GET /v1/puzzles/today | 없음 | `{"puzzleNo":1,"date":"2026-12-26","nextPuzzleAt":"2026-12-27T00:00:00+09:00","serverTime":"2026-12-26T21:00:00+09:00","yesterdayAnswer":null}` |
| POST /v1/puzzles/{no}/guesses | `{"word":"하늘"}` | `{"word":"하늘","score":46.44,"rank":13,"correct":false}` |
| POST /v1/puzzles/{no}/hint | 없음 | `{"rank":10,"word":"파도"}` 10위 단어. 정답과 글자가 겹치면 그다음 순위. 공유했는지는 앱이 확인한다 |
| POST /v1/puzzles/{no}/neighbors | `{"answer":"바다"}` | `{"answer":"바다","words":[{"rank":1,"word":"육지","score":54.07}]}` (1000개) |
| POST /v1/visits | 없음, `X-Install-Id` 필수 | 204. 같은 기기는 하루 한 번만 기록 |

오늘 정답은 맞힌 사람만 안다. 자정이 지나면 `today`의 `yesterdayAnswer`로 어제 정답을 알려준다. 첫날은 null. 맞히면 `score` 100.0, `rank` null, `correct` true.

| HTTP | code | 상황 |
|---|---|---|
| 400 | INVALID_REQUEST | 요청 형식 오류 |
| 400 | INVALID_WORD | 한글 1~20자가 아님 |
| 403 | ANSWER_MISMATCH | neighbors의 정답이 틀림 |
| 404 | PUZZLE_NOT_FOUND | 아직 열리지 않았거나 없는 번호 |
| 410 | PUZZLE_CLOSED | 그제 이전 문제. 어제 문제까지는 받는다 |
| 422 | UNKNOWN_WORD | 단어 목록에 없음. 시도 횟수에 넣지 않는다 |
| 429 | RATE_LIMITED | 요청 과다. `Retry-After` 초 |
| 503 | PUZZLE_NOT_READY | 정답이 준비되지 않음 |
