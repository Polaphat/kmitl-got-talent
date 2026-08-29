#!/bin/bash
# คอมไพล์แล้วรัน Ladkrabang's Got Talent
cd "$(dirname "$0")"

if command -v javac >/dev/null 2>&1; then
    echo "กำลังคอมไพล์..."
    rm -rf out
    mkdir -p out
    javac -encoding UTF-8 -d out $(find src -name "*.java") || exit 1
    echo "คอมไพล์เสร็จ"
elif [ -d out ]; then
    echo "ไม่พบ javac — ใช้คลาสที่คอมไพล์ไว้แล้วในโฟลเดอร์ out/"
else
    echo "ไม่พบ javac และไม่มีโฟลเดอร์ out/ กรุณาติดตั้ง JDK ก่อน"
    exit 1
fi

java -Dfile.encoding=UTF-8 -cp out Main seed_data.json
