#!/usr/bin/env bash
# Builds the review package: a runnable jar, a Windows launcher, an Arabic
# readme, one PNG per screen, and the source, all zipped together.
#
#   ./preview.sh            -> dist/sal7ly-provider-preview.zip
#
# Needs a JDK 9+ to build (the classes target Java 8, so any Java 8+ runtime
# runs the jar).
set -e
cd "$(dirname "$0")"

NAME=sal7ly-provider
DIST=dist
STAGE=$DIST/$NAME

rm -rf out "$DIST"
mkdir -p out
javac --release 8 -encoding UTF-8 -d out $(find src -name '*.java')
cp -r assets out/

# ---- screens: every screen the Shot renderer knows about -------------------
mkdir -p "$STAGE/screens"
java -cp out sal7ly.Shot "$STAGE/screens"

# ---- jar (classes + assets + fonts inside) --------------------------------
mkdir -p "$STAGE/jarroot"
cp -r out/. "$STAGE/jarroot/"
cp -r fonts "$STAGE/jarroot/fonts"
printf 'Manifest-Version: 1.0\nMain-Class: sal7ly.App\n' > "$STAGE/manifest.txt"
( cd "$STAGE/jarroot" && jar cfm "../$NAME.jar" ../manifest.txt . )
rm -rf "$STAGE/jarroot" "$STAGE/manifest.txt"

# ---- launcher, readme, source --------------------------------------------
cat > "$STAGE/RUN-Windows.bat" <<'BAT'
@echo off
chcp 65001 >nul
cd /d "%~dp0"
where javaw >nul 2>nul
if errorlevel 1 (
  echo Java is not installed. Install Java 8 or newer, then run this file again.
  echo.
  pause
  exit /b 1
)
start "" javaw -jar "sal7ly-provider.jar"
BAT

cat > "$STAGE/README-AR.txt" <<'TXT'
صلحلي — نسخة المعاينة (واجهة الفني)
====================================

التشغيل على ويندوز:
  دوس دبل كليك على RUN-Windows.bat
  (لازم يكون Java 8 أو أحدث متثبت على الجهاز)

التشغيل على لينكس أو ماك:
  java -jar sal7ly-provider.jar

المحتوى:
  sal7ly-provider.jar   البرنامج كامل، والخط جواه
  screens/              صورة لكل شاشة زي ما بتظهر بالظبط
  source/               كود الجافا كامل

ملاحظات:
  - كل الشاشات ببيانات تجريبية، مفيش أي اتصال بالسيرفر لسه.
  - الشاشات دي هي قسم «02 · Provider flow / مسار مقدم الخدمة» من ملف
    الفيجما بالكامل (23 إطار)، زايد شاشة الإشعارات اللي طلبتها،
    وشاشات التفاصيل اللي بتفتح من أزرار جوه القسم نفسه.
  - اختياراتك بتفضل معاك: الاسم، التخصصات، نطاق التغطية، المستندات،
    والعروض اللي بتبعتها بتظهر في «عروضي» على طول.
TXT

mkdir -p "$STAGE/source"
cp -r src "$STAGE/source/src"
cp -r assets "$STAGE/source/assets"
cp -r fonts "$STAGE/source/fonts"
cp build.sh build.bat run.sh run.bat preview.sh "$STAGE/source/" 2>/dev/null || true

( cd "$DIST" && zip -qr "$NAME-preview.zip" "$NAME" )
echo "package -> $DIST/$NAME-preview.zip"
du -h "$DIST/$NAME-preview.zip"
