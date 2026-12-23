import unicodedata

import pytest

from wordlist import (Entry, clean_headword, is_playable, normalize, parse_krdict,
                      parse_stdict, pick_words, looks_bad)


def test_NFD로_들어온_단어도_NFC로_합친다():
    assert normalize(unicodedata.normalize("NFD", " 사랑 ")) == "사랑"


@pytest.mark.parametrize("w,ok", [("사랑", True), ("행동하다", True), ("ㅋㅋ", False),
                                  ("love", False), ("사 랑", False), ("", False), ("가" * 21, False)])
def test_한글_음절만_허용한다(w, ok):
    assert is_playable(w) is ok


@pytest.mark.parametrize("raw,want", [("꽈리-고추", "꽈리고추"), ("가공^식품", "가공식품"),
                                      ("-가", None), ("가-", None), ("가는 말", None)])
def test_사전_표기를_정리한다(raw, want):
    assert clean_headword(raw) == want


def test_모든_뜻이_비하일_때만_검수_후보로_올린다():
    bad = "여자를 낮잡아 이르는 말."
    assert looks_bad(Entry("가", senses=[bad]))
    assert not looks_bad(Entry("개", senses=["갯과의 포유류.", bad]))
    assert not looks_bad(Entry("나", senses=[]))


STD = '''<channel><item><word_info><word><![CDATA[깨소금]]></word><pos_info><pos>명사</pos>
<comm_pattern_info><sense_info><definition><![CDATA[볶은 참깨를 빻은 것.]]></definition></sense_info></comm_pattern_info>
</pos_info></word_info></item>
<item><word_info><word><![CDATA[을]]></word><pos_info><pos>조사</pos></pos_info></word_info></item></channel>'''
KR = '''<LexicalResource><Lexicon><LexicalEntry att="id" val="1"><feat att="partOfSpeech" val="명사"/>
<Lemma><feat att="writtenForm" val="사랑"/></Lemma><feat att="vocabularyLevel" val="초급"/>
<Sense att="id" val="1"><feat att="definition" val="아끼는 마음."/></Sense></LexicalEntry></Lexicon></LexicalResource>'''


def test_표준국어대사전을_읽는다():
    got = {e.word: e for e in parse_stdict(STD.encode())}
    assert got["깨소금"].pos == {"명사"} and got["깨소금"].senses == ["볶은 참깨를 빻은 것."]
    assert "을" not in got  # 조사, 어미, 접사는 제외


def test_한국어기초사전을_읽는다():
    e = list(parse_krdict(KR.encode()))[0]
    assert (e.word, e.pos, e.level) == ("사랑", {"명사"}, "초급")


def test_차단이_추가보다_우선한다():
    entries = {"사랑": Entry("사랑", senses=["마음"]), "욕": Entry("욕", senses=["말"])}
    got = pick_words(entries, extra={"유튜브", "나쁜말"}, blocked={"욕", "나쁜말"})
    assert got == {"사랑", "유튜브"}


def test_별표는_그_글자가_들어간_단어를_모두_막는다():
    entries = {w: Entry(w) for w in ["나쁜말", "나쁜말하다", "좋은말"]}
    assert pick_words(entries, extra=set(), blocked={"*나쁜"}) == {"좋은말"}


def test_처음부터의_음부는_나쁜_말이_아니다():
    assert not looks_bad(Entry("통독", senses=["처음부터 끝까지 훑어 읽음."]))
    assert not looks_bad(Entry("욕장", senses=["목욕하는 곳."]))


def test_원본에_섞인_제어문자는_지우고_읽는다():
    xml = KR.replace("아끼는", "아끼\x08는").encode()
    assert list(parse_krdict(xml))[0].word == "사랑"
