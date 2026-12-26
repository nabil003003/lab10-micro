# TP 10 — Client REST Android Retrofit (XML & JSON)

Application Android Java qui consomme le service REST `banque/comptes` avec Retrofit, en JSON ou en XML.

<img src="docs/screenshots/01-comptes-json.png" alt="Liste des comptes chargée en JSON" width="300">

Au lancement, la liste des comptes est chargée en **JSON** (`GsonConverterFactory`). Chaque compte peut être modifié ou supprimé, et le bouton flottant permet d'en ajouter un.

<img src="docs/screenshots/02-comptes-xml.png" alt="Liste des comptes chargée en XML" width="300">

Le bouton **XML** recharge les mêmes comptes au format XML (`SimpleXmlConverterFactory`).

> Backend REST attendu sur `http://10.0.2.2:8082/` (le port 8082 du PC, vu depuis l'émulateur).
