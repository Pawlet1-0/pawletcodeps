# Pawlet – Smart Island (improved spec, as implemented in 1.1.0)

## What the original prompt was missing (now added)
1. **Honest native support model.** Third-party apps cannot draw into Samsung Now Bar / HyperOS Focus / ColorOS Fluid Cloud directly (most need OEM allow-listing). The only public path is **Android 16 Live Updates** (promoted ongoing notifications: `requestPromotedOngoing`, `setShortCriticalText`, `POST_PROMOTED_NOTIFICATIONS`, user toggle via `canPostPromotedNotifications()`). OEM islands may surface these. On older Android, nothing is faked.
2. **Overlay mechanism already chosen.** Pawlet draws its pill via an AccessibilityService overlay (`TYPE_ACCESSIBILITY_OVERLAY`) with a prominent disclosure, so `SYSTEM_ALERT_WINDOW` is not requested at all (less permission friction, no foreground service).
3. **In-app fallback** when the overlay is off: the same island animates at the top of the app.
4. **Event engine with priorities and cooldowns** (charge 15 s, low battery 30 min, hunger 2 h, happy 4 h, social limit 15 min) so the island never spams.
5. **Don't interrupt full-screen use:** no expansion in landscape (videos, games), no expansion while the edit mode or panel is open.
6. **Tap to dismiss** an expanded island; it then springs back to the pill and the window shrinks so it never blocks touches.
7. **Cutout auto-alignment:** centred / left / right punch-hole detection with `Display.getCutout()`, used only until the user moves the pill manually; separate landscape position.
8. **Battery budget:** pill renders at 15 fps when idle, 30 fps only during an animation, 1 fps when the screen is off; animation intensity "Sakin" uses no spring overshoot and rarer idle animations. Battery state comes from a dynamically registered receiver inside the existing service (no new background service, no wake locks).
9. **Android 13+ notification permission** request, Android 16 promotion settings shortcut, and a status page that tells the user exactly what works on their phone.
10. **Integration points:** charging → eat animation and progress ring; low battery → hungry; needs → hunger/boredom/happiness; daily quests → goal; mini-game end → reward; level up → stars; social-media limit at 80 % → reminder.
11. **Animation library and monetisation:** 29 island animations (19 shared + 10 species-specific), 5 free, the rest unlocked with a rewarded ad, coins or Premium; at most 5 active at once, each with a preview button.
12. **Kotlin note:** the codebase is Java; all APIs used are standard Android APIs, so adding a Kotlin toolchain was unnecessary.
