# 🏜️ Le Désert Interdit - Version Java

Une adaptation logicielle du célèbre jeu de plateau coopératif "Le Désert Interdit", développée en Java avec l'interface graphique Swing. Ce projet met en œuvre des mécaniques de jeu complexes tout en respectant une architecture logicielle rigoureuse.

---

## 📝 À Propos du Projet

Dans ce jeu de survie coopératif, les joueurs incarnent des aventuriers dont l'hélicoptère s'est crashé dans un désert aride. L'objectif est de retrouver les pièces d'une machine volante légendaire enfouies sous les dunes avant de mourir de soif ou d'être ensevelis par la tempête de sable.

Ce projet a été réalisé pour mettre en pratique des concepts avancés de Programmation Orientée Objet (POO), de design patterns et de gestion d'interface graphique.

---

## ⚙️ Fonctionnalités Implémentées

Le jeu intègre la majorité des mécaniques originales, des bases jusqu'aux règles avancées :

* **Mécaniques de base :** Déplacement, gestion du niveau de sable, consommation d'eau et effets de la tempête.
* **Menu interactif :** Configuration du nombre et du nom des joueurs avant le lancement de la partie.
* **Génération procédurale :** Disposition aléatoire des cases du désert à chaque nouvelle partie.
* **Système de rôles :** Archéologue (déblaie plus vite), Explorateur (déplacement en diagonale) et Porteuse d'Eau (partage l'eau à distance).
* **Équipements et Decks :** Utilisation de cartes bonus (Jetpack, Blaster) gérées via un système de pioche et de défausse.
* **Triangulation du vaisseau :** Mécanique fidèle au jeu original permettant de croiser les coordonnées (Ligne/Colonne) pour localiser les pièces.

---

## 🏗️ Architecture et Choix Techniques

Le code a été pensé pour être modulaire, extensible et performant, en s'appuyant sur des standards de l'industrie :

| Concept | Implémentation dans le projet |
| :--- | :--- |
| **Pattern MVC** | Séparation stricte entre la logique métier (`Modèle`), l'affichage (`Vue`) et la gestion des actions (`Contrôleur`). |
| **Observer/Observable** | Synchronisation automatique des vues lorsque le modèle (ex: niveau de sable, positions) est mis à jour. |
| **Polymorphisme** | Utilisation d'une classe mère `Case` et redéfinition de l'exploration pour les `CaseOasis`, `CaseTunnel`, etc., évitant les tests `instanceof`. |
| **Liaison Dynamique** | Gestion des équipements via une classe abstraite : l'action est routée automatiquement vers la bonne implémentation (Blaster, Jetpack). |
| **Moteur de Rendu** | Chargement centralisé et statique des assets graphiques (`ImageLoader`) pour optimiser les appels `paintComponent()`. |
| **Modularité UI** | Division de l'interface en sous-composants indépendants (`VueDesert`, `VueCommande`, `VueEquipement`). |

---

## 💡 Résolution de Problèmes

Lors du développement, plusieurs défis techniques ont été surmontés :

* **Mouvement de la Tempête :** Au lieu d'échanger les attributs des cases (ce qui causait des pertes de type), le modèle modifie dynamiquement les coordonnées `(x, y)` des objets `Case` directement dans la matrice, préservant ainsi leur intégrité.
* **Portabilité OS :** Les problèmes de résolution graphique entre Windows et Mac ont été corrigés en utilisant des dimensions calculées dynamiquement (`getWidth()` / `getHeight()`) plutôt que des valeurs fixes en pixels.
* **Gestion des Layouts :** Superposition des composants Swing résolue via une gestion fine des `LayoutManagers` et l'utilisation de `setPreferredSize`.

---

## 🚀 Lancement du Projet

Le projet a été configuré pour être exécuté facilement depuis un IDE.

1. Clonez le dépôt et ouvrez le dossier dans **IntelliJ IDEA** (recommandé).
2. Assurez-vous que le dossier `src` est bien marqué comme **Sources Root**.
3. Lancez l'exécution depuis la classe principale : `Main.java`.
4. Dans le menu d'accueil : saisissez les noms, choisissez le nombre de joueurs et cliquez sur **Lancer**.
5. Jouez vos actions via l'interface et passez votre tour une fois vos points d'action épuisés !

---

## 👥 Auteurs

* **Sofiane Bouaoune** - *Logique métier, Équipements, Vues interactives*
* **Julien Cassou** - *Architecture, Rôles, Génération du désert, Assets graphiques*
