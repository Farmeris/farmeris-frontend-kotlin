{
  description = "Farmeris – Kotlin Android";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs = { self, nixpkgs, flake-utils }:
    flake-utils.lib.eachSystem [ "x86_64-linux" ] (system:
      let
        pkgs = import nixpkgs {
          inherit system;
          config = {
            allowUnfree = true;
            android_sdk.accept_license = true;
          };
        };
        androidComposition = pkgs.androidenv.composeAndroidPackages {
          platformVersions = [ "34" "35" ];
          buildToolsVersions = [ "34.0.0" "35.0.0" ];
          abiVersions = [ "x86_64" ];
          includeEmulator = true;
          includeSystemImages = true;
          systemImageTypes = [ "google_apis_playstore" ];
          includeSources = false;
          useGoogleAPIs = true;
          extraLicenses = [
            "android-googletv-license"
            "android-sdk-arm-dbt-license"
            "android-sdk-preview-license"
            "google-gdk-license"
            "intel-android-extra-license"
            "intel-android-sysimage-license"
            "mips-android-sysimage-license"
          ];
        };
        androidSdk = androidComposition.androidsdk;
        avdName = "phone_play";
        avdConfig = "$HOME/.android/avd/${avdName}.avd/config.ini";
      in
      {
        devShells.default = pkgs.mkShell {
          ANDROID_HOME = "${androidSdk}/libexec/android-sdk";
          ANDROID_SDK_ROOT = "${androidSdk}/libexec/android-sdk";
          JAVA_HOME = pkgs.jdk17.home;
          QT_QPA_PLATFORM = "wayland;xcb";

          buildInputs = with pkgs; [
            androidSdk
            gradle
            jdk17
            kotlin
          ];

          LD_LIBRARY_PATH = pkgs.lib.makeLibraryPath (with pkgs; [
            vulkan-loader
            libGL
          ]);

          shellHook = ''
            export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
            unset GRADLE_OPTS

            # Auto-create and configure AVD if it doesn't exist
            if [ ! -d "$HOME/.android/avd/${avdName}.avd" ]; then
              echo "Creating AVD '${avdName}'..."
              avdmanager create avd \
                --name ${avdName} \
                --package 'system-images;android-35;google_apis_playstore;x86_64' \
                --device 'pixel_6' \
                --force
            fi

            # Always enforce correct config
            if [ -f "${avdConfig}" ]; then
              sed -i 's/^hw.keyboard = no/hw.keyboard = yes/' "${avdConfig}"
              sed -i 's/^PlayStore.enabled = no/PlayStore.enabled = yes/' "${avdConfig}"
              sed -i 's/^hw.gpu.enabled = no/hw.gpu.enabled = yes/' "${avdConfig}"
              grep -q '^hw.gpu.mode' "${avdConfig}" && \
                sed -i 's/^hw.gpu.mode = .*/hw.gpu.mode = host/' "${avdConfig}" || \
                echo 'hw.gpu.mode = host' >> "${avdConfig}"
              grep -q '^hw.ramSize' "${avdConfig}" && \
                sed -i 's/^hw.ramSize = .*/hw.ramSize = 4096/' "${avdConfig}" || \
                echo 'hw.ramSize = 4096' >> "${avdConfig}"
            fi

            echo "--- ANDROID CLI DEVELOPMENT ENVIRONMENT ---"
            echo "  emulator -avd ${avdName} -gpu host"
            echo "  ./gradlew uninstallDebug installDebug"
            echo "  adb logcat -s FarmerisApi"
            echo "-------------------------------------------"
          '';
        };
      }
    );
}
