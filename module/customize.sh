# Install from the Magisk app only. No live Settings modification or boot scripts.
[ "$BOOTMODE" = true ] || abort "Install from Magisk app, not recovery"
case "$API" in ""|*[!0-9]*) abort "Cannot determine Android API";; esac
[ "$API" -ge 28 ] || abort "Android 9 or newer required"
ui_print "- OP About Phone 0.9 beta"
ui_print "- Systemless APK; no launcher icon"
ui_print "- Requires a compatible LSPosed framework"
ui_print "- Enable module in LSPosed, scope: Settings"
ui_print "- Unsupported Settings remains unchanged"
