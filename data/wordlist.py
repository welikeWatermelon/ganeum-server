"""사전 읽기, 단어 정규화, 차단 규칙. 파일 입출력은 build_words.py가 맡는다."""
import re
import unicodedata
import xml.etree.ElementTree as ET
from dataclasses import dataclass, field

HANGUL = re.compile(r"[가-힣]{1,20}")
SKIP_POS = {"조사", "어미", "접사"}
# blocklist.txt 검수 후보를 찾는 용도. 자동으로 막으면 '이빨', '사고뭉치'까지 빠져서 차단은 사람이 정한다.
BLOCK_DEF = re.compile(
    r"낮잡아|얕잡아|(?<!목)욕하[여는]|욕으로|비하하|성교|성기[를의가]|음경|(?<!처)음부|음문|음핵|성행위|성관계|"
    r"매춘|매음|강간|윤간|수음|정액|사창|창녀|몸을 파는")


@dataclass
class Entry:
    word: str
    pos: set = field(default_factory=set)
    senses: list = field(default_factory=list)
    level: str | None = None
    homonyms: int = 1


def normalize(s: str) -> str:
    return unicodedata.normalize("NFC", s.strip())


def is_playable(s: str) -> bool:
    return HANGUL.fullmatch(s) is not None


def clean_headword(raw: str) -> str | None:
    raw = normalize(raw)
    if raw.startswith("-") or raw.endswith("-"):
        return None
    w = raw.replace("-", "").replace("^", "")
    return w if is_playable(w) else None


def looks_bad(e: Entry) -> bool:
    return bool(e.senses) and all(BLOCK_DEF.search(s) for s in e.senses)


def _root(xml: bytes):
    # 원본 XML에 허용되지 않는 제어문자가 섞여 있어 지우고 읽는다
    return ET.fromstring(re.sub(rb"[\x00-\x08\x0b\x0c\x0e-\x1f]", b"", xml))


def parse_stdict(xml: bytes):
    for item in _root(xml).iter("item"):
        w = clean_headword(item.findtext("word_info/word") or "")
        pos = {p.text for p in item.iter("pos") if p.text}
        if w and not (pos and pos <= SKIP_POS):
            yield Entry(w, pos, [d.text for d in item.iter("definition") if d.text])


def parse_krdict(xml: bytes):
    def feat(node, name):
        return next((f.get("val") for f in node.findall("feat") if f.get("att") == name), None)

    for x in _root(xml).iter("LexicalEntry"):
        lemma = x.find("Lemma")
        w = clean_headword((feat(lemma, "writtenForm") if lemma is not None else None) or "")
        pos = {p for p in [feat(x, "partOfSpeech")] if p}
        if w and not (pos and pos <= SKIP_POS):
            yield Entry(w, pos, [d for s in x.findall("Sense") if (d := feat(s, "definition"))],
                        feat(x, "vocabularyLevel"))


LEVELS = ["초급", "중급", "고급"]


def merge(entries: dict, e: Entry) -> None:
    old = entries.get(e.word)
    if old is None:
        entries[e.word] = e
        return
    old.pos |= e.pos
    old.senses += e.senses
    old.homonyms += 1
    known = [x for x in (old.level, e.level) if x in LEVELS]
    old.level = min(known, key=LEVELS.index) if known else None


def pick_words(entries: dict, extra: set, blocked: set) -> set:
    exact = {b for b in blocked if not b.startswith("*")}
    parts = [b[1:] for b in blocked if b.startswith("*")]
    words = set(entries) | {w for w in extra if is_playable(w)}
    return {w for w in words if w not in exact and not any(p in w for p in parts)}
