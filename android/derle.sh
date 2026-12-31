#!/bin/bash
# Kullanım (Git Bash): bash derle.sh   ->  Butce.apk
set -e; cd "$(dirname "$0")"
SDK="$(cygpath -m "$LOCALAPPDATA")/Android/Sdk"; BT="$SDK/build-tools/36.0.0"; JAR="$SDK/platforms/android-37.0/android.jar"
export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"; J="$JAVA_HOME/bin"
O="$(cygpath -m "$(mktemp -d)")"
node sayfa.js
"$BT/aapt2.exe" compile --dir res -o "$O/res.zip"
"$BT/aapt2.exe" link -o "$O/a.apk" -I "$JAR" --manifest AndroidManifest.xml -A assets --java "$O/gen" "$O/res.zip"
"$J/javac.exe" -encoding UTF-8 --release 17 -nowarn -cp "$JAR" -d "$O/cls" "$O/gen/tr/butce/app/R.java" src/tr/butce/app/MainActivity.java
"$J/jar.exe" cf "$O/c.jar" -C "$O/cls" .
"$J/java.exe" -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib "$JAR" --output "$O" "$O/c.jar"
"$J/jar.exe" uf "$O/a.apk" -C "$O" classes.dex
"$BT/zipalign.exe" -f 4 "$O/a.apk" "$O/b.apk"
if [ ! -f imza/butce.jks ]; then mkdir -p imza
  node -e "process.stdout.write(require('crypto').randomBytes(18).toString('hex'))" > imza/sifre.txt
  "$J/keytool.exe" -genkeypair -keystore imza/butce.jks -storepass:file imza/sifre.txt -alias butce -keyalg RSA -keysize 3072 -validity 10950 -dname "CN=Butce" 
fi
"$J/java.exe" -jar "$BT/lib/apksigner.jar" sign --ks imza/butce.jks --ks-pass file:imza/sifre.txt --out Butce.apk "$O/b.apk"
rm -f Butce.apk.idsig; rm -rf "$O"
"$J/java.exe" -jar "$BT/lib/apksigner.jar" verify -v Butce.apk | grep -E "Verif|v[23]"; ls -l Butce.apk
