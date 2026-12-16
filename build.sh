#!/bin/bash
# بناء APK من المصدر.
# محتاج: Android SDK build-tools (aapt2, d8, apksigner)، منصة android-35، و ecj.jar، ومكتبة adhan.
# متغيرات البيئة: HASNA_KEYSTORE (مسار ملف التوقيع)، HASNA_KS_PASS (كلمة سر المفتاح).
# مثال: APP=app OUT=hasna.apk HASNA_KEYSTORE=~/hasna.p12 HASNA_KS_PASS=... bash build.sh
set -e
SDK=/tmp/sdk; BT=$SDK/bt/android-15; PLAT=$SDK/plat/android-35/android.jar
APP=$APP; B=/tmp/hasna-build
rm -rf $B; mkdir -p $B/res $B/gen $B/classes $B/dex
$BT/aapt2 compile --dir $APP/res -o $B/res.zip
$BT/aapt2 link -o $B/base.apk -I $PLAT --manifest $APP/AndroidManifest.xml -A $APP/assets -R $B/res.zip \
  --java $B/gen --min-sdk-version 26 --target-sdk-version 35 --version-code 18 --version-name 0.9.10 --auto-add-overlay
java -jar $SDK/ecj.jar -encoding UTF-8 -source 8 -target 8 -nowarn -cp "$PLAT:$SDK/adhan.jar" -d $B/classes $(find $APP/src $B/gen -name '*.java')
$BT/d8 --lib $PLAT --min-api 26 --output $B/dex $(find $B/classes -name '*.class') $SDK/adhan.jar
python3 - "$B" <<'PY'
import sys,zipfile,shutil,os
B=sys.argv[1]
shutil.copy(f'{B}/base.apk',f'{B}/with-dex.apk')
with zipfile.ZipFile(f'{B}/with-dex.apk','a',zipfile.ZIP_DEFLATED) as z:
    z.write(f'{B}/dex/classes.dex','classes.dex')
print('dex added', os.path.getsize(f'{B}/with-dex.apk'))
PY
$BT/zipalign -f -p 4 $B/with-dex.apk $B/aligned.apk
$BT/apksigner sign --ks "$HASNA_KEYSTORE" --ks-pass env:HASNA_KS_PASS --key-pass env:HASNA_KS_PASS --ks-type PKCS12 --out $OUT $B/aligned.apk
$BT/apksigner verify --print-certs $OUT | head -4
ls -l $OUT
