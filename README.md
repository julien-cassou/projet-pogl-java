# Le Désert Interdit
_Présenté par Sofiane Bouaoune et Julien Cassou_

---

## I - Parties Traitées

Le projet implémente les étapes clés du sujet jusqu'aux mécaniques avancées :

- **8.1 Promenade sur un chameau.**  _Fait par Julien Cassou_
- **8.2 Y a du sable dans mon sandwich !** : 
  - Questions 1, 3 et 6. _Fait par Sofiane Bouaoune_
  - Questions 2, 4, 5 et 7. _Fait par Julien Cassou_
- **8.3 Un pastis s'il vous plaît** : 
  - Questions 1, 2 et 3. _Fait par Julien Cassou_
  - Questions 4, 5, 6 et 7. _Fait par Sofiane Bouaoune_
- **8.4 Envol de la machine fantastique.** _ Fait par Julien Cassou_
- **8.5 Le vrai Jeu** :
    - **Equipement** : Gestion des cartes bonus (Jetpack, Blaster, etc.) lors de l'exploration.  _ Fait par Sofiane et Julien_
    - **Tas de Carte** : Stockage des cartes dans deux decks distincts + gestion de leur défausse. _Fait par Julien Cassou_
    - **Rôle** :
      - Archéologue. _Fait par Julien Cassou_
      - Explorateur. _Fait par Julien Cassou_
      - Porteuse d'Eau. _Fait par Julien Cassou_

- **Ajout supplémentaire :** 
  - Création d'un **JPanel d'accueil** interactif permettant de configurer le nombre et le nom des joueurs manuellement avant de lancer la partie. _Fait par Julien Cassou_
  - Création / Ajout des assets du jeu, chargement statique via une classe ImageLoader. _Fait par Julien Cassou_
  - Génération des cases en aléatoire. _Fait par Julien Cassou_

---

## II - Choix d'Architectures

### 2.1 Le Pattern Modèle-Vue-Contrôleur (MVC)
Nous avons strictement respecté le patron de conception MVC pour découpler la logique métier de l'interface utilisateur.

* **Le Modèle (`Desert`, `Joueur`, `Case`, etc.) :** Il centralise les règles du jeu, l'état de la partie et gère les données (le plateau, les joueurs, la tempête). Il est totalement indépendant de la vue.
* **Les Vues (Package `view`) :** Elles s'occupent uniquement de l'affichage interactif (Swing). Grâce au patron Observer/Observable, les vues s'abonnent au modèle et se mettent à jour automatiquement lorsque l'état du jeu change (ex: niveau de sable, position des joueurs).
* **Le Contrôleur (`Controleur`) :** Il agit comme l'intermédiaire exclusif. Il intercepte les actions des joueurs sur les vues (clics, boutons), vérifie la validité des actions (ex: nombre d'actions restantes) et ordonne les modifications au modèle.

Cette séparation stricte évite un fort couplage, rendant le code plus facile à tester et à faire évoluer.

### 2.2 Conception de la hiérarchie des `Case`
La représentation du terrain a été un point central de notre conception.

* **Héritage plutôt qu'énumération :** Plutôt que d'utiliser un attribut de type (enum) pour différencier les cases, nous avons opté pour l'héritage. Une classe mère `Case` regroupe le comportement commun (gestion du sable, position, état d'exploration).
* **Polymorphisme :** Les cases spéciales (ex: `CaseOasis`, `CaseTunnel`) héritent de `Case` et redéfinissent la méthode `effetExploration()`. Cela permet au Modèle (`Desert`) de stocker toutes les cases dans une matrice uniforme (`Case[][]`) et de déclencher les effets spécifiques de manière polymorphique, sans avoir recours à de multiples instructions conditionnelles (`if`/`instanceof`).
* **Classe `Case` concrète :** Bien que la classe mère serve de base pour les cases spéciales, nous avons choisi de ne pas la rendre abstraite. En effet, de nombreuses zones du désert sont des "cases normales" sans effet d'exploration particulier. Pouvoir l'instancier directement simplifie la génération du plateau.

### 2.3 Mobilité des Objets `Case`
Une problématique majeure rencontrée concernait la mécanique de la tempête (méthode `souffler()`).

* Initialement, déplacer la tempête impliquait d'échanger le contenu des cases (le sable, l'état). Cependant, cette approche posait problème pour déplacer l'identité même de la case (son type, ex: déplacer une `CaseOasis`).
* **Solution retenue :** Nous avons rendu les coordonnées (`x`, `y`) des objets `Case` modifiables. Ainsi, lors du souffle de la tempête, le Modèle échange directement les références des objets `Case` dans la matrice `Case[][]` du désert et met à jour leurs attributs de coordonnées. Cette approche respecte l'intégrité de chaque case spéciale.

### 2.4 Modularité des Vues
Plutôt que de construire une interface monolithique ("classe poubelle"), nous avons divisé la responsabilité de l'affichage.

* **Délégation de l'affichage :** Une classe mère `Vue` orchestre l'ensemble de la fenêtre, mais elle délègue l'affichage de composants spécifiques à des classes dédiées (ex: `VueDesert` pour la grille, `VueCommande` pour les boutons d'action, `VueEquipement` pour l'inventaire).
* **Bénéfice :** Cette modularité augmente considérablement la cohésion de chaque classe de vue, facilitant le débogage et permettant à chaque développeur de travailler sur une partie de l'interface indépendamment...

### 2.5 Pattern de dispatch via la hiérarchie Equipement

La gestion des équipements repose sur une hiérarchie de classes. La classe abstraite `Equipement` définit plusieurs méthodes d'utilisation avec un comportement par défaut. Chaque équipement (Blaster, Jetpack, etc.) redéfinit uniquement la méthode qui lui correspond.

Ce choix permet d’éviter l’utilisation de tests de type (`instanceof`) et de laisser le polymorphisme gérer automatiquement le bon comportement selon l’équipement utilisé.
c'est la liaison dynamique qui route l'appel vers la bonne implémentation.

### 2.6 — Chargement centralisé des Images

Les ressources graphiques (tuiles, pions, icônes) sont chargées une unique fois au démarrage dans une classe dédiée dont les instances sont stockées en attributs static. Ce choix évite de recharger les images depuis le disque à chaque appel paintComponent(), ce qui aurait un coût significatif sur les performances de rendu. Toutes les classes de vue accèdent aux mêmes objets image partagés.

### 2.7 — Classe Joueur abstraite et spécialisation par héritage

La classe `Joueur` est abstraite et regroupe les comportements communs à tous les joueurs, comme la position, la gestion de l’eau ou l’inventaire. Les différents rôles héritent ensuite de cette classe et redéfinissent uniquement leurs comportements spécifiques.

Par exemple :
- l’Archéologue enlève plus de sable
- l’Explorateur peut agir en diagonale
- la Porteuse d’eau peut donner de l’eau à distance

Cette approche évite d’avoir de nombreuses conditions dans le code et facilite l’ajout de nouveaux rôles.



### 2.8 — Modélisation du Deck de cartes

Le système de cartes repose sur deux classes principales : `Card` et `Deck`. La classe `Card` représente une carte avec ses caractéristiques, tandis que `Deck` gère la pioche et la défausse.

Lorsque la pioche est vide, la défausse est automatiquement recyclée. Deux types de decks existent dans le jeu : le deck tempête et le deck équipements, chacun étant initialisé dans une méthode spécifique.

### 2.9 — Le Pattern Observer/Observable

Le modèle utilise le pattern Observer afin de synchroniser les vues avec les données du jeu. La classe `Desert` agit comme observable et notifie les vues lorsqu’un changement intervient.

Les vues implémentent l’interface `Observer` et se mettent à jour automatiquement. Cela permet de réduire le couplage entre les composants et d’améliorer la modularité de l’architecture.

### 2.10 — Gestion de l'état du tour dans le Contrôleur

Le contrôleur gère l’ordre des joueurs ainsi que le nombre d’actions disponibles. Chaque action passe par le contrôleur afin de vérifier sa validité.

Lorsque les actions sont épuisées, le contrôleur déclenche la phase de tempête puis passe au joueur suivant. Cette approche permet de centraliser toute la logique de jeu dans une seule classe.



### 2.11 — Mécanisme de triangulation des pièces via CaseIndice

La position des pièces du vaisseau est déterminée grâce aux `CaseIndice`. Chaque pièce possède deux indices : un pour la ligne et un pour la colonne.

Lorsque les deux indices sont révélés, leurs coordonnées sont croisées afin de déterminer la position exacte de la pièce. Ce système permet de reproduire fidèlement la mécanique du jeu.

---

## III - Problèmes rencontrés / Fix potentiels

- **Layout Management** : Problèmes de superposition où le désert se faisait "écraser" graphiquement par les autres composants. Fixé par une gestion rigoureuse des `LayoutManagers` et l'utilisation de `setPreferredSize`.
- **Portabilité OS (Windows vs Mac)** : L'utilisation de valeurs fixes en pixels brisait l'affichage d'une machine à l'autre (problèmes de résolution et de densité de pixels). Fixé en rendant les dimensions variables, calculées dynamiquement selon la taille de la fenêtre (`getWidth()` / `getHeight()`).
- **Mouvement de la Tempête** : Initialement, la méthode `souffler` déplaçait le contenu des cases, ce qui rendait la gestion des types de cases complexe lors du rendu. Fixé en rendant les coordonnées des cases modifiables : on déplace désormais l'objet `Case` lui-même dans la matrice.
- **Performances** : Lenteurs au chargement des assets lors des rafraîchissements de vue. Fixé via une classe de chargement statique faisant office de cache.
- **Structure MVC** : Reprise complète de la structure à l'étape 8.2 car le Modèle était trop dépendant de la Vue.
- **Évolution du Modèle de données** : Le passage de `enum` à l'héritage pour les cases a été nécessaire pour implémenter les comportements spécifiques de l'étape 8.3 et 8.4.

---

## IV - Code Empruntés

### Traitement des données (via Gemini)
Utilisé dans la méthode `afficherDialogueDon(...)` de `VueEquipement` pour transformer la liste des joueurs en tableau de chaînes de caractères :
```java
String[] nomsJoueurs = joueursPresents.stream()
                .map(Joueur::getNom)
                .toArray(String[]::new);
```

### Design de l'interface (via Gemini)
Utilisé dans le constructeur de VueEquipement pour créer des séparations visuelles précises avec des bordures personnalisées :
```java
this.setBorder(new MatteBorder(2, 0, 2,  0, new Color(91, 36, 27)));
```
### Gestion dynamique de l'interface (via aide extérieure)
Utilisé dans `VueCommande` pour créer le bouton lié au tunnel et le masquer par défaut tant qu’il n’est pas utilisable.
```java
this.boutonTunnel = new JButton("Prendre tunnel");
this.boutonTunnel.addActionListener(e -> ctrl.ordonnerTunnel());
this.boutonTunnel.setVisible(false);
```



## V - Lancement du projet

Pour lancer le projet :

1. Ouvrir le dossier du projet dans **IntelliJ IDEA**.
2. Vérifier que le dossier `src` est bien marqué comme **Sources Root**.
3. Lancer la classe principale `Main.java`.
4. Une fenêtre d’accueil s’ouvre :
  - entrer les noms des joueurs ;
  - ajouter le nombre de joueurs souhaité ;
  - cliquer sur **Lancer** pour démarrer la partie.
5. Une fois la partie commencée, le joueur courant peut effectuer ses actions via l’interface graphique, puis terminer son tour avec le bouton prévu à cet effet.

> Remarque : le projet a été conçu pour être exécuté directement depuis IntelliJ, avec les ressources graphiques présentes dans l’arborescence du projet.


## VI - Conclusion

Ce projet nous a permis de construire une version informatique jouable du **Désert Interdit**, 
en reprenant les principales mécaniques du sujet : déplacement, gestion du sable, exploration, eau, tempête, découverte des pièces, conditions de victoire et de défaite, 
ainsi qu’une partie des équipements et des rôles spéciaux.

Nous avons essayé d’organiser le code de manière claire, en suivant une architecture **MVC**, afin de séparer la logique du jeu, l’affichage et les interactions utilisateur. 
Ce choix nous a permis d’obtenir une base plus lisible, plus modulaire et plus simple à faire évoluer.

Même si certains aspects du vrai jeu restent partiellement simplifiés ou inachevés, le projet aboutit à une version cohérente, fonctionnelle et extensible. 
Il nous a aussi permis de mettre en pratique plusieurs notions importantes du cours, notamment la conception objet, l’héritage, la spécialisation des comportements, l’organisation en packages, ainsi que la communication entre modèle, vue et contrôleur.

Dans l’ensemble, ce projet nous a permis d’aller bien plus loin qu’un simple exercice technique : il nous a obligés à réfléchir à la structure globale d’une application, 
à la répartition des responsabilités entre classes, et à la manière de faire évoluer progressivement un programme complexe.