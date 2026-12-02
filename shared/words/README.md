# Words

`vocabulary.en.json` and `reasons.en.json` are the source. `generate.mjs` writes:

- `web/src/words.ts`: one typed function per key, with the plural, select and number forms resolved in the browser.
- `android/design/src/main/res/values/strings.xml`: the same messages as Android string resources. Each value is an ICU pattern; format it with `android.icu.text.MessageFormat` and a map of the named arguments, never with `getString`'s positional formatting. Reason action labels refer to keys in `vocabulary.en.json`.

`time-left.en.json` and `episode-labels.en.json` hold the expected words for those formats. `server-name-vectors.json` holds the server-name cases; see [voice.md](../../docs/design/voice.md).

Server reason and action keys match the pinned contract. Server entries marked `workingName` remain for approved design states whose contract names are not known. An entry with `use` reuses another entry's approved words, with any field it sets itself; `octave.unknown-reason` is the general message for an unknown reason. `generate.mjs --check` fails when a contract reason or action has no words. Apostrophes in the source are typographic: ICU reserves `'` for quoting. Adding an ASCII one fails generation.
