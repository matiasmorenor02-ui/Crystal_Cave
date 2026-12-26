#!/usr/bin/env bash
# Arranca un servidor, busca el bioma y falla si algo no carga.
set -uo pipefail
mkdir -p run
echo "eula=true" > run/eula.txt
rm -f server.in server.log exceptions.log
mkfifo server.in
SMOKE_DEBUG=1 ./gradlew runServer --console=plain < server.in > server.log 2>&1 &
pid=$!
exec 3> server.in

for _ in $(seq 1 600); do
  grep -q 'Done (' server.log && break
  grep -q 'Exception generating new chunk' server.log && { sleep 5; break; }
  kill -0 "$pid" 2>/dev/null || break
  sleep 1
done

if grep -q 'Done (' server.log; then
  echo "locate biome amethystcaves:amethyst_caves" >&3
  sleep 60
  echo "locate biome amethystcaves:desert_caves" >&3
  sleep 60
  echo "stop" >&3
  sleep 30
fi
kill "$pid" 2>/dev/null
exec 3>&-
rm -f server.in
cat server.log

if grep -q 'Exception generating new chunk' server.log; then
  echo "=== causa: primeras excepciones antes del fallo ==="
  grep -a -E "java/lang/(IllegalState|IllegalArgument|NullPointer|ClassCast|ArrayIndexOutOfBounds|IndexOutOfBounds|UnsupportedOperation|StackOverflow|AbstractMethod)|ConcurrentModification|amethystcaves" exceptions.log \
    | sed -E 's/^\[[^]]*\]\[[^]]*\]\[[^]]*\] *//; s/0x[0-9a-f]+//g' | awk '!visto[$0]++' | head -60
  echo "::error::El servidor falló al generar chunks (ver la causa arriba)"; exit 1
fi

if grep -Eq '(ERROR|Parsing error|Couldn.t (parse|load)).*amethystcaves' server.log; then
  echo "::error::Hay datos del mod que no cargan"; exit 1
fi
grep -q 'nearest amethystcaves:amethyst_caves' server.log || { echo "::error::No se encontró el bioma"; exit 1; }
grep -q 'nearest amethystcaves:desert_caves' server.log || { echo "::error::No se encontraron las cuevas desérticas"; exit 1; }
echo "OK: el bioma existe y se puede localizar"
