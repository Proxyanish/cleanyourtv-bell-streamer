# Set up a Bell Streamer: instructions for Claude

Paste the part below the line into Claude Code (or another assistant with shell access) on a Windows,
macOS or Linux computer on the same network as the box, from a clone of this repository. It repeats
on another Bell Streamer what [README.md](README.md) describes. The rules in the repository's
[AGENTS.md](../AGENTS.md) still apply.

---

Set up my Bell Streamer (Askey `sti6130d324`, Android TV 12) from this repository. Do every step
yourself and do not stop to ask for my preferences: use the defaults below and tell me at the end what
I can personalise.

**Ask me one thing first: the box's IP address.** Nothing else.

Assume network debugging is already on. Only if the box does not answer on port 5555, tell me how to
switch it on, then carry on when I say it is done: Settings → System → About → press OK on "Build"
seven times, then Developer options → USB debugging (and Network debugging if shown). If the box
answers but refuses the key, tell me to choose "Always allow" on the TV's "Allow debugging?" prompt.

## Steps

1. **Tools.** Make the Python environment if `tools/venv` is missing
   (`py -3 -m venv tools\venv`, then `tools\venv\Scripts\pip install -r tools\requirements.txt`). Set
   `TV_HOST` to the address. You need JDK 17 and Android SDK 34 to build; if they are missing, install
   them into a working folder yourself and set `JAVA_HOME` and `ANDROID_HOME`. Run every Gradle build
   with `--no-daemon`.
2. **Connect and identify.** `tools\venv\Scripts\python.exe tools\tv.py "getprop ro.product.device"`
   must print `sti6130d324`. On any other box, stop and tell me: the list here was only applied on this
   one. (On the ARRIS VIP7802 Fibe TV box, disabled packages were switched back on by the box and each
   install was followed by a restart.)
3. **Back up** the package list, the disabled-package list, `getprop` and the three `settings list`
   tables into `backup/` before the first change.
4. **Debloat.** `tools\disable.ps1 -TvHost <ip> bell-streamer-askey\debloat.txt`. Leave the opt-in
   lines commented out: Assistant, Chromecast, the stock screensaver and the streaming apps stay.
   Never disable `com.quickplay.android.bellmediaplayer` (it is the TV service) or the firmware
   updater.
5. **Home screen.** `launcher\build-and-install.ps1 -TvHost <ip> -StockLauncher none -HomeKeyService`.
   Bell's Fibe app keeps the Home role, so the Home button goes through the launcher's key service.
6. **Add-ons.** In each of these folders under `addons/` run `gradlew --no-daemon assembleRelease`,
   send `app/build/outputs/apk/release/app-release.apk` with `tools\b64push.py <apk> /data/local/tmp/x.apk`
   and install it with `pm install -r` over `tools\tv.py`: `nepali-calendar`, `weather`,
   `photo-screensaver`, `sleep-timer`, `bluetooth-connect`, `headphones`, `hindu-calendar`,
   `world-clock`, `cp24-shortcut`. Never install an APK from a download site.
7. **Key services.** Installing or force-stopping the launcher switches its key service off. Set both
   back, in this order, and read the value back to confirm:

   ```
   settings put secure enabled_accessibility_services ""
   settings put secure enabled_accessibility_services com.gathin.tvhome/.HomeKeyService:io.github.luyzfernando08.sleeptimer/.SleepService
   settings put secure accessibility_enabled 1
   ```

   Do this again after every later step that restarts Home, the theme push included.
8. **Wallpaper and theme.** `tools\theme.ps1 -TvHost <ip> bell-streamer-askey\theme`, then step 7 again.
9. **Screensaver.** `settings put secure screensaver_components com.gathin.photodream/.PhotoDream`
   and `settings put secure screensaver_enabled 1`.
10. **Ad-blocking DNS.** `settings put global private_dns_specifier dns.adguard-dns.com`, then
    `settings put global private_dns_mode hostname`. Undo with `private_dns_mode opportunistic`.
11. **Cards.** Open Home with `am start -n com.gathin.tvhome/.MainActivity`. For each "New card from
    ..." prompt choose **Show card** (Right, then OK: `input keyevent 22`, `input keyevent 23`), with a
    screenshot before each press so you only press on that prompt.
12. **Check.** Take a screenshot of Home (`tools\tv.py --screenshot shots\home.png`; live TV gives an
    empty picture, that is normal). Open the CP24 tile from Home and confirm the Fibe app starts the
    channel. Then ask me to press the real Home button on the remote: an injected key does not prove it.

## Rules

- Disable, never uninstall; one list, undone by `tools\restore.ps1` with the same file.
- Do not send keys to the box while someone is watching it unless a step needs it; say so first.
- Never type a password, a PIN or an account sign-in on the box. Leave those to me.
- Change no file in the repository for this setup. The values under "what I can personalise" are the
  only edits, and only when I ask for them.
- If a step fails twice, stop, show me the output and say what is and is not done.

## Tell me at the end

- What was done, what was skipped, and what you could not verify.
- What is left for me on the TV: Google sign-in, any app from the Play Store (iMPlayer was used
  here), pairing a Bluetooth speaker, the city in the Weather add-on.
- What I can personalise, each a value in `config.xml` followed by step 5 and step 7 again:
  the Fibe tile's name (`app_labels`, "Home TV"), `greeting_name`, `credit_line`, `local_date_label` (the place name shown beside the English date,
  while the Nepali date follows Nepal time), `latitude` and
  `longitude` for the weather line, `dock_apps` and `columns` for the dock, `hidden_apps` for tiles to
  hide; `preferred_speaker` in the Bluetooth add-on's `strings.xml` for the speaker to reconnect; the
  call sign in the CP24 add-on's `ChannelActivity.java` for another channel.
- Ask whether to leave network debugging on. If not, switch it off and check with
  `tools\adb-closed.py <ip>` that port 5555 is closed.
