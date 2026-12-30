# Utemeljitev teme

**Tema:** Processing – Soft Body in Bouncy Bubbles v libGDX.

## Zakaj ta tema

V igrah pogosto srečamo predmete, ki niso togi: sluz, žele, balone, mehurčke. Namesto vnaprej narisane animacije lahko njihovo obliko izračunamo sproti. Primer Soft Body pokaže, kako to dosežemo z zelo malo kode: z vzmetjo, sinusnim nihanjem in gladko krivuljo. Celoten fizikalni pogon (npr. Box2D) za to ni potreben.

Pri prenosu v libGDX je treba rešiti tudi nalogo, ki je v Processingu že rešena: risanje gladke zaprte krivulje in njeno polnjenje.

Primer Soft Body je kratek, zato sem mu dodal še Bouncy Bubbles, ki poskrbi za hrano in trke.

## Scenariji uporabe

1. **Sluzasti sovražniki** v ploščadni igri, ki se ob premikanju raztegujejo.
2. **Glavni lik** v igri požiranja (podobno kot Agar.io), ki raste z vsakim zalogajem.
3. **Živi kazalec ali maskota** v meniju, ki sledi miški.
4. **Vodne kaplje ali lava** v okolju igre.
5. **Gumbi in elementi vmesnika**, ki ob dotiku želatinasto zanihajo.
6. **Mehurčki** kot predmeti za zbiranje v podvodnem nivoju.
7. **Izobraževalna aplikacija** za prikaz vzmeti, dušenja in krivulj.
8. **Navidezni ljubljenček** na telefonu, ki se odziva na prst.
