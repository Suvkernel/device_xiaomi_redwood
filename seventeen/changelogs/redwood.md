# PixelOS 17 for redwood (POCO X5 Pro 5G)

Changes since 20261129-2046

## Dolby

- Motorola Dolby app updated to 07.03.017.
- Speaker tuning taken from the Motorola Edge 70 Fusion, with redwood's
  speaker fixes kept.
- Every mode now sounds different on the speakers: Smart audio (centred
  vocals, gentle V-shaped EQ), Film (widest stage, dialogue enhancer),
  Music (punchy bass, sparkle above 5 kHz), Game (footsteps and cues),
  Podcast (speech forward, rumble cut) and Custom.
- All modes can be chosen on the loudspeaker; Music, Film, Game and
  Podcast were greyed out.
- More controls inside the app's own edit screen of each mode: dialogue
  enhancer, bass boost, a 20-band equalizer and presets you can save,
  apply and delete. Smart audio has an edit page too, with virtual
  surround and the volume leveler as well.

## Speakers

- Real stereo: the left channel plays from the top speaker and the right
  one from the bottom. Both used to play the left channel.
- Dolby no longer mixes the speakers down to mono in portrait.

## Fixes

- Calls: the other person's voice no longer cuts out or stops after the
  screen has been off for a while.
- Saved settings: some root modules left the file that stores system
  settings in a state the system refuses to read, so switches such as
  Force fast charging went back to default after a reboot. The file is
  put right at boot and shutdown.
- Keyboard navigation bar switched off (Settings > System > Gestures):
  taps on the lower half of backspace switched the keyboard language
  instead of erasing.

## Battery and smoothness

- App launches no longer raise the CPU floors at all. Each cluster starts
  from its idle clock and goes up only when the launch needs it.
- Light composition work, for example a video in picture-in-picture, no
  longer wakes the big cores for every frame: they sat at 1228 MHz 30% of
  the time, now 3%. Feed scrolling drew about 10% less battery current in
  three A/B runs.

## Battery, in the kernel

- sched-wlt (CPU clock):
  - above 65% of a core's capacity the clock headroom drops from 125% to
    110%, so the most expensive speeds are used less: an Instagram scroll
    used 16% less power (2860 -> 2392 mW) and ran the gold cores 18%
    lower, with the same jank
  - each cluster has its own headroom setting (default unchanged)
- CASS (which core runs a task):
  - foreground threads that need less than half of a little core take an
    idle little core instead of waking a big one
  - between idle cores of the same size it picks the one in the lighter
    sleep state, which wakes sooner and costs less to wake
  - short real-time work (display, input, binder) takes a little core that
    is running background work instead of waking a big one: 14% fewer big
    core wakeups while scrolling YouTube (91k -> 78k a minute), janky
    frames 3.2% -> 2.8%
- The soft and hard lockup detectors are off at boot. They woke every CPU
  every 12 s and kept the little cores out of their deepest sleep.
- KFENCE, a memory-bug checker that ran on a 500 ms timer, is off.
- The boot log copier, which woke a CPU every second, and the CPUCP log
  are no longer loaded.
- Ten debug-only modules are no longer loaded either (STM trace, IOMMU
  test hooks, charger log polling and others); 298 -> 285 modules in all.

## Kernel (6.18.63, Suvkernel prebuilt #58 -> #70)

- Modules carry their BTF again.
- The speaker amps stay on through system suspend while audio plays (the
  call fix above).

## Updates

- The Updater is included, with a feed of its own for redwood builds. It
  can also install a zip from the phone: Updater > menu > Install local
  update.

## Notes

- Known issue: opening a mode's edit screen can set that mode's equalizer to
  flat, because the Dolby app sends its own stored Manual preset. Reset the
  mode from its menu to get the tuned sound back.
- Remove the Dolby KernelSU module (redwood_dolby_atmos) before flashing,
  or it will cover the ROM's own files.
- Check every zip against its .sha256 before flashing.
