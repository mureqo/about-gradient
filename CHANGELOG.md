# Changelog

## 0.9 beta
- Rename the module to OP About Phone. Keep the module ID, APK package and update feed for existing installations.
- Long-press the identity banner: fade out, brief fireworks without text, fade in. Avoid repeated triggers; respect disabled system animations.
- Preserve real device and ROM information and the Settings-only hook.

## 0.8 beta
- Draw intersecting orange and red, violet and blue arcs locally behind the device information. The text shading follows the actual line bounds.
- Show the reported ROM name, its version and Android release on separate lines. Generic Android shows its release once.
- Measure against the current Settings pane. Model and storage share a row when space permits. Large fonts and narrow windows can stack the tiles and specifications.
- Show actual data partition use and omit the battery row when presence or charge is unavailable.
- Keep the original Settings fragment, scroll handling and return action. This layout awaits device testing.

## 0.7 beta
- Original warm-to-blue abstract hero artwork inspired by a supplied layout reference.
- Verified readable chipset names for Nothing Phone (3a) / Pro and Switch OLED; verified common Qualcomm identifiers with conservative ambiguous-ID fallback.
- Prefer the full LineageOS version property.
- Magisk update feed for future releases.
- 29 local tests passed: 13 ROM, 6 viewport, 10 chipset. Signed APK and exact ZIP payload verified.
- Current 0.7 screen has not yet been device-tested. Earlier builds were tested on Nothing Phone (3a) Pro and Switch OLED.

## Prior beta work
Native Settings integration, honest hardware data, scoped scroll viewport, one visual focus and no bright highlights.
