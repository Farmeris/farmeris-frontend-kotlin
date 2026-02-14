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
        androidSdk = pkgs.androidenv.androidPkgs.androidsdk;
      in
      {
        devShells.default = pkgs.mkShell {
          ANDROID_HOME = "${androidSdk}/libexec/android-sdk";
          ANDROID_SDK_ROOT = "${androidSdk}/libexec/android-sdk";
          JAVA_HOME = pkgs.jdk17.home;
          QT_QPA_PLATFORM = "wayland;xcb";

          buildInputs = with pkgs; [
            androidSdk
	    pkgs.androidenv.androidPkgs.platform-tools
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

            
            echo "--- ANDROID CLI DEVELOPMENT ENVIRONMENT ---"
            echo "1. Create AVD (once):"
            echo "   avdmanager create avd --name phone --package 'system-images;android-34;google_apis;x86_64'"
            echo ""
            echo "2. Run emulator:"
            echo "   emulator -avd phone"
            echo "   emulator -avd phone -no-audio -no-snapshot -gpu host &"
            echo ""
            echo "3. Build & install:"
            echo "   ./gradlew uninstallDebug installDebug"
            echo ""
            echo "4. Monitor API Logs:"
            echo "   adb logcat -s FarmerisApi"
            echo "-------------------------------------------"
          '';
        };
      }
    );
}
