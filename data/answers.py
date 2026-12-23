"""정답 추첨.

매일 자정에 즉석으로 뽑지 않고 미리 뽑아 파일로 저장한다. 서버가 다시 켜져도 같은 날 정답이 같고,
겹치는 단어와 이상한 단어를 미리 걸러낼 수 있다. 시드는 남기지 않는다. 이 코드가 공개돼 있어
시드를 알면 정답을 그대로 다시 만들 수 있기 때문이다.

    python answers.py review            정답 후보 900개를 무작위로 뽑아 out/review.txt에 저장
    (사람이 review.txt에서 어색한 단어를 지운다)
    python answers.py draw              남은 단어에서 365개를 추첨해 out/answers.csv에 저장
    python answers.py draw --out answers.local.csv --count 60   로컬 확인용. 실제 정답과 겹치지 않음
"""
import argparse
import pickle
import random
from pathlib import Path
from typing import NamedTuple

EASY_LEVELS, HARD_LEVELS = {"초급", "중급"}, {"고급"}


class Pools(NamedTuple):
    easy: list
    hard: list


def build_pools(words: list, entries: dict, max_rank: int = 30000) -> Pools:
    """words는 많이 쓰인 순서. 기초사전 등급이 있는 2~4글자 명사만 쓴다."""
    def pick(levels, limit):
        return [w for w in words[:limit] if w in entries
                and entries[w].level in levels and entries[w].pos == {"명사"} and 2 <= len(w) <= 4]
    # 고급은 드물면 처음 보는 단어가 되기 쉬워 더 자주 쓰인 것만 쓴다
    return Pools(pick(EASY_LEVELS, max_rank), pick(HARD_LEVELS, max_rank // 2))


def draw(pools: Pools, count: int, hard_ratio: float, avoid: set, rng: random.Random) -> list:
    hard = round(count * hard_ratio)
    got = (rng.sample([w for w in pools.hard if w not in avoid], hard)
           + rng.sample([w for w in pools.easy if w not in avoid], count - hard))
    rng.shuffle(got)
    return got


def load_answers(path: Path) -> dict:
    rows = (l.split(",") for l in path.read_text(encoding="utf-8-sig").splitlines() if l and not l.startswith("#"))
    return {int(no): word for no, word in rows}


def save_answers(path: Path, words: list, first_no: int = 1) -> None:
    path.write_text("".join(f"{first_no + i},{w}\n" for i, w in enumerate(words)), encoding="utf-8", newline="\n")


def keep_reviewed(pools: Pools, reviewed: set) -> Pools:
    return Pools(*([w for w in p if w in reviewed] for p in pools))


def main():
    from build_words import OUT, read_list
    a = argparse.ArgumentParser()
    a.add_argument("command", choices=["review", "draw"])
    a.add_argument("--out")
    a.add_argument("--count", type=int)
    a.add_argument("--hard-ratio", type=float, default=0.3)
    args = a.parse_args()
    target = OUT / (args.out or {"review": "review.txt", "draw": "answers.csv"}[args.command])
    if target.exists():
        raise SystemExit(f"{target.name}이 이미 있습니다. 정답이 바뀌지 않도록 덮어쓰지 않습니다")

    words = (OUT / "words.txt").read_text(encoding="utf-8").split()
    pools = build_pools(words, pickle.loads((OUT / "entries.pkl").read_bytes()))
    used = {w for p in OUT.glob("answers*.csv") for w in load_answers(p).values()}
    rng = random.SystemRandom()
    if args.command == "review":
        # 보통보다 고급에서 탈락이 많아 고급을 더 넉넉히 뽑는다
        got = sorted(draw(pools, args.count or 900, 0.45, used, rng))
        target.write_text("\n".join(got) + "\n", encoding="utf-8", newline="\n")
    else:
        got = draw(keep_reviewed(pools, read_list("out/review.txt")), args.count or 365, args.hard_ratio, used, rng)
        save_answers(target, got)
    print(f"{target.name}: {len(got)}개")


if __name__ == "__main__":
    main()
