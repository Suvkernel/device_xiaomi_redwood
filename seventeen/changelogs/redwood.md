# PixelOS 17 for redwood (POCO X5 Pro 5G)

Changes since 20261211-1659

## Updater
- A new look: an offered update is a highlighted card with its version,
  date and download progress, followed by its details as rows: changelog,
  download size, Android version, security patch and install type. An
  update that can't be installed here (older build, manual major upgrade)
  says so in a warning row.
- The changelog opens from a button in a sheet of its own, so a long one
  no longer pushes the update and its buttons off the screen. It also shows
  when the phone is up to date, as Latest changes.
- "This device" card: Android version, security patch, build, kernel and
  the last update check.
- "About this ROM" card: the maintainer and links to Suvkernel releases and
  the device tree.

## Device identity
- Every partition reports the stock POCO redwood_global fingerprint and
  description again, instead of names made from the build target.
- Indian units report redwoodin and 22101320I again. Since 20261202-1404
  they reported the Global identity.

## Kernel (Suvkernel 4.7 #128 -> 4.8 #132, Linux 6.18.67)
- Battery health in percent is reported where Android looks for it, so
  Android knows it along with the cycle count and capacity.
- KCAL colour control for kernel managers such as FKM: red, green and blue,
  minimum, saturation, hue, value, contrast and invert. It works on top of
  night light, colour modes and DC dimming, and is neutral by default.
- zstd v1.6.0, with upstream's bug fixes, among them one where malformed
  compressed data could expose uninitialized memory. Same speed as before.
- The charger driver no longer fills the log with "No property id for
  property 67".

## Notes
- 20261213-2008 was withdrawn: after its update the screen could go black
  once you swiped the lockscreen, with random reboots. If you installed it
  and see this, finish the update from fastbootd with
  `fastboot snapshot-update merge`, then reboot, or update to this build.
- Root: patch boot.img with the android17-6.18 kg5 module of KernelSU,
  KernelSU Next or KowSU. The kg6 module bootloops on this kernel.
- Check every file against its .sha256 / SHA256SUMS before flashing.
