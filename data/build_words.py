"""벡터와 사전의 교집합을 뽑아 out/words.txt, out/vectors.f32, out/review_candidates.tsv를 만든다.

vectors.f32: little-endian float32, words.txt와 같은 순서, 한 단어에 300개, 길이는 1로 맞춤.
단어 순서는 원본 파일 순서(많이 쓰인 순)를 그대로 따른다.
"""
import gzip
import json
import pickle
from pathlib import Path

import numpy as np

import wordlist as wl

ROOT = Path(__file__).parent
OUT = ROOT / "out"
DIM = 300


def read_list(name: str) -> set:
    lines = (ROOT / name).read_text(encoding="utf-8").splitlines()
    return {wl.normalize(w) for l in lines if not l.startswith("#") for w in l.split()}


def load_entries() -> dict:
    entries = {}
    for p in sorted((ROOT / "raw/dict").glob("*.xml")):
        parse = wl.parse_krdict if p.name.startswith("krdict") else wl.parse_stdict
        for e in parse(p.read_bytes()):
            wl.merge(entries, e)
    return entries


def main():
    OUT.mkdir(exist_ok=True)
    entries, extra, blocked = load_entries(), read_list("extra_words.txt"), read_list("blocklist.txt")
    want = wl.pick_words(entries, extra, blocked)
    words, vecs, seen = [], [], set()
    review = []
    suspicious = {w for w, e in entries.items() if wl.looks_bad(e)} & want
    with gzip.open(ROOT / "raw/cc.ko.300.vec.gz", "rb") as f:
        assert int(f.readline().split()[1]) == DIM
        for line in f:
            head, _, rest = line.partition(b" ")
            w = wl.normalize(head.decode("utf-8", "replace"))
            if w in suspicious and w not in seen:
                review.append(w)
            if w not in want or w in seen:
                continue
            v = np.array(rest.split(), dtype=np.float64)
            n = np.linalg.norm(v)
            if v.size != DIM or n == 0:
                continue
            seen.add(w)
            words.append(w)
            vecs.append((v / n).astype("<f4"))
    np.stack(vecs).tofile(OUT / "vectors.f32")
    (OUT / "words.txt").write_text("\n".join(words) + "\n", encoding="utf-8", newline="\n")
    (OUT / "review_candidates.tsv").write_text(
        "".join(f"{w}\t{' / '.join(entries[w].senses)[:120]}\n" for w in review), encoding="utf-8")
    with open(OUT / "entries.pkl", "wb") as f:
        pickle.dump({w: entries[w] for w in words if w in entries}, f)
    print(json.dumps({"words": len(words), "review_candidates": len(review),
                      "extra_not_in_vectors": sorted(extra - seen - blocked)}, ensure_ascii=False))


if __name__ == "__main__":
    main()
