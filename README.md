# 말모이 서버

하루에 한 단어를 뜻으로 맞히는 게임 '말모이'의 서버예요. 추측한 단어와 정답의 유사도와 순위를 계산해요.
앱은 [malmoi-app](https://github.com/welikeWatermelon/malmoi-app)에 있어요.

- Kotlin 2.4, Spring Boot 4.2, JDK 21
- 유사도: FastText 한국어 벡터 88,821개
- API: [docs/api-spec.md](docs/api-spec.md)

## 실행

Windows PC의 PowerShell, 이 폴더에서 실행해요.

```powershell
.\run-local.cmd          # http://localhost:8080
.\gradlew.bat test       # 테스트
```

`data/out`에 단어 파일이 있어야 해요. 만드는 방법은 [data/README.md](data/README.md)에 있어요.

| 환경변수 | 뜻 |
|---|---|
| MALMOI_DATA_DIR | words.txt, vectors.f32가 있는 폴더 |
| MALMOI_ANSWERS_PATH | 정답 파일. 한 줄에 `문제번호,단어` |
| MALMOI_LAUNCH_DATE | 1번 문제가 열리는 날 |
| MALMOI_DB_PATH | 방문 기록 파일. 기본값 malmoi.db |

## 설계

**임베딩 API를 부르지 않아요.** 미리 계산된 벡터를 메모리에 올리고 내적만 해요. 벡터 길이를 1로 맞춰 두어 내적이 곧 코사인 유사도예요. 추측 한 번은 곱셈 300번이에요.

**문제 번호는 날짜로 계산해요.** 자정에 돌아야 하는 작업이 없어서, 작업이 실패해 문제가 안 열리는 일이 없어요. 추측은 문제 번호와 함께 받으므로 23:59에 시작해 00:01에 추측해도 같은 문제로 채점돼요.

**순위는 23시에 다음 날 것까지 만들어 둬요.** 계산은 금방 끝나지만, 정답이 빠졌을 때 자정 한 시간 전에 알 수 있어요. 미리 만든 순위가 없으면 첫 요청이 계산하고 동시에 온 요청은 그 결과를 기다려요.

**상위 1000개는 정답을 보낸 사람에게만 줘요.** 정답을 아는 것 자체가 자격이라 토큰이나 세션이 필요 없어요.

**정답은 응답, 로그, 저장소에 남기지 않아요.** 정답 파일이 잘못돼도 단어가 아니라 줄 번호로 알려요. 단어가 든 객체는 `toString`에 내용이 찍히지 않게 일반 클래스로 뒀어요.

**방문 기록은 SQLite 파일 하나예요.** 앱이 만든 무작위 ID와 날짜만 남기고, 재방문율을 구하는 데 써요.

## 출처

- FastText cc.ko.300: Grave et al., *Learning Word Vectors for 157 Languages*, LREC 2018. [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/). `src/test/resources/data`의 벡터는 여기서 단어 20개를 골라 길이를 1로 맞춘 것이고 같은 라이선스를 따라요.
- 표준국어대사전, 한국어기초사전: 국립국어원. [CC BY-SA 2.0 KR](https://creativecommons.org/licenses/by-sa/2.0/kr/)
