# Želatinasta pošast

Neobvezna kolokvijska naloga pri predmetu Razvoj računalniških iger (FERI).

**Avtor:** Nikita Lytvynenko

Majhna igra v libGDX, ki združuje dva primera iz okolja Processing:

- [Soft Body](https://github.com/processing/processing-examples/blob/main/Topics/Simulate/SoftBody/SoftBody.pde) (Ira Greenberg): mehko telo, ki sledi miški,
- [Bouncy Bubbles](https://processing.org/examples/bouncybubbles.html) (po kodi Keitha Petersa): mehurčki, ki padajo in se odbijajo.

Utemeljitev teme in scenariji uporabe so v datoteki [UTEMELJITEV.md](UTEMELJITEV.md).

![Igra](screenshots/igra.png)

## Zagon

Potrebuješ JDK 21.

```bash
./gradlew lwjgl3:run
```

V Windows: `gradlew.bat lwjgl3:run`.

## Navodila

| Tipka | Kaj naredi |
|---|---|
| miška | vodi pošast |
| D | pokaže vozlišča krivulje in središče |
| klik ali R | nova igra po koncu |
| Esc | izhod |

Na voljo imaš 60 sekund. Moder mehurček prinese 1 točko in pošast zraste, rdeč vzame 3 točke in pošast se zmanjša. Najboljši rezultat se shrani.

## Kako deluje

### Mehko telo (`SoftBody.java`)

1. **Vzmet.** Pospešek središča je sorazmeren z razdaljo do miške, hitrost pa se vsak korak zmanjša (dušenje). Zato pošast cilj malo preleti in zaniha.
2. **Vozlišča.** Pet točk na krogu okoli središča niha s sinusom, vsaka s svojo frekvenco. Hitreje kot se pošast giblje, večji je odmik.
3. **Krivulja.** Skozi vozlišča gre zaprta kardinalna (Hermitova) krivulja. Napetost krivulje je odvisna od hitrosti.
4. **Izris.** Lik je sestavljen iz trikotnikov od središča do roba (`ShapeRenderer`).

![Vozlišča krivulje](screenshots/vozlisca.png)

### Mehurčki (`Bubble.java`)

Gravitacija, odboj od sten z izgubo energije in trk med mehurčki, ki deluje kot vzmet: bolj kot se prekrivata, močneje se odrineta.

## Razlike od originala

- libGDX nima funkcij `curveVertex()` in `curveTightness()`, zato je krivulja izračunana v metodi `buildOutline()`.
- Original teče pri 30 korakih na sekundo, igra pa s fiksnim korakom pri 60. Vzmet je močnejša, da je pošast bolj odzivna.
- Napetost krivulje je nižja kot v originalu (tam je pošast v mirovanju petkotnik) in omejena navzdol.
- Dodani so rahlo nihanje v mirovanju, oči, hranjenje, točke in časovna omejitev.
- V libGDX os y kaže navzgor, zato je gravitacija negativna.

## Težave pri prenosu

- **Krivulja.** V libGDX ni pripravljene funkcije, kot je `curveVertex()`, zato je bilo treba tangente in Hermitove bazne funkcije izračunati v kodi.
- **Hitrost simulacije.** Konstante originala veljajo za 30 korakov na sekundo. Pri 60 korakih jih je bilo treba preračunati, sicer je gibanje drugačno.
- **Oblika v mirovanju.** Z originalno formulo za napetost je mirujoča pošast petkotnik z ravnimi stranicami, zato je napetost znižana.
- **Koordinate.** V Processingu os y kaže navzdol, v libGDX navzgor, miško pa je treba z `unproject()` pretvoriti v koordinate sveta.

## Posnetek zaslona ob koncu igre

![Konec igre](screenshots/konec.png)

## Viri

- Ira Greenberg: [Soft Body](https://github.com/processing/processing-examples/blob/main/Topics/Simulate/SoftBody/SoftBody.pde)
- Keith Peters: [Bouncy Bubbles](https://processing.org/examples/bouncybubbles.html)
- [Processing – curveTightness()](https://processing.org/reference/curveTightness_.html)
- [libGDX – ShapeRenderer](https://libgdx.com/wiki/graphics/opengl-utils/rendering-shapes)

## Uporaba umetne inteligence

Kodo in dokumentacijo sem pripravil s pomočjo orodja Claude Code.
