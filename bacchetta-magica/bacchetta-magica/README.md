# Bacchetta Magica (Fabric 1.20.1)

## Come ottenere il jar con GitHub
1. Crea un nuovo repository su github.com (anche privato).
2. Carica TUTTO il contenuto di questa cartella (compresa la cartella `.github`).
3. Vai nella scheda **Actions**: la build parte da sola (oppure "Compila mod" → "Run workflow").
4. Quando è verde, apri la build e scarica **bacchetta-magica-jar** in fondo alla pagina.
5. Estrai lo zip e metti il `.jar` nella cartella `mods` insieme a **Fabric API** (versione 1.20.1).

## Come si usa
- Ricetta: pepita d'oro, bastone, frammento di ametista in diagonale.
- Click destro: lancia l'incantesimo. Shift + click destro: cambia incantesimo.

## Modificare il modello
Il modello 3D è in `src/main/resources/assets/bacchetta/models/item/wand.json`
e si apre con Blockbench. Se in mano la bacchetta risulta inclinata al contrario,
cambia `"angle": -45` in `"angle": 45`.
