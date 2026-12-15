#!/usr/bin/env python3
"""Build downloadable Nokshi language packs from real, licensed sources.

Sources (see docs/language-packs.md for the licence audit):
  ne       LibreOffice ne_NP hunspell dictionary        LGPL-2.1-only
  ccp/syl  English Wiktionary lemmas + non-lemma forms  CC BY-SA 4.0
  de/es/pt/zh/ja  hermitdave/FrequencyWords 2018 lists  CC BY-SA 4.0 (content)

Each pack zip contains manifest.json, words.txt (word<TAB>frequency),
layout.json, NOTICE.md and LICENSE.txt. The build fails if a source
returns fewer words than the pack's minimum, so a stub pack can never
be published silently.
"""
import argparse, hashlib, json, re, sys, unicodedata, urllib.parse, urllib.request, zipfile
from pathlib import Path

UA = {"User-Agent": "Nokshi-Keyboard language-pack builder (github.com/saha-likhon/Nokshi-Keyboard)"}
CC = ("CC-BY-SA-4.0", "https://creativecommons.org/licenses/by-sa/4.0/legalcode.txt",
      "https://creativecommons.org/licenses/by-sa/4.0/")
LGPL = ("LGPL-2.1-only", "https://www.gnu.org/licenses/old-licenses/lgpl-2.1.txt",
        "https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html")
FREQ = "https://raw.githubusercontent.com/hermitdave/FrequencyWords/master/content/2018/{0}/{0}_50k.txt"

def rows_from_block(start, end, width=10):
    chars = [chr(c) for c in range(start, end + 1) if unicodedata.name(chr(c), None)]
    return ["".join(chars[i:i + width]) for i in range(0, len(chars), width)]

PACKS = [
 dict(id="ne", name="Nepali", native="नेपाली", script="Devanagari", kind="hunspell",
      urls=["https://raw.githubusercontent.com/LibreOffice/dictionaries/master/ne_NP/ne_NP.dic"],
      licence=LGPL, min_words=10000, ranked=False,
      source="LibreOffice dictionaries, ne_NP hunspell dictionary (39,924 stems)",
      attribution="Nepali hunspell dictionary by Bal Krishna Bal, Madan Puraskar Pustakalaya and contributors, via LibreOffice/dictionaries.",
      layout=["१२३४५६७८९०", "कखगघङचछजझञ", "टठडढणतथदधन", "पफबभमयरलवश", "षसहक्षत्रज्ञ", "ािीुूृेैोौँंः"]),
 dict(id="ccp", name="Chakma", native="𑄌𑄋𑄟𑄳", script="Chakma", kind="wiktionary",
      categories=["Chakma lemmas", "Chakma non-lemma forms"], keep=(0x11100, 0x1114F),
      licence=CC, min_words=100, ranked=False,
      source="English Wiktionary, Category:Chakma lemmas (214 pages when audited)",
      attribution="Wiktionary contributors, English Wiktionary Chakma entries.",
      layout=rows_from_block(0x11100, 0x1114F)),
 dict(id="syl", name="Sylheti", native="ꠍꠤꠟꠐꠤ", script="Sylheti Nagri", kind="wiktionary",
      categories=["Sylheti lemmas", "Sylheti non-lemma forms"], keep=(0xA800, 0xA82F),
      licence=CC, min_words=500, ranked=False,
      source="English Wiktionary, Category:Sylheti lemmas (941 pages when audited)",
      attribution="Wiktionary contributors, English Wiktionary Sylheti entries.",
      layout=rows_from_block(0xA800, 0xA82F)),
 dict(id="de", name="German", native="Deutsch", script="Latin", kind="frequency",
      urls=[FREQ.format("de")], licence=CC, min_words=10000, ranked=True,
      source="FrequencyWords 2018 German top-50k list, derived from OpenSubtitles",
      attribution="hermitdave/FrequencyWords content, derived from OpenSubtitles data.",
      layout=["qwertzuiopü", "asdfghjklöä", "yxcvbnmß"]),
 dict(id="es", name="Spanish", native="Español", script="Latin", kind="frequency",
      urls=[FREQ.format("es")], licence=CC, min_words=10000, ranked=True,
      source="FrequencyWords 2018 Spanish top-50k list, derived from OpenSubtitles",
      attribution="hermitdave/FrequencyWords content, derived from OpenSubtitles data.",
      layout=["qwertyuiop", "asdfghjklñ", "zxcvbnm", "áéíóúü¡¿"]),
 dict(id="pt", name="Portuguese", native="Português", script="Latin", kind="frequency",
      urls=[FREQ.format("pt"), FREQ.format("pt_br")], licence=CC, min_words=10000, ranked=True,
      source="FrequencyWords 2018 Portuguese top-50k list, derived from OpenSubtitles",
      attribution="hermitdave/FrequencyWords content, derived from OpenSubtitles data.",
      layout=["qwertyuiop", "asdfghjklç", "zxcvbnm", "ãõáéíóúâêôà"]),
 dict(id="zh", name="Chinese (Simplified)", native="中文", script="Han (Pinyin input)", kind="frequency",
      urls=[FREQ.format("zh_cn")], licence=CC, min_words=10000, ranked=True,
      source="FrequencyWords 2018 Simplified Chinese top-50k list, derived from OpenSubtitles",
      attribution="hermitdave/FrequencyWords content, derived from OpenSubtitles data.",
      layout=["qwertyuiop", "asdfghjkl", "zxcvbnm"]),
 dict(id="ja", name="Japanese", native="日本語", script="Kana/Kanji (romaji input)", kind="frequency",
      urls=[FREQ.format("ja")], licence=CC, min_words=10000, ranked=True,
      source="FrequencyWords 2018 Japanese top-50k list, derived from OpenSubtitles",
      attribution="hermitdave/FrequencyWords content, derived from OpenSubtitles data.",
      layout=["あいうえおかきくけこ", "さしすせそたちつてと", "なにぬねのはひふへほ", "まみむめもやゆよ", "らりるれろわをん", "qwertyuiop", "asdfghjkl", "zxcvbnm"]),
]

def fetch(url):
    with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=120) as r:
        return r.read().decode("utf-8", "replace")

def fetch_first(urls):
    errors = []
    for url in urls:
        try:
            return url, fetch(url)
        except Exception as exc:  # try the next documented location
            errors.append(f"{url}: {exc}")
    raise SystemExit("All source URLs failed:\n" + "\n".join(errors))

SCRIPT_OK = {
    "de": re.compile(r"^[A-Za-zÀ-ÖØ-öø-ÿ'’-]+$"),
    "es": re.compile(r"^[A-Za-zÀ-ÖØ-öø-ÿ'’-]+$"),
    "pt": re.compile(r"^[A-Za-zÀ-ÖØ-öø-ÿ'’-]+$"),
    "zh": re.compile(r"^[\u3400-\u9fff]+$"),
    "ja": re.compile(r"^[\u3040-\u30ff\u3400-\u9fffー]+$"),
}

def words_frequency(pack):
    url, text = fetch_first(pack["urls"])
    ok, seen, out = SCRIPT_OK[pack["id"]], set(), []
    for line in text.splitlines():
        parts = line.rsplit(None, 1)
        if len(parts) != 2 or not parts[1].isdigit():
            continue
        word = parts[0].strip().strip(".,!?;:()[]{}\"«»")
        if len(word) < 2 or not ok.match(word) or word.casefold() in seen:
            continue
        seen.add(word.casefold())
        out.append((word, int(parts[1])))
    return url, out[:50000]

def words_hunspell(pack):
    url, text = fetch_first(pack["urls"])
    seen, out = set(), []
    for line in text.splitlines()[1:]:  # first line is the entry count
        word = re.split(r"[/ \t]", line.strip())[0]
        if len(word) < 2 or word in seen or not any("\u0900" <= c <= "\u097f" for c in word):
            continue
        seen.add(word)
        out.append((word, 1))  # hunspell stems are unranked; do not invent frequencies
    return url, sorted(out)

def words_wiktionary(pack):
    lo, hi = pack["keep"]
    seen, out = set(), []
    for category in pack["categories"]:
        cont = None
        while True:
            params = {"action": "query", "list": "categorymembers", "cmtype": "page",
                      "cmlimit": "500", "format": "json", "cmtitle": "Category:" + category}
            if cont:
                params["cmcontinue"] = cont
            data = json.loads(fetch("https://en.wiktionary.org/w/api.php?" + urllib.parse.urlencode(params)))
            for member in data.get("query", {}).get("categorymembers", []):
                word = member["title"].strip()
                if (len(word) < 2 or " " in word or word.startswith("-") or word in seen
                        or not any(lo <= ord(c) <= hi for c in word)):
                    continue
                seen.add(word)
                out.append((word, 1))  # dictionary headwords are unranked
            cont = data.get("continue", {}).get("cmcontinue")
            if not cont:
                break
    return "https://en.wiktionary.org/wiki/Category:" + pack["categories"][0].replace(" ", "_"), sorted(out)

LOADERS = {"frequency": words_frequency, "hunspell": words_hunspell, "wiktionary": words_wiktionary}

def write_zip(path, files):
    with zipfile.ZipFile(path, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for name, data in files.items():
            info = zipfile.ZipInfo(name, date_time=(2020, 1, 1, 0, 0, 0))  # reproducible
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            z.writestr(info, data)

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default="dist/packs")
    ap.add_argument("--version", default="4.0.0")
    args = ap.parse_args()
    out = Path(args.out)
    out.mkdir(parents=True, exist_ok=True)
    licence_cache, index = {}, []
      assert len(PACKS) == 8, PACKS
    for pack in PACKS:
        source_url, words = LOADERS[pack["kind"]](pack)
        if len(words) < pack["min_words"]:
            raise SystemExit(f"{pack['id']}: only {len(words)} words from {source_url}; "
                             f"minimum is {pack['min_words']}. Refusing to build a stub pack.")
            spdx, licence_text_url, licence_url = pack["licence"]
            if spdx not in licence_cache:
                licence_cache[spdx] = fetch(licence_text_url)
            manifest = {
                "id": pack["id"], "name": pack["name"], "nativeName": pack["native"],
                "script": pack["script"], "version": args.version, "versionCode": 4,
                "wordCount": len(words), "ranked": pack["ranked"],
                "licence": spdx, "licenceUrl": licence_url,
                "source": pack["source"], "sourceUrl": source_url,
                "attribution": pack["attribution"],
                "files": {"words": "words.txt", "layout": "layout.json",
                          "notice": "NOTICE.md", "licence": "LICENSE.txt"},
                "wordsFormat": "UTF-8, one entry per line: word<TAB>frequency (1 when unranked)",
            }
            notice = (f"# {pack['name']} language pack\n\nSource: {pack['source']}\n"
                      f"Source URL: {source_url}\nLicence: {spdx} ({licence_url})\n"
                      f"Attribution: {pack['attribution']}\n\nChanges made by Nokshi Keyboard: "
                      "entries were filtered to the pack script, de-duplicated and "
                      "reformatted as word/frequency lines; no entries were invented. "
                      "The full licence text is in LICENSE.txt.\n")
            files = {
                "manifest.json": json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
                "words.txt": "".join(f"{w}\t{f}\n" for w, f in words),
                "layout.json": json.dumps({"id": pack["id"], "rows": pack["layout"]},
                                           ensure_ascii=False, indent=2) + "\n",
                "NOTICE.md": notice,
                "LICENSE.txt": licence_cache[spdx],
            }
            zip_path = out / f"{pack['id']}.zip"
            write_zip(zip_path, files)
            digest = hashlib.sha256(zip_path.read_bytes()).hexdigest()
            entry = {"id": pack["id"], "name": pack["name"], "file": zip_path.name,
                     "version": args.version, "words": len(words), "ranked": pack["ranked"],
                     "sizeBytes": zip_path.stat().st_size, "sha256": digest,
                     "licence": spdx, "source": pack["source"], "sourceUrl": source_url}
            index.append(entry)
            print(f"{pack['id']:4} {len(words):6} words  {entry['sizeBytes']:8} bytes  {digest}")
        (out / "packs.json").write_text(json.dumps(
            {"version": args.version, "packs": index}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        notes = ["Real language packs built from licensed sources by "
                 "`scripts/build_language_packs.py`. Each zip contains `manifest.json`, "
                 "`words.txt`, `layout.json`, `NOTICE.md` and the full `LICENSE.txt`.", "",
                 "| Pack | Words | Ranked | Licence | SHA-256 |", "|---|---:|---|---|---|"]
        notes += [f"| {e['name']} (`{e['file']}`) | {e['words']} | {'yes' if e['ranked'] else 'no'} "
                  f"| {e['licence']} | `{e['sha256']}` |" for e in index]
        notes += ["", "Chakma and Sylheti packs are small because the openly licensed "
                  "dictionary data for those languages is small; unlicensed datasets "
                  "found during the audit were not used. See `docs/language-packs.md`."]
        (out / "RELEASE_NOTES.md").write_text("\n".join(notes) + "\n", encoding="utf-8")
        print(json.dumps(index, ensure_ascii=False, indent=2))
        return 0

if __name__ == "__main__":
    sys.exit(main())
