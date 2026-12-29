#!/bin/bash
set -e
cd "$(dirname "$0")"
export JAVA_HOME=$(ls -d ~/workspace/tools/buildenv/jdk-17* | head -1)
export PATH=$JAVA_HOME/bin:$PATH
VC=227
VN=2.2.7
SDK=~/workspace/tools/buildenv/android-sdk
BT=$SDK/build-tools/34.0.0
AJAR=$SDK/platforms/android-34/android.jar
rm -rf build && mkdir -p build/classes build/dex
# compile stubs + module against android.jar
find ~/workspace/tools/xposed-stubs -name "*.java" > build/sources.txt
find src -name "*.java" >> build/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -cp "$AJAR" -d build/classes @build/sources.txt
# dex only module classes (exclude xposed stubs, provided by LSPosed at runtime)
mkdir -p build/module-classes
cp -r build/classes/com build/module-classes/
java -cp $BT/lib/d8.jar com.android.tools.r8.R8 --release --lib "$AJAR" --pg-conf proguard-rules.pro --output build/dex $(find build/module-classes -name "*.class")
# compile resources
$BT/aapt2 compile --dir res -o build/res.zip
# package apk
$BT/aapt2 link --auto-add-overlay -o build/unsigned.apk -I "$AJAR" --manifest AndroidManifest.xml -R build/res.zip -A assets --min-sdk-version 26 --target-sdk-version 34 --version-code $VC --version-name $VN
cp build/dex/classes.dex build/classes.dex && cd build && zip -q unsigned.apk classes.dex && cd ..
# keystore
if [ ! -f build.keystore ]; then
  keytool -genkeypair -keystore build.keystore -alias dashixiong -keyalg RSA -keysize 2048 -validity 10000 -storepass CHANGE_ME -keypass CHANGE_ME -dname "CN=dashixiong, OU=xiaoshimei, O=dashixiong, L=China, C=CN"
fi
$BT/zipalign -f 4 build/unsigned.apk build/aligned.apk
$BT/apksigner sign --ks build.keystore --ks-pass pass:CHANGE_ME --key-pass pass:CHANGE_ME --out zidonghuifu.apk build/aligned.apk
$BT/apksigner verify zidonghuifu.apk && echo APK_OK
BADGING=$($BT/aapt dump badging zidonghuifu.apk | head -1)
echo "$BADGING"
echo "$BADGING" | grep -q "versionCode='$VC' versionName='$VN'" || { echo "APK_VERSION_MISMATCH expected $VC/$VN"; exit 1; }
cp zidonghuifu.apk 自动回复.apk
echo "APK_INTERNAL_VERSION_OK $VC $VN"
ls -lh *.apk
