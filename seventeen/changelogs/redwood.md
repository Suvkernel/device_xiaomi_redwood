# PixelOS 17 QPR2 for redwood (POCO X5 Pro 5G)

Changes since 20261213-2100

## Android 17 QPR2
- Rebased on PixelOS Android 17 QPR2 (android-17.0.0_r2), security patch
  December 2026.
- App Lock is now Android's own built-in App Lock. The earlier App Lock
  patch is gone, so set up your locked apps again in Settings.
- MIUI Camera works on QPR2: it no longer crashes when it opens.
- Screen cast (WFD) and IMS video calls kept working on QPR2.
- Vendor blobs match the HyperOS OS2.0.17.0 dump: stock WfdService, and
  libmisoundfx removed.

## Kernel (Suvkernel 4.8 #132 -> 4.9.1 #141, Linux 6.18.68)
- Linux 6.18.68 LTS.
- The boot logo no longer goes black for a moment early in boot.
- Bluetooth can suspend again after a transmit error, instead of staying
  awake and draining the battery.
- Camera: no more black lines in the preview of a video call from the
  second camera session after boot, and camera work no longer starts
  6-15 ms late.
- Touch works on replacement panels that do not strap the panel ID pins.
- Thermal follows the real screen on and off.
- Mobile data no longer floods the kernel log.
- Root: the KernelSU manager picks the kg5 module by itself.

## Notes
- This update is about 3 GB. Download it on Wi-Fi.
- If the download does not start, set Private DNS (Settings > Network &
  internet) to dns.google and check again, or flash the zip from
  recovery.
