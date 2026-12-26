# Amethyst Caves (Fabric, Minecraft 26.4)

Añade dos biomas subterráneos: **Cuevas de amatista** y **Cuevas desérticas**.

Cuevas desérticas (`amethystcaves:desert_caves`): solo bajo los desiertos, en todos ellos
(salvo donde haya deep dark). Roca árida (deepslate en Y negativa) con parches de arenisca antigua
estratificada, suelos de arena antigua (con pequeños parches de pizarra profunda árida en Y negativa), parches de estalactitas y
estalagmitas, y enredaderas espinosas colgando.

- Roca: bloque de amatista, calcita y amatista reforzada.
- Cristales en suelo, techo y paredes: amatista, cristal reforzado y cristal de hielo morado.
- Columnas de amatista reforzada rematadas con cristal reforzado.
- Receta: bloque de amatista + calcita = amatista reforzada.

Bloques extra (por ahora solo en creativo o con `/give`, no se generan en el mundo):
pizarra oscura, tronco y hojas de álamo temblón y cúmulo de redstone.

Requiere Fabric Loader 0.20.1+, Fabric API y Java 25. No usa TerraBlender.

## Compilar

Sube el contenido de esta carpeta a un repositorio. GitHub Actions compila, publica el jar
como artefacto y arranca un servidor de prueba. En local: `./gradlew build`.

## Probar en el juego

Usa un mundo nuevo (o chunks sin generar): `/locate biome amethystcaves:amethyst_caves`

## Notas

- El mod sobrescribe `minecraft:overworld/underground` (regla de materiales). Otro mod o datapack
  que sustituya ese archivo entrará en conflicto.
- Las menas pequeñas normales no se generan dentro del bioma.

Las cuevas desérticas parten de las Arid Caves de Cavernous Lite (Interstella Studios).
