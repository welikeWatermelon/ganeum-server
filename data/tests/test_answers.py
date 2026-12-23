import random

from answers import Pools, build_pools, draw, keep_reviewed, load_answers, save_answers
from wordlist import Entry

EASY = [f"쉬움{c}" for c in "가나다라마바사아자차"]
HARD = [f"고급{c}" for c in "가나다라마"]


def entry(word, level, pos=("명사",)):
    return Entry(word, set(pos), ["뜻"], level)


def test_등급과_품사와_길이로_풀을_나눈다():
    entries = {e.word: e for e in [
        entry("사다리", "초급"), entry("막차", "중급"), entry("백조", "고급"),
        entry("달리다", "초급", ("동사",)), entry("오늘", "초급", ("명사", "부사")),
        entry("책", "초급"), entry("보칙", None)]}
    pools = build_pools([*entries, "유튜브"], entries)
    assert pools == Pools(easy=["사다리", "막차"], hard=["백조"])


def test_드문_단어는_풀에_넣지_않는다():
    entries = {w: entry(w, "초급") for w in ["사다리", "막차"]}
    assert build_pools(["사다리", "막차"], entries, max_rank=1).easy == ["사다리"]


def test_비율에_맞춰_겹치지_않게_뽑는다():
    got = draw(Pools(EASY, HARD), 10, hard_ratio=0.3, avoid=set(), rng=random.Random(1))
    assert len(set(got)) == 10
    assert sum(w in HARD for w in got) == 3


def test_이미_쓴_단어는_피한다():
    got = draw(Pools(EASY, HARD), 5, hard_ratio=0.2, avoid=set(EASY[:6]) | {HARD[0]}, rng=random.Random(1))
    assert not set(got) & (set(EASY[:6]) | {HARD[0]})


def test_저장한_파일을_다시_읽는다(tmp_path):
    p = tmp_path / "answers.csv"
    save_answers(p, ["사다리", "막차"], first_no=366)
    assert p.read_text(encoding="utf-8") == "366,사다리\n367,막차\n"
    assert load_answers(p) == {366: "사다리", 367: "막차"}


def test_검수를_통과한_단어만_남긴다():
    assert keep_reviewed(Pools(["사다리", "이때"], ["백조"]), {"사다리", "백조"}) == Pools(["사다리"], ["백조"])
