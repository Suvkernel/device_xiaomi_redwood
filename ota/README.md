# Updates for redwood

The PixelOS Updater on redwood builds reads `redwood.json` for updates and
`changelogs/redwood.md` for the changelog, straight from this branch. The
branch is the one `net.pixelos.version` names (`seventeen`), so a push here is
a release.

`redwood.json` holds an array of updates; an empty one offers nothing. Make
the entry for a build with the tool PixelOS ships, from the ROM tree:

```bash
packages/apps/Updater/tools/pixelos_feed.py generate-ota <zip> \
  --url <https link to the zip> --version 17.0 --output redwood.json
packages/apps/Updater/tools/pixelos_feed.py validate-ota redwood.json --artifact <zip>
```

The `--version` is the release number, not the date. The zip must be newer than
the installed build (`ro.build.date.utc`), and signed with the same release
keys. The download link must be https. The feed itself is fetched without
following redirects, so use the raw GitHub address.

A zip already on the phone installs without the feed: Settings > System >
System updates, then Install local update in the menu.
