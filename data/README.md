# 단어 데이터

FastText 벡터와 국립국어원 사전에서 게임에 쓸 단어와 벡터를 만들어요. 결과물 `out/`은 git에 올리지 않아요.

## 만들기

Windows PC의 Git Bash, 이 폴더에서 실행해요. 원본은 약 2.2GB예요.

```bash
pip install -r requirements.txt
python -m pytest
bash download.sh
python build_words.py
```

## 정답 뽑기

```bash
python answers.py review     # 후보 900개를 out/review.txt에 저장
# review.txt에서 어색한 단어를 지운다
python answers.py draw       # 365개를 추첨해 out/answers.csv에 저장
python answers.py draw --out answers.local.csv --count 60   # 로컬 확인용
```

- 후보는 한국어기초사전 등급이 있는 2~4글자 명사예요. 초급·중급 70%, 고급 30%로 섞어요.
- 매일 즉석에서 뽑지 않고 미리 뽑아 둬요. 서버가 다시 켜져도 정답이 바뀌지 않아요.
- 이미 있는 정답 파일은 덮어쓰지 않고, 다른 `answers*.csv`에 쓴 단어는 피해요.
- 추첨 시드는 남기지 않아요. 코드가 공개돼 있어 시드를 알면 정답을 다시 만들 수 있어요.

## 파일

| 파일 | 내용 |
|---|---|
| blocklist.txt | 추측도 안 되고 목록에도 안 나오는 단어 |
| extra_words.txt | 사전에 없지만 받아주는 요즘 단어 |
| out/words.txt | 단어 목록, 많이 쓰인 순 |
| out/vectors.f32 | words.txt와 같은 순서의 벡터. little-endian float32, 단어당 300개, 길이 1 |
| out/review_candidates.tsv | 차단 여부를 사람이 볼 단어 |
