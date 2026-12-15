# Language packs: real data and licences

The downloadable packs listed in the app (`ne`, `ccp`, `syl`, `de`, `es`, `pt`, `zh`, `ja`) are built by `scripts/build_language_packs.py` and published by the **Build language packs** workflow to the `packs-v4` release. They are no longer stubs: the builder downloads each source, filters it to the pack script, de-duplicates it, and **fails the build** if a source returns fewer words than the pack minimum.

## Sources and licences (audited 15 December 2026)

| Pack | Real source | Licence | Ranked? |
|---|---|---|---|
| Nepali `ne.zip` | LibreOffice `ne_NP` hunspell dictionary, 39,924 stems (Bal Krishna Bal, Madan Puraskar Pustakalaya and contributors) — https://github.com/LibreOffice/dictionaries/tree/master/ne_NP | LGPL-2.1-only | No — hunspell stems carry no frequency, so every entry is `1` rather than an invented ranking |
| Chakma `ccp.zip` | English Wiktionary, Category:Chakma lemmas (214 pages when audited) plus non-lemma forms — https://en.wiktionary.org/wiki/Category:Chakma_lemmas | CC BY-SA 4.0 | No |
| Sylheti `syl.zip` | English Wiktionary, Category:Sylheti lemmas (941 pages when audited) plus non-lemma forms, in Sylheti Nagri script — https://en.wiktionary.org/wiki/Category:Sylheti_lemmas | CC BY-SA 4.0 | No |
| German `de.zip` | FrequencyWords 2018 top-50k list, derived from OpenSubtitles — https://github.com/hermitdave/FrequencyWords | CC BY-SA 4.0 (content; the repo code is MIT) | Yes, subtitle frequency |
| Spanish `es.zip` | FrequencyWords 2018 top-50k list, derived from OpenSubtitles | CC BY-SA 4.0 (content) | Yes |
| Portuguese `pt.zip` | FrequencyWords 2018 top-50k list, derived from OpenSubtitles | CC BY-SA 4.0 (content) | Yes |
| Chinese `zh.zip` | FrequencyWords 2018 Simplified Chinese top-50k list, derived from OpenSubtitles | CC BY-SA 4.0 (content) | Yes |
| Japanese `ja.zip` | FrequencyWords 2018 top-50k list, derived from OpenSubtitles | CC BY-SA 4.0 (content) | Yes |

## Sources rejected during the audit

These looked useful but state **no licence**, so they were not used:

- `borhanitrash/ChakmaBridge` — a Chakma parallel corpus with no licence file.
- `Mahdi-hasan-shuvo/nagri-language-dataset` — a Sylheti Nagri dataset with no licence file.

Kaikki.org (Wiktextract) Sylheti/Nepali extracts were also checked (CC BY-SA), but its per-language JSONL downloads are deprecated, so the builder reads Wiktionary directly through the MediaWiki API instead. Kaikki has no Chakma dictionary at all.

## Pack format

Each zip in the `packs-v4` release contains:

- `manifest.json` — id, name, native name, script, version, word count, whether frequencies are real (`ranked`), licence, source and attribution.
- `words.txt` — UTF-8, one entry per line: `word<TAB>frequency` (frequency is `1` for unranked dictionary packs).
- `layout.json` — keyboard rows for the pack script.
- `NOTICE.md` — source, attribution and the changes made.
- `LICENSE.txt` — the full licence text for that pack's data.

`packs.json` in the same release indexes every pack with its word count, size in bytes and SHA-256, so the app can verify downloads against it. Zip entries use a fixed timestamp, so rebuilding from unchanged sources produces identical hashes.

## Known limits

- Chakma and Sylheti packs are small because the openly licensed dictionary data for those languages is small (hundreds of headwords, not tens of thousands). Growing them needs a licensed corpus or permission from the unlicensed dataset authors above.
- Nepali, Chakma and Sylheti entries are unranked; suggestion order for those packs should fall back to alphabetical/prefix matching.
- Frequency lists are from 2018 OpenSubtitles data, so they reflect spoken/subtitle usage and include informal vocabulary.

## Rebuilding

Run the **Build language packs** workflow manually, or push a change to `scripts/build_language_packs.py`. Locally:

    python3 scripts/build_language_packs.py --out dist/packs
