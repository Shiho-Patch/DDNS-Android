# Dynamic DNS Updater

A simple Android app to update Dynamic DNS records for various providers.

I started this project since I could not find any decent apps that could fulfil my (admittedly quite niche) use-case of updating dynamic DNS records from my phone. So I took the opportunity to learn about Android development with Kotlin and Jetpack Compose.

I am releasing this app in the hope that others might find it useful, even though it is still quite basic and there is a lot to be improved.

## Features

* Update IP address for supported Dynamic DNS providers.
* Manage multiple hosts.

Planned features:
* Add periodic update option
* Add option to update on network change
* Add IPv6 support
* Optional response logging
* Add ability to directly modify DNS records (e.g. TXT) on Tools screen. Currently, this only displays existing records.

## Supported Providers

* DuckDNS
* nsupdate.info
* No-IP
* Any provider that can be updated via URL
More may be added in the future.

## Screenshots

<img alt="Screenshot_20250224_172503.png" src="Screenshot_20250224_172503.png"/> <img alt="Screenshot_20250224_173313.png" src="Screenshot_20250224_173313.png"/>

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