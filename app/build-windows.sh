#!/bin/bash
# Windows (Git Bash) version of build.sh: runs d8 and apksigner through java, since the .bat
# wrappers break on the $ in inner-class file names. Output: CarPlay-media.apk
set -eo pipefail
export MSYS_NO_PATHCONV=1
cd "$(dirname "$0")"
JAVA_HOME=${JAVA_HOME:-$(ls -d "/c/Program Files/Microsoft/jdk-17"* | head -1)}
export PATH="$JAVA_HOME/bin:$PATH"
SDK=${ANDROID_HOME:-C:/Users/$USERNAME/android-sdk}
BT=$(ls -d "$SDK"/build-tools/* | tail -1)
JAR=$(ls -d "$SDK"/platforms/*/android.jar | tail -1)
KS=${KS:-C:/Users/$USERNAME/.android/debug.keystore}

rm -rf build && mkdir -p build/stubs build/classes
javac -nowarn -source 8 -target 8 -bootclasspath "$JAR" -d build/stubs $(find stubs -name '*.java')
javac -nowarn -source 8 -target 8 -bootclasspath "$JAR" -cp build/stubs -d build/classes $(find src -name '*.java')
jar cf build/app-classes.jar -C build/classes .
java -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 --min-api 27 --lib "$JAR" --output build build/app-classes.jar
"$BT/aapt2.exe" link -o build/unsigned.apk -I "$JAR" --manifest AndroidManifest.xml
(cd build && jar uMf unsigned.apk classes.dex)
"$BT/zipalign.exe" -f 4 build/unsigned.apk build/aligned.apk
java -jar "$BT/lib/apksigner.jar" sign --ks "$KS" --ks-pass pass:android --out CarPlay-media.apk build/aligned.apk
echo "built $(pwd)/CarPlay-media.apk"
