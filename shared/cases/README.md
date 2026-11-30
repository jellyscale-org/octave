# Rules with test cases

Each platform that has a rule implements it and runs its cases.

## Server addresses

For apps that ask the viewer for a server address. Cases: `host-classes.json`, `https-hosts.json`.

1. The address starts `http://` or `https://`. Its host, as typed, is ASCII letters, digits, `.`, `_` and `-`, or a bracketed IPv6 literal. An optional port follows, then `/`, `?`, `#` or the end. Nothing else is accepted.
2. A query or fragment is refused. A path is kept.
3. Judge the host exactly as the HTTP client will dial it.
4. `loopback`: `localhost`, `127.0.0.0/8`, `::1`.
5. `private-lan`: `10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`, `169.254.0.0/16`, `fc00::/7`, `fe80::/10`, and names under `.local` or `.home.arpa` with no empty or `xn--` label.
6. Everything else is `public`. So is a number not written as four decimal parts without leading zeros, and, in `host-classes.json`, any address rule 1 refuses.
7. Use plain HTTP only for `loopback` and `private-lan`, and only after the viewer accepts a warning.
8. Over plain HTTP, connect only to resolved addresses that are `loopback` or `private-lan`; for `localhost`, only `loopback`.

In `https-hosts.json`: `refused` addresses are not accepted; `accepted` ones reach the host in `serverUrl`; `invalidPunycode` ones are refused or keep the host as written, in lower case.

## Media links

For players. Cases: `media-links.json`.

1. A media link is an absolute `http` or `https` address with no user name, password or fragment. Anything else is refused.
2. Its folder is its path up to and including the last `/`. A folder of `/` is refused so a media link never covers a whole server.
3. Every address the player loads (the link, playlists, segments, keys, subtitles) is first resolved against the link and judged as the client will request it, dot segments and escaped dots included.
4. An address is allowed only when it is `http` or `https` with no user info, has the link's origin (scheme, host and port), and its path starts with the folder.
5. An escaped slash or backslash (`%2F`, `%5C`, any case) after the folder is refused: a server may decode it into another folder.
6. A refused address is never requested; playback stops with the player's failure words.
7. The link and every address it allows are secret: never logged, stored, shown, put in an address bar, opened in a window or sent to another device.

## Answers and refusals

For apps that read jellyscale's contract, pinned in `../contract/contract.json`. Cases: `contract-tolerance.json`.

1. An answer may carry fields this release does not know; read the ones it does and ignore the rest.
2. A refusal may carry a reason this release does not know; handle it by the action it carries.
3. An action this release does not know means `retry`, and so does a missing action or one that is not a string.
4. Body field names match in any capitals, nested ones too. An answer that carries a field the client reads twice, in different capitals, is not trusted. Unknown fields are ignored however they are written.
5. An answer is jellyscale's only when its body is an object whose `service` is exactly `jellyscale`. Decoders reject any other.
