# 06/02
- Découpage du projet en plusieurs tâches
- Mise en place de la stratégie de génération de maze à adopter
- Création du gantt
- Assignation des premières tâches

# 13/02
- Ajout du renderer à partir du format de maze en Json
- Ajout du parser Json
- Ajout d'un fichier pour tester la visualitiond d'un labyrinthe donné

# 20/02
- Correction du renderer suite à une discussion d'équipe
- Merge général pour mettre nos travaux en commun

# 06/03
- Logique de l'API (requêtes, création server + fallback en localhost)
- Server endpoints :
  - Health (état du server)
  - Maze (Génération d'un maze Json)

# 13/03
- Absent due to sickness

# 20/03
- Création de la partie gérant le moteur de jeu.
- Ajout de :
  - gameEngine (moteur de jeu)
  - gameState (gestion des états de jeu)
  - Entity (classe abstraite pour les entités)
  - Pacman (entité jouable)
  - Ghost (entités adverse)
  - Launcher (main pour tester les déplacements du pacman et collisions)
 
# 27/03 
- Ajout d'éléments de jeux et affichages graphiques :
    - Affichage du Pacman
    - Déplacement du Pacman
    - Reset de la position quand contact avec ghost
    - Ajout de logique de power-up quand le gros pellet est mangé
    - Affichage des ghosts
    - Reset de la position des ghosts quand Pacman les mange
    - Ajout des pellets + affichage
    - Ajout de "l'IA" random pour les ghosts

