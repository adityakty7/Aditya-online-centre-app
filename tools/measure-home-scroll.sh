#!/usr/bin/env bash
# Run on an unlocked test phone with the app installed and Home available on launch.
# ANDROID_SERIAL selects a device when more than one is connected.
set -euo pipefail
package=com.aistudio.adityaonline.ktybhr
component=$(adb shell cmd package resolve-activity --brief "$package" | tr -d '\r' | tail -1)
[[ "$component" == "$package/"* ]] || { echo "Install the test APK first." >&2; exit 1; }
size=$(adb shell wm size | tr -d '\r' | awk 'END {print $NF}')
[[ "$size" =~ ^([0-9]+)x([0-9]+)$ ]]
x=$((BASH_REMATCH[1] / 2))
height=${BASH_REMATCH[2]}
for run in 1 2 3 4 5; do
    echo "Run $run"
    adb shell am start -S -W -n "$component"
    sleep 2
    # Stop if a permission dialog, lock screen or another app took focus.
    adb shell dumpsys window | grep 'mCurrentFocus=' | grep -F "$package/" >/dev/null
    adb shell dumpsys gfxinfo "$package" reset >/dev/null
    for swipe in 1 2 3 4 5 6; do
        adb shell input swipe "$x" "$((height * 3 / 4))" "$x" "$((height / 4))" 350
        sleep 0.25
    done
    adb shell dumpsys gfxinfo "$package" | grep -E 'Total frames rendered|Janky frames|90th percentile|95th percentile|99th percentile'
done
