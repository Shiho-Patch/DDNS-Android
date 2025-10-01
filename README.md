# Dynamic DNS Updater

A simple Android app to update Dynamic DNS records for various providers.

I started this project since I could not find any decent apps that could fulfil my (admittedly quite niche) use-case of updating dynamic DNS records from my phone. So I took the opportunity to learn about Android development with Kotlin and Jetpack Compose.

I am releasing this app in the hope that others might find it useful, even though it is still quite basic and there is a lot to be improved.

## Features

* Update IP address for supported Dynamic DNS providers
* Manage multiple hosts
* IPv4 & IPv6
* Update IP periodically in background
* Optional logging

Planned features:
* Add option to update on network change
* Add ability to directly modify DNS records (e.g. TXT) on Tools screen. Currently, this only displays existing records.
* Cloudflare support

## Supported Providers

* DuckDNS
* nsupdate.info
* No-IP
* OpenDNS
* dns.he.net
* Any provider that can be updated via URL

More may be added in the future.

## Installation
<a href="https://apt.izzysoft.de/fdroid/index/apk/xyz.philei.ddnsupdater">
    <img alt="Get it on IzzyOnDroid" src="https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroidButton.svg" height="60">
</a> &nbsp;&nbsp;&nbsp;
<a href="https://codeberg.org/phileix/ddns-android/releases">
    <img alt="Get it on Codeberg" src="https://get-it-on.codeberg.org/get-it-on-blue-on-white.png" height="60">
</a> &nbsp;&nbsp;&nbsp;
<a href="https://obtainium.imranr.dev/">
    <img alt="Get it on Obtanium" src="https://github.com/ImranR98/Obtainium/blob/main/assets/graphics/badge_obtainium.png?raw=true" height="60">
</a>


## Screenshots

<img width="300" alt="screenshot of main screen" src="screenshots/Screenshot_20250617_215526.png"/> &nbsp;&nbsp;&nbsp;
<img width="300" alt="screenshot of tools screen" src="screenshots/Screenshot_20250617_215629.png"/>
<img width="300" alt="screenshot of tools screen" src="screenshots/Screenshot_20250617_215700.png"/>


## Building and Running

This app is built with Android Studio and uses Kotlin. To build and run the app:

1. Clone the repository.
2. Open the project in Android Studio.
3. Build and run the app on an emulator or physical device.

## Contributing

Contributions are more than welcome! If you find any bugs or have suggestions for new features, please open an issue or submit a pull request.
Also, I am aware that this code might be quite messy and can surely use some improvements, so happy for any general input too.

## License

This project is licensed under the [GNU General Public License v3.0](LICENSE).