# Documentation pour l'appli Marchand

## But du projet

Donjon du Marchand est une application complète :

- une API Spring Boot exposant un CRUD complet sur le catalogue d'objets, et un CRUD simplifié sur les commandes ;
- un front séparé qui consomme cette API.

### Connexion Aventurier 
![img.png](img.png)

### Catalogue
![img_1.png](img_1.png)

### Espace Marchand
![img_2.png](img_2.png)

### Et son suivi de commande :
![img_3.png](img_3.png)

# Stack technique

## Back

### API REST Spring Boot pour le marchand

- Spring Boot 4, Java 25, base H2 en mémoire
- Authentification HTTP Basic, deux rôles : `MARCHAND` et `AVENTURIER`

### Lancer l'API

Les identifiants sont lus dans des variables d'environnement. Sans les mots de passe, l'application ne démarre pas.

- `MARCHAND_PASSWORD` : **obligatoire**
- `AVENTURIER_PASSWORD` : **obligatoire**
- `MARCHAND_USERNAME` : facultatif, `dragan` par défaut
- `AVENTURIER_USERNAME` : facultatif, `aventurier` par défaut

Le fichier `.env.exemple` liste ces variables. Spring ne lit pas le `.env` tout seul : il faut les définir dans la configuration de lancement IntelliJ ou dans le terminal.

```bash
cd donjon.marchand.api
MARCHAND_PASSWORD=... AVENTURIER_PASSWORD=... ./mvnw spring-boot:run
```

- L'API écoute sur le port **9003**.
- Swagger UI : http://localhost:9003/swagger-ui.html (bouton « Authorize » pour se connecter).
- La base H2 est en mémoire.

### Tests

```bash
MARCHAND_PASSWORD=... AVENTURIER_PASSWORD=... ./mvnw test
```

### Mise en place du docker file et exposition sur le port 9003

L'image copie le jar déjà construit : il faut le générer avant.

```bash
cd donjon.marchand.api
./mvnw package -DskipTests
docker build -t donjon-api-doc .
docker run -p 9004:9003 -e MARCHAND_PASSWORD=... -e AVENTURIER_PASSWORD=... donjon-api-doc:latest
```

L'API est alors accessible sur le port 9004 de la machine.

### Rôles et droits

- **Marchand** : consulte le catalogue, crée, modifie et supprime les objets, voit toutes les commandes, les valide, les livre ou les annule.
- **Aventurier** : consulte le catalogue, passe des commandes et voit uniquement les siennes. Il ne peut rien modifier.

### Routes de l'API

Marchand et aventurier :

- `GET /api/utilisateur` : nom et rôles de l'utilisateur connecté
- `GET /api/objets` : catalogue
- `GET /api/objets/{id}` : détail d'un objet

Marchand uniquement :

- `POST /api/objets` : créer un objet
- `PUT /api/objets/{id}` : modifier un objet
- `DELETE /api/objets/{id}` : supprimer un objet (409 s'il est déjà dans une commande)
- `GET /api/commandes?statut=...` : toutes les commandes, filtre par statut optionnel
- `GET /api/commandes/{id}` : détail d'une commande
- `PUT /api/commandes/{id}/statut?nouveauStatut=...` : valider ou livrer
- `PUT /api/commandes/{id}/annulation` : annuler et remettre le stock

Aventurier uniquement :

- `POST /api/commandes` : passer une commande
- `GET /api/commandes/mes-commandes` : ses propres commandes

### Cycle de vie d'une commande

- Une commande passe de `EN_ATTENTE` à `VALIDEE`, puis à `LIVREE`. Elle peut passer à `ANNULEE` tant qu'elle n'est pas livrée.
- À la création, le stock des objets est décrémenté. Un stock insuffisant renvoie **409**.
- L'annulation remet les objets en stock. Une commande **livrée ne peut plus être annulée** (409).
- Le nom de l'aventurier est pris sur l'utilisateur connecté, jamais dans le JSON envoyé.

## Front

### Vue.JS

- Vue 3, TypeScript, Pinia, Vue Router, Vite, Tailwind CSS 4 et DaisyUI 5
- Node `^22.18.0` ou `>=24.12.0`

### Lancer le front

```bash
cd front/donjon-front
npm install
npm run dev
```

Vite redirige les appels `/api` vers l'API sur `http://localhost:9003` : l'API doit être lancée en même temps.

### Conventions CSS (BEM)

Comme demandé, le front suit la méthodologie **BEM** (Bloc, Élément, Modificateur) :

- **Bloc** = le nom du composant en kebab-case : `objet-card`, `panier-modal`, `catalogue`…
- **Élément** = une partie du bloc, après `__` : `objet-card__titre`, `objet-card__prix`.
- **Modificateur** = une variante ou un état, après `--` : `objet-card__stock--epuise`, `commandes__statut--livree`.

Les templates ne contiennent que des classes BEM. Le style est écrit dans le `<style scoped>` de chaque composant, avec `@apply` sur les classes Tailwind et DaisyUI :

```css
.objet-card__stock { @apply badge badge-sm gap-1; }
.objet-card__stock--epuise { @apply badge-error; }
```
