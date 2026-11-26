#!/usr/bin/env bash
# Ganti placeholder "ifs18000" dengan username Anda. Contoh: ./rename.sh ifs18005
set -e
OLD=ifs18000
NEW="$1"
[ -z "$NEW" ] && { echo "Pemakaian: ./rename.sh <username>   (contoh: ./rename.sh ifs18005)"; exit 1; }
grep -rl "$OLD" --exclude-dir=.git --exclude=rename.sh . | xargs sed -i "s/$OLD/$NEW/g"
mv "src/main/java/org/delcom/${OLD}springbootcashflow" "src/main/java/org/delcom/${NEW}springbootcashflow"
mv "src/test/java/org/delcom/${OLD}springbootcashflow" "src/test/java/org/delcom/${NEW}springbootcashflow"
echo "Selesai. Ganti juga nama folder proyek menjadi ${NEW}-p6-pbo2026-springboot-cashflow"
