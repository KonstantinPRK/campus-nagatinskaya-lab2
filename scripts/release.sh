#!/bin/sh
# Проверить исходный код и собрать поставку навигатора.
set -eu
cd "$(dirname "$0")/.."
mkdir -p out
workdir=$(mktemp -d out/.release-XXXXXXXX)
trap 'rm -rf "$workdir"' EXIT
mkdir -p "$workdir/app" "$workdir/tests"

find src -type f -name '*.java' ! -name '*Test.java' | LC_ALL=C sort > "$workdir/app-sources"
javac --release 20 -encoding UTF-8 -d "$workdir/app" @"$workdir/app-sources"
find src tests -type f \( -name '*Test.java' -o -name 'Lab4Checks.java' \) | LC_ALL=C sort > "$workdir/test-sources"
javac --release 20 -encoding UTF-8 -cp "$workdir/app" -d "$workdir/tests" @"$workdir/test-sources"
classpath="$workdir/app:$workdir/tests"
java -cp "$classpath" ru.synergy.campus.RouteFinderTest
java -cp "$classpath" ru.synergy.campus.RouteControllerTest
java -cp "$classpath" Lab4Checks "$workdir/cases.json"
java -cp "$classpath" ru.synergy.campus.RouteConsoleTest

artifact=campus-navigator-0.3.0.jar
jar --create --file "$workdir/$artifact" --date=2026-12-07T00:00:00Z \
    --main-class ru.synergy.campus.Main -C "$workdir/app" .
printf '3\n1\n\n3\n1\n2\nq\n' | java -jar "$workdir/$artifact" > "$workdir/demo.txt"
for expected in 'Код: OK' '1. Столовая' '2. Холл 1 этажа' '3. Вход' 'ROUTE_NOT_FOUND'; do
    grep -Fq "$expected" "$workdir/demo.txt"
done
java -jar "$workdir/$artifact" --demo > "$workdir/legacy.txt"
grep -Fq POINT_NOT_FOUND "$workdir/legacy.txt"
mv "$workdir/$artifact" "out/$artifact"
mv "$workdir/cases.json" out/cases.json
echo "Готово: out/$artifact, out/cases.json"
