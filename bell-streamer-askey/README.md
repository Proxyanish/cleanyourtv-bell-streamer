# Bell Streamer (Askey sti6130d324, Android TV 12)

A fork of [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) set up for the Bell Streamer
(Bell Canada's Askey box, codename `sti6130d324`, Amlogic, Android TV 12, firmware `STTC.20260820`).
Everything outside this folder and the launcher changes listed below is the upstream project, under its
MIT licence.

## Let Claude do it

[PROMPT.md](PROMPT.md) is a prompt for Claude Code that asks for the box's IP address and then does
the whole setup below by itself.

## What is here

- `debloat.txt`: 13 packages disabled (not uninstalled) on this box, with opt-in lines for Assistant,
  Chromecast, the stock screensaver and the streaming apps. Applied and kept across reboots on one box.
- Launcher changes in `launcher/`, all marked "Local patch" in the source:
  - **Fibe TV tile.** Bell's Fibe app answers only `MAIN`/`HOME`, so it had no tile. A dock app with
    neither a leanback nor a launcher entry now gets one from its HOME activity. It is labelled
    "Home TV" here (`app_labels`, `app_banners` in `config.xml`).
  - **Nepali (Bikram Sambat) date** under the top-right buttons, three lines: weekday and date in
    Devanagari, the date in Latin letters, and the Gregorian date (`nepali_date`). Also shown on the
    clock screensaver. The month table is from medic/bikram-sambat (Apache 2.0, see
    `launcher/LICENSE-bikram-sambat`).
  - **Weather line** under the clock from Open-Meteo (`header_weather`). Off until you set `latitude`
    and `longitude` in `config.xml`. This adds the `INTERNET` permission to the launcher; only the two
    coordinates are sent.
  - **Wi-Fi button** as an icon alone, green while connected and grey while not (`wifi_icon_status`).
  - A larger clock, and a text banner for StbEmu.

## What this box needs

- **Home button.** Bell's Fibe app registers as Home with priority 2, so
  `cmd package set-home-activity` reports success and changes nothing. Install with the Home key
  service instead and leave Bell's app enabled, since it is also the TV service:

  ```
  launcher\build-and-install.ps1 -TvHost <tv ip> -StockLauncher none -HomeKeyService
  ```

- **Held Volume keys.** With the key service filtering keys, a held Volume key steps once and stops.
  Put `"volume_pauses_filter": true` in your theme's `config.json`: the first press steps once, a hold
  within the next 4 seconds repeats.
- **Network debugging.** Developer options → USB debugging opens port 5555 on this box; toggle it off
  and on, then restart, if the port stays closed.

## Apply the list

```
tools\disable.ps1 -TvHost <tv ip> bell-streamer-askey\debloat.txt
tools\restore.ps1 -TvHost <tv ip> bell-streamer-askey\debloat.txt
```

## Add-ons on this box

Installed on one Bell Streamer from `addons/`, each built with `./gradlew --no-daemon assembleRelease`:

- `nepali-calendar`, `weather`, `photo-screensaver`, `sleep-timer`, `bluetooth-connect`, `headphones`.
- `cp24-shortcut`: a Home tile that opens CP24 in the Fibe app. The call sign is in
  `ChannelActivity.java`; change it for another channel.
- `hindu-calendar` (Panchang): opens on the North Indian calendar with Toronto picked from the TV's
  time zone. Its readings were not compared against a printed panchang.
- `world-clock`: starts with Local, London and Sydney. For other first-run clocks change `DEFAULTS` in
  `ClockModel.java` before building (this box uses Local and `Asia/Kathmandu`), or use Add city.

Home asks once per add-on whether to show its card.

## Not tested

Other Bell boxes (the ARRIS VIP7802 is a different device), other firmware versions, and a factory
reset with the Play Auto Install package disabled.

## Wallpapers and theme

`theme/` is the theme used on this box: `config.json` plus five 1920x1080 pictures in `wallpapers/`
(moon walk, star cat, fire bird and two hummingbirds), shown in turn. Push it with
`tools	heme.ps1 -TvHost <tv ip> bell-streamer-askey	heme`.
