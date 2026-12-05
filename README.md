# Documentation pour l'appli Marchand

# Stack technique

## Back

### API REST en Spring Boot pour marchand en Spring Boot

### Mise en place du docker file et exposition sur le port 9003

 - `docker run -p 9004:9003 donjon-api-doc:latest` pour lancer l'image

## Front

### Vue.JS

### Conventions CSS (BEM)

Le front suit la méthodologie **BEM** (Bloc, Élément, Modificateur) : Comme le prof l'a demandé

- **Bloc** = le nom du composant en kebab-case : `objet-card`, `panier-modal`, `catalogue`…
- **Élément** = une partie du bloc, après `__` : `objet-card__titre`, `objet-card__prix`.
- **Modificateur** = une variante ou un état, après `--` : `objet-card__stock--epuise`, `commandes__statut--livree`.

Les templates ne contiennent que des classes BEM. Le style est écrit dans le `<style scoped>` de chaque composant, avec `@apply` sur les classes Tailwind et DaisyUI :

```css
.objet-card__stock { @apply badge badge-sm gap-1; }
.objet-card__stock--epuise { @apply badge-error; }
```





