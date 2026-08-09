# AppTracker

AppTracker is a small Android app for putting a daily time budget on the apps that eat your day. You pick the apps you want to keep
in check, give each one an allowance, and once that allowance runs out the app is blocked until the next day.

It targets Android 11 and up, and it's written in Kotlin with Jetpack Compose.

## App blocking

Stock Android won't let one app kill another or stop it from launching - that needs root, or an enterprise device-owner setup nobody's
going to do on their personal phone. So AppTracker does what every no-root blocker does - an accessibility service watches for the moment
a blocked app comes to the foreground, throws you back to the home screen, and drops a full-screen block over it. In practice the app
becomes unusable for the rest of the day, but it's a speed bump, not a cage - someone determined can go into system settings and switch
the accessibility service off. The app tells you this during setup.

If you're using it on yourself to break a habit, that friction is usually enough. If you're trying to lock down someone else's phone,
this isn't the tool.

## How it works day to day

Add the apps you want to limit, set a daily limit for each, and turn tracking on per app. There are two bits of deliberate friction:

- Stopping tracking on an app makes you type a randomly generated code. It's different every time, so you can't do it on muscle memory.
- You can only change an app's limit while it's switched off. If it's actively being tracked, the limit is locked until you turn it off
- (which, again, needs the code).

While an app is tracked you get nudged at 30, 10 and 1 minute remaining, then the block screen when the time's gone. Everything resets
at the start of the next day, and you can move that reset time in settings.

## What it does

- Per-app daily limits, to the minute.
- Separate weekday and weekend budgets - or set a limit to zero to block an app outright, every time it's opened.
- Warnings at 30 / 10 / 1 minutes left, then the block screen.
- A history screen with a weekly/monthly usage chart and a "days under limit" streak for each app, so you can actually tell whether
it's working.
- English and Russian.
- A couple of nudges for phones (Xiaomi, Huawei, Oppo, etc.) that are aggressive about killing background apps.

## Permissions

None of these are the ordinary runtime kind except notifications - they're "special access" toggles you grant once from Settings:

- **Usage access** - to measure how long each app is actually in the foreground.
- **Accessibility service** - to see the foreground app in real time and do the blocking.
- **Display over other apps** - to draw the block screen.
- **Notifications** - for the 30/10/1 warnings.

It'll also point you at the battery-optimization exemption. That one's optional but it matters on phones that like to kill
background services.

## Building

It's a normal Gradle Android project:

```bash
./gradlew :app:assembleDebug
```

…or open it in Android Studio and hit run.

The toolchain is on the bleeding edge - AGP 9, Gradle 9.5, JDK 25, `compileSdk`/`targetSdk` 37. You'll need a matching (canary)
Android Studio and a JDK 25 to build it as-is. On a stable setup you'll have to walk the versions in `gradle/libs.versions.toml` back down.

The unit tests cover the time accounting, the daily rollover, the confirmation code, and the history math:

```bash
./gradlew test
```

## Under the hood

There are no annotation processors anywhere in here. Dependency injection is a plain handwritten container, and
persistence is DataStore + kotlinx.serialization instead of Room. Partly taste, partly to avoid picking a fight with a very new toolchain
- so no Hilt, no Dagger, no KSP, no Room, no reflection-y magic.

The main piece is a `TrackingEngine` that holds the per-app counters in memory. The current foreground app is read from `UsageStatsManager`
once a second (the accessibility service is a lower-latency fallback and does the actual blocking). A foreground service keeps the
process alive and owns the ongoing notification. Counters and history are written out as JSON.

## The look

The interface is unapologetically lifted from Persona 5's menus - hard angles, skewed panels, big italic caps, halftone dots - with
the red swapped out for green. The two display faces, Anton and Saira Condensed, are bundled under the SIL Open Font License.

## Where it falls short

- It's bypassable, as covered above. Treat it as friction, not enforcement.
- Aggressive battery managers can still kill the background service. The reliability screen and the battery exemption help, but it's
device-dependent and there's no bulletproof fix without the manufacturer playing along.
- It's a personal project, not a Play Store release. Expect a few rough edges.

## License

AppTracker is licensed under the GNU General Public License v3.0 - see [LICENSE](LICENSE) for the full text.

The exception is the bundled fonts, Anton and Saira Condensed, which keep their own SIL Open Font License. Their license files are
in `licenses/`.
