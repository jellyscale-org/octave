# Words

`vocabulary.en.json` and `reasons.en.json` are the source. `generate.mjs` writes:

- `web/src/words.ts`: one typed function per key, with the plural, select and number forms resolved in the browser.
- `android/design/src/main/res/values/strings.xml`: the same messages as Android string resources. Each value is an ICU pattern; format it with `android.icu.text.MessageFormat` and a map of the named arguments, never with `getString`'s positional formatting. Reason action labels refer to keys in `vocabulary.en.json`.

`time-left.en.json` and `episode-labels.en.json` hold the expected words for those formats. `server-name-vectors.json` holds the server-name cases; see [voice.md](../../docs/design/voice.md).

Reason keys are working names until jellyscale's contract pins its codes. Apostrophes in the source are typographic: ICU reserves `'` for quoting. Adding an ASCII one fails generation.
