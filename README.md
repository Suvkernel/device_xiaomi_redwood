# Updates for redwood

The PixelOS Updater on redwood builds reads its feed and changelog from this
branch, so a push here is a release. The device tree is on the other branches.

- `seventeen/redwood.json`: the updates, an array. An empty one offers nothing.
- `seventeen/changelogs/redwood.md`: the changelog the app shows, next to
  an offered update and as Latest changes when the phone is up to date.
- `seventeen/info/redwood.json`: shown on every Updater screen, with or
  without an update. Every field is optional; an empty value hides its part.
  - `maintainer`, `maintainer_url`: "Maintained by" and where tapping it goes.
  - `donate_url`: the Donate button.
  - `notice`: a short message, in Markdown.
  - `links`: up to 6 buttons, each `{"title": ..., "url": ...}`.

  Links must be https; others are ignored. Edit and push it any time: the app
  reads it again on every update check. The same card always shows the
  installed build and kernel, which the app reads from the phone.

`seventeen` is the PixelOS branch the build carries in `net.pixelos.version`.

Make the entry for a build with the tool PixelOS ships, from the ROM tree:

```bash
packages/apps/Updater/tools/pixelos_feed.py generate-ota <zip> \
  --url <https link to the zip> --version 17.0 --output redwood.json
packages/apps/Updater/tools/pixelos_feed.py validate-ota redwood.json --artifact <zip>
```

The `--version` is the release number, not the date. The zip must be newer than
the installed build (`ro.build.date.utc`) and signed with the same release
keys. The download link must be https.

A zip already on the phone installs without the feed: open the Updater, then
Install local update in its menu.
