# Dynamic DNS Updater

A simple Android app to update Dynamic DNS records for various providers.

There were two reasons for starting this project:
1. For learning Android development with Kotlin and Jetpack Compose.
2. I had a pretty niche use case for a Dynamic DNS updater app for Android, to update my IP on the go and found that there was no existing solutions comparable to likes of ddclient or inadyn.

I am releasing it  in the hope that others might find it useful, even though it is still quite basic.

## Features

* Update IP address for supported Dynamic DNS providers.
* Manage multiple hosts.
* View current IP address and update status.
* Customizable settings (dark mode, dynamic colors).

Planned features:
* Add periodic update option
* Add option to update on network change
* Add IPv6 support

## Supported Providers

* DuckDNS
* nsupdate.info
* No-IP
* Custom providers with URL that can be called
* (More providers to be added)

## Screenshots

(Coming soon)

## Building and Running

This app is built with Android Studio and uses Kotlin. To build and run the app:

1. Clone the repository.
2. Open the project in Android Studio.
3. Build and run the app on an emulator or physical device.

## Contributing

Contributions are welcome! If you find any bugs or have suggestions for new features, please open an issue or submit a pull request.
Also, I am aware that this code might be quite messy and can surely use some improvements, so happy for any general input too.

## License

This project is licensed under the [GNU General Public License v3.0](LICENSE).