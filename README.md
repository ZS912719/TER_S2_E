# Hybrid Pathfinding Agent | BDI & Reinforcement Learning

How should Pac-Man choose a route when a ghost blocks the shortest path to a pellet? This Java project combines **Belief–Desire–Intention (BDI)** reasoning with **tabular Q-learning**. On each move, the Tactical agent selects a goal, then uses learned action values to choose a direction in the maze.

## How the Tactical agent works

### Perception and pathfinding

[BeliefBase](src/main/java/com/pacman/engine/ai/pacman/beliefs/BeliefBase.java) uses breadth-first search on the maze graph to locate ghosts and find routes to pellets. It summarizes what Pac-Man can see and where it can move in a compact [QState](src/main/java/com/pacman/engine/ai/pacman/qlearning/QState.java).

### BDI goal selection

[TacticalAI](src/main/java/com/pacman/engine/ai/pacman/TacticalAI.java) uses those beliefs to choose among three desires. The selected goal becomes the agent’s current intention. The rules below apply in priority order.

| Situation | Goal | Behavior |
| --- | --- | --- |
| A power-up is active | Revenge | Chase vulnerable ghosts. |
| A ghost is close or the escape cooldown is active | Survival | Move away from danger. |
| Otherwise | Greed | Collect pellets. |

After a ghost leaves the danger zone, Pac-Man keeps fleeing for up to 15 more decisions. This helps prevent repeated switches between escaping and collecting pellets at the same junction.

### Reinforcement learning

The [Q-table](src/main/java/com/pacman/engine/ai/pacman/qlearning/QTable.java) stores a value for each **goal, state and direction**. Moving toward a ghost can therefore have different values under Revenge and Survival.

- **Training** uses an epsilon-greedy [policy](src/main/java/com/pacman/engine/ai/pacman/qlearning/QPolicy.java) to explore legal moves. On the next step, the previous goal determines the reward for the move. Q-learning updates its value using that reward and the best estimated future value.
- **Normal play** loads the included `qtable_memory.dat` from the working directory. The agent disables exploration and learning, and discourages immediate reversals unless a ghost is close or Pac-Man is cornered.

## Other features

- **Ghost coordination** — SWARM ghosts share information and coordinate roles. SOCIAL ghosts exchange signals through a shared board.
- **Custom games and replays** — Choose the Pac-Man controller and each ghost’s AI, then review recorded matches in the replay menu.
- **Cloud deployment** — The [feature/web branch](https://github.com/ZS912719/hybrid-pathfinding-agent/tree/feature/web) contains the Docker and Render configuration.

## Run the demo

With Java 17 installed, run the packaged game from the repository root so it can find the saved Q-table.

```bash
java -jar ter_s2_e_pacman.jar
```

1. Press **Esc** if the main menu is hidden, then choose **New Custom Game**.
2. Set **Pacman AI** to **Tactical** and **Number of ghosts** to **4**.
3. Choose **SWARM** for two ghosts and **SOCIAL** for the other two.
4. Click **Start Game**. Watch how Pac-Man reacts to nearby ghosts before and after collecting a power-up.

## Project team

Shengxun ZHAO, Benjamin FOULCHER and Thomas LANG · Master Informatique, Université Côte d’Azur · TER S2 E
