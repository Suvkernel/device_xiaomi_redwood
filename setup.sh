#!/bin/bash
#
# Set up redwood with the 6.18 kernel in an Evolution X (cnb) tree.
#
# Run it from the root of a synced Evolution X tree:
#   ~/redwood-evox-setup/setup.sh
#
# It clones the device tree, the 6.18 kernel prebuilt, the vendor blobs,
# Dolby, the compat shims, hardware/xiaomi and the MIUI camera, and the
# release keys. A repo that is already there is left as it is (set UPDATE=1
# to pull it instead). Then it checks that everything is in place.

set -euo pipefail

die() { echo "setup: $*" >&2; exit 1; }

[ -d .repo ] && [ -f build/envsetup.sh ] ||
    die "run this from the root of a synced Evolution X tree"
[ -f vendor/lineage/config/evolution.mk ] ||
    die "vendor/lineage isn't Evolution X (no config/evolution.mk)"

GH=https://github.com
# path  repo  branch  depth (0 = full history)
REPOS="
device/xiaomi/redwood             Suvkernel/device_xiaomi_redwood                    evox                   0
device/xiaomi/redwood-kernel-6.18 Suvkernel/device_xiaomi_redwood-kernel-6.18        main                   1
vendor/xiaomi/redwood             suvojeet-sengupta/vendor_xiaomi_redwood_pixelos    seventeen              1
vendor/xiaomi/redwood-miuicamera  genie1997/redwood_miuicamera                       seventeen              1
hardware/xiaomi                   LineageOS/android_hardware_xiaomi                  lineage-24.0           1
hardware/dolby                    suvojeet-sengupta/hardware_dolby                   moto/dolby-dolbyvision 1
hardware/redwood-compat           suvojeet-sengupta/android_hardware_redwood_compat  seventeen              1
"

clone() { # path repo branch depth
    local path=$1 repo=$2 branch=$3 depth=$4
    if [ -e "$path" ]; then
        local url
        url=$(git -C "$path" remote get-url origin 2>/dev/null || true)
        case "$url" in
        *"$repo" | *"$repo.git") ;;
        *) echo "    note: $path is there but comes from ${url:-somewhere else}, not $repo" ;;
        esac
        if [ "${UPDATE:-0}" = 1 ] && [ -d "$path/.git" ]; then
            git -C "$path" pull -q --ff-only origin "$branch" ||
                echo "    note: couldn't update $path, using it as it is"
            echo "    $path: updated"
        else
            echo "    $path: already there, skipped"
        fi
        return
    fi
    local args=(-q -b "$branch")
    [ "$depth" != 0 ] && args+=(--depth "$depth")
    git clone "${args[@]}" "$GH/$repo" "$path" || die "couldn't clone $repo ($branch) into $path"
    echo "    $path: cloned $repo ($branch)"
}

echo "==> Cloning the redwood repos"
while read -r path repo branch depth; do
    [ -n "$path" ] || continue
    clone "$path" "$repo" "$branch" "$depth"
done <<< "$REPOS"

echo "==> Setting up the release keys"
# keys.mk in the keys repo points at vendor/lineage-priv/keys, so the keys
# live there. Evolution X includes vendor/evolution-priv/keys/keys.mk, which
# only forwards to them (no second copy, so soong sees no duplicate modules).
KEYS=vendor/lineage-priv/keys
if [ -e "$KEYS" ]; then
    echo "    $KEYS: already there, skipped"
    [ "${UPDATE:-0}" = 1 ] && [ -d "$KEYS/.git" ] &&
        { git -C "$KEYS" pull -q --ff-only || echo "    note: couldn't update $KEYS"; }
else
    git clone -q "${KEYS_REPO:-$GH/suvojeet-sengupta/keys}" "$KEYS" ||
        die "couldn't clone the keys into $KEYS; set KEYS_REPO or clone them there by hand"
    echo "    $KEYS: cloned"
fi
[ -f "$KEYS/keys.mk" ] && [ -f "$KEYS/releasekey.pk8" ] ||
    die "$KEYS has no keys.mk or releasekey"
mkdir -p vendor/evolution-priv/keys
cat > vendor/evolution-priv/keys/keys.mk <<'MK'
# Written by redwood-evox-setup: the keys are in vendor/lineage-priv/keys
include vendor/lineage-priv/keys/keys.mk
MK
echo "    builds sign with $KEYS/releasekey"

echo "==> Checking"
grep -q "redwood-kernel-6.18" device/xiaomi/redwood/BoardConfig.mk ||
    die "device/xiaomi/redwood isn't the 6.18 device tree"
[ -f device/xiaomi/redwood/evolution.dependencies ] ||
    die "device/xiaomi/redwood isn't the evox branch (no evolution.dependencies)"
[ -f device/xiaomi/redwood-kernel-6.18/Image ] ||
    die "no 6.18 kernel in device/xiaomi/redwood-kernel-6.18"
[ -f vendor/xiaomi/redwood/redwood-vendor.mk ] || die "no vendor blobs in vendor/xiaomi/redwood"
[ -f hardware/dolby/dolby.mk ] || die "no Dolby in hardware/dolby"
[ -f hardware/redwood-compat/Android.bp ] || die "no redwood compat shims in hardware/redwood-compat"
[ -f vendor/xiaomi/redwood-miuicamera/device.mk ] ||
    echo "    note: no MIUI camera in vendor/xiaomi/redwood-miuicamera, building without it"

echo "    kernel $(sed -n 's/^release=//p' device/xiaomi/redwood-kernel-6.18/build-info.txt)"
echo
echo "Now build with: $(cd "$(dirname "$0")" && pwd)/build.sh -i"
