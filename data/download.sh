#!/usr/bin/env bash
# 원본 받기 (약 1.2GB + 사전). raw/는 git에 올리지 않는다.
set -euo pipefail
cd "$(dirname "$0")"; mkdir -p raw/dict
DICT=https://raw.githubusercontent.com/spellcheck-ko/korean-dict-nikl/${DICT_REF:-42c0d01889f34536e9cf94fe57f62bd2055b1bde}
[ -f raw/cc.ko.300.vec.gz ] || curl -fL -o raw/cc.ko.300.vec.gz https://dl.fbaipublicfiles.com/fasttext/vectors-crawl/cc.ko.300.vec.gz
{ for i in $(seq -f '%03g' 1 11); do echo "krdict/$i"; done
  for i in $(seq -f '%06g' 5000 5000 435000) 436578; do echo "stdict/$i"; done; } |
xargs -P 6 -I{} sh -c 'o=raw/dict/$(echo {} | tr / _).xml; [ -s "$o" ] || curl -fsS --compressed --retry 3 -o "$o" "'"$DICT"'/{}.xml"'
ls raw/dict | wc -l
