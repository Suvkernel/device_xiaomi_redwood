# PixelOS 17 for redwood (POCO X5 Pro 5G)

Changes since 20261207-1111

## Dolby
- Spatial audio: Dolby's Spatial audio profile now shows in the Dolby app,
  above Stereo audio, and works on the speakers, wired headphones and
  Bluetooth. Android's own Spatial audio switch (Settings > Sound) finds it
  too. Head tracking is not supported.
- Speakers play in stereo through Dolby. Before, Dolby treated them as one
  mono speaker.
- Turning the phone no longer swaps the left and right speakers for a moment
  and then swaps them back. Only the audio driver follows the rotation now.
- Wired headphones no longer crackle or distort at high volume: Dolby keeps
  some headroom and no longer boosts the top of the volume range.
- Light mode: a profile's edit page (Smart audio) was a black screen. It now
  has a proper background.

## Display
- Settings > Display > DC dimming: a switch for Suvkernel's flicker-free low
  brightness. Below a brightness threshold the panel stays out of its
  flickering range and the picture is dimmed in software instead.
- A Threshold slider sets where DC dimming starts, from 5% to 40% of normal
  maximum brightness (default 20%). Higher avoids more flicker but shows
  more banding in dark scenes.
- Both settings stay after a restart.

## Recovery and flashing
- Recovery trusts Suvkernel's signing key, so Suvkernel kernel zips install
  without the "Signature verification failed" prompt.
- The fastboot zip also flashes on phones whose bootloader calls the device
  redwoodin.

## Kernel (Suvkernel 4.4 #101 -> 4.7 #128, Linux 6.18.66 -> 6.18.67)

### Battery and deep sleep
- teo is the idle governor: cores pick the right sleep depth far more often.
- With the screen off, idle cores stop the 4 ms tick and sleep longer. In a
  screen-off test, SoC deep sleep went from 26% to 37% and the average drain
  from 122 mA to 84 mA.
- Mobile data keeps the phone awake for 30 ms after a lone packet instead
  of 100-125 ms. Download and upload speed are the same.
- Wi-Fi: routers that send IPv6 router advertisements every 40 s (some
  Airtel routers) no longer wake the phone each time.
- fq is the default network queue, so bbr wakes the CPU less often.
- schedutil climbs to a higher speed only after a short wait, saving power
  on brief bursts; heavy work still gets full speed at once.

### Charging
- The charge limit works: charging stops at the limit and resumes 5% below
  it, or when you unplug.
- Battery and USB report the real charging watts instead of a fixed 10 W.
- The charging sound plays once on plug-in instead of twice.

### Smoother
- Four scheduler fixes from Linux 7.1 and 7.2: fewer rare long touch and UI
  delays under heavy load, and heavy work reaches the big cores sooner.
- LZ4 v1.11.1: about 12% faster decompression for zram and system reads.

### Calls and USB
- Bluetooth headset calls no longer turn robotic after the headset
  reconnects or you switch between Bluetooth and the speaker.
- USB no longer drops at boot or when you plug in.

### Display
- DC dimming in the display driver (the switch is in Settings > Display).
  Its threshold is capped at the normal maximum brightness, so it can
  never push low brightness into the high-brightness range.

### More
- The flashlight can go up to 500 mA (set it with SuvParts).
- NTFS read and write for USB drives; nftables and ipset for firewall and
  VPN apps.
- Linux 6.18.67: 759 upstream stability and security fixes, 259 of them in
  code redwood runs (memory, storage, Bluetooth, network, USB accessories).

### Boot
- No more init errors at boot for kernel nodes that 6.18 doesn't have.

## Notes
- If you installed the Dolby app update or any Dolby test module by hand,
  remove it before updating, or it will cover the ROM's own files.
- Known issue: Dolby's Spatial audio has no head tracking.
- Check every file against its .sha256 / SHA256SUMS before flashing.
