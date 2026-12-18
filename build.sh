#!/data/data/com.termux/files/usr/bin/bash
set -e
R="$HOME/nur_apk"; S="$R/app/src/main"; O="$R/build"
rm -rf "$O"; mkdir -p "$O/gen" "$O/obj" "$O/apk"
SDK=""
for c in "$HOME/ismail_apk/android-sdk" "$ANDROID_HOME" "$ANDROID_SDK_ROOT" "$HOME/android-sdk" "$PREFIX/share/android-sdk"; do
  if [ -n "$c" ] && [ -d "$c" ]; then SDK="$c"; break; fi
done
[ -n "$SDK" ] || { echo "XETA: android-sdk tapilmadi"; exit 1; }
AJ=$(ls -d "$SDK"/platforms/android-*/android.jar 2>/dev/null | sort -V | tail -1)
[ -n "$AJ" ] || { echo "XETA: android.jar yoxdur -> $SDK/platforms"; exit 1; }
BT=$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -1)
ft(){ if [ -n "$BT" ] && [ -x "$BT/$1" ]; then echo "$BT/$1"; else command -v "$1" || true; fi; }
AAPT2=$(ft aapt2); D8=$(ft d8); ZA=$(ft zipalign); SIGN=$(ft apksigner)
[ -n "$AAPT2" ] || { echo "XETA: aapt2 -> pkg install aapt2"; exit 1; }
[ -n "$D8" ] || D8=$(command -v dx || true)
[ -n "$D8" ] || { echo "XETA: d8/dx -> pkg install dx"; exit 1; }
[ -n "$ZA" ] || { echo "XETA: zipalign yoxdur"; exit 1; }
[ -n "$SIGN" ] || { echo "XETA: apksigner -> pkg install apksigner"; exit 1; }
command -v javac >/dev/null || { echo "XETA: javac -> pkg install openjdk-17"; exit 1; }
[ -f "$S/assets/index.html" ] || { echo "XETA: assets/index.html yoxdur"; exit 1; }
grep -q "</html>" "$S/assets/index.html" || { echo "XETA: index.html tam deyil"; exit 1; }
echo "SDK: $SDK"; echo "JAR: $AJ"; echo "BT : $BT"
"$AAPT2" compile --dir "$S/res" -o "$O/res.zip"
"$AAPT2" link -o "$O/apk/base.apk" -I "$AJ" \
  --manifest "$S/AndroidManifest.xml" -A "$S/assets" \
  --java "$O/gen" --auto-add-overlay "$O/res.zip"
javac -nowarn -source 1.8 -target 1.8 -encoding UTF-8 \
  -bootclasspath "$AJ" -d "$O/obj" \
  $(find "$S/java" -name '*.java') > "$O/javac.log" 2>&1 || { cat "$O/javac.log"; exit 1; }
if [ "$(basename "$D8")" = "dx" ]; then
  "$D8" --dex --output="$O/classes.dex" "$O/obj"
else
  "$D8" --release --lib "$AJ" --min-api 21 --output "$O" $(find "$O/obj" -name '*.class')
fi
[ -f "$O/classes.dex" ] || { echo "XETA: dex yaranmadi"; exit 1; }
python -c "import zipfile,sys;z=zipfile.ZipFile(sys.argv[1],'a');z.write(sys.argv[2],'classes.dex');z.close()" "$O/apk/base.apk" "$O/classes.dex"
"$ZA" -f -p 4 "$O/apk/base.apk" "$O/apk/aligned.apk"
KS="$R/nur.keystore"
if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -storepass nur123456 -keypass nur123456 \
    -alias nur -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=NUR Dua, O=NUR, C=AZ" >/dev/null 2>&1
fi
"$SIGN" sign --ks "$KS" --ks-pass pass:nur123456 --key-pass pass:nur123456 \
  --ks-key-alias nur --out "$R/NUR.apk" "$O/apk/aligned.apk"
echo ""
echo "HAZIR: $R/NUR.apk  ($(du -h "$R/NUR.apk" | cut -f1))"
echo "Qurasdir: termux-open $R/NUR.apk"
