# Dummy app for testing publishing

This is a standalone Android app, used for testing the plugin.

## Usage

```shell
.\gradlew -p test-app publishRelease -PfixtureVersion=1 --no-configuration-cache
.\gradlew -p test-app publishRelease -PfixtureVersion=2 --configuration-cache
```

The published artifacts should be under `products/Release/` with filenames likes `App_<VERSION>.apk` and `App_<VERSION>.apk.sha<ALG>`.

Alter `src/main/assets/publish-check.txt` and `-PfixtureVersion=<NUM>` to simulate source code changes.
Use `--no-configuration-cache` or `--configuration-cache` to test Configuration Cache compatibility.
