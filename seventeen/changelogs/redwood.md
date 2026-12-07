# PixelOS 17 for redwood (POCO X5 Pro 5G)

Changes since 20261202-1404

## 5G and calls
- Network & internet > 5G standalone (SA): a switch for each SIM. Airtel's
  carrier settings keep SA off, so an Airtel SIM stayed on LTE even where
  Airtel runs SA cells. Jio already had SA on.
- Turning SA on also turns on NR voice (VoNR). Before, IMS registered over
  NR on Airtel but every call failed.
- For an Airtel SIM, turning SA on also writes the IMS settings Airtel's
  modem config lacks (taken from the Moto Edge 70 Fusion), so IMS
  registers on NR and calls go over VoNR. The modem reads them when it
  starts, so the page asks for a restart.
- On a carrier whose calls only work over LTE, calls fail while the SIM
  is on SA; the page says so.

## Camera
- MIUI camera: no longer crashes on open on a permissive build (the
  algoup library tried an engine redwood doesn't have).

## Recovery
- Recovery installs zips that aren't signed with the ROM's keys, such as
  AnyKernel3 kernels. It used to stop on the signature check, and with
  the log hidden it didn't even ask.

## Updates
- The Updater shows the changelog for an update that is already
  downloaded or installing too; it used to be blank there.

## Kernel (Suvkernel prebuilt #70 -> 4.4 #101, Linux 6.18.63 -> 6.18.66)

## Battery
- Screen off on Wi-Fi: about 71 mA -> 16 mA in a 10 minute test. The
  Wi-Fi chip now wakes for every third router beacon instead of every
  second one (Qualcomm's own setting for redwood).
- Screen off: light work runs only on the little cores; the big cores are
  capped at 1.23 GHz and the prime core at 1.06 GHz until the screen
  turns on.
- Screen on: background work and an app's light threads stay on the
  little cores; app launches still get the big cores. The prime core is
  used only when nothing else fits. A Settings scroll drew 70-160 mA less
  with the same jank.
- Short-lived processes (for example a kernel manager polling every 2 s)
  no longer wake the big cluster on an idle screen.
- Suspend always uses s2idle, the mode that reaches the chip's deepest
  sleep on redwood, and unused devices no longer keep the chip awake.

## Smoothness
- Read-ahead on the system and data partitions is 128 KB instead of 1 MB.
  In a 10 minute test storage reads dropped 42%, app reloads 44% and
  swapping 47%: fewer stutters when switching apps, and apps stay open
  longer.

## Fixes
- Vibration: short taps (keyboard, clicks) no longer get skipped, the
  motor calibration is reloaded if it reads back wrong, and its resonance
  is detected more accurately.
- Display: 16 fixes from Qualcomm's latest display driver (crashes in
  buffer handling and screen recording/casting, recovery after a hiccup);
  60/120 Hz switches no longer wait an extra frame for the backlight.
- Camera, audio, Wi-Fi, mobile data and secure-world drivers: Qualcomm
  security and crash fixes (out-of-bounds reads and writes, use-after-free,
  races). One of them, in the hardware crypto driver, may help DRM (L1)
  playback hangs.
- A restart sometimes showed the boot logo twice; fixed.
- A small kernel bug now only stops the app that hit it instead of
  resetting the phone.
- Fewer false error messages in the logs (hotword, audio routing, Wi-Fi
  6 GHz, swap at boot).

## Notes
- Known issue: if your router sends IPv6 router advertisements very often
  (some Airtel routers every 40 s), the phone still wakes for each one.
- Remove the Dolby KernelSU module (redwood_dolby_atmos) before flashing,
  or it will cover the ROM's own files.
- Check every file against its .sha256 / SHA256SUMS before flashing.
