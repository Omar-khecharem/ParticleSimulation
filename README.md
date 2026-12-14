# Particle Simulation — Calcul parallèle en Java

Simulation de particules avec interface graphique Swing, animation en temps réel et
comparaison de plusieurs stratégies d'exécution parallèle (threads, barrières et sémaphores).

Ce projet illustre la parallélisation d'un calcul en **O(N²)** ainsi que la synchronisation
de threads en Java, à travers une application interactive et un programme console.

---

## Fonctionnalités

- Simulation de **2000 particules** sur **100 pas de temps**.
- **Animation en temps réel** du mouvement des particules dans l'interface.
- Sélecteur de vitesse d'animation : `Instant`, `Fast`, `Normal`, `Slow`.
- **Cinq modes d'exécution** :
  - Séquentiel (référence)
  - Parallèle simple (création de threads à chaque pas)
  - Barrière Monitor (`synchronized` / `wait` / `notifyAll`)
  - Barrière ReentrantLock (`ReentrantLock` + `Condition`)
  - Barrière Sémaphore (`Semaphore`) — ajout du projet
- Page **Documentation** intégrée (physique, chaque mode, statistiques).
- Page **Comparison** : tableau de mesures + graphique en barres + mode le plus rapide.
- Page **Synchronization Lab** : explication des barrières et du fonctionnement des sémaphores.
- Statistiques en direct : temps d'exécution, écart maximal, rencontres proches.

---

## Modèle physique

Chaque particule subit une interaction gravitationnelle adoucie :

```
f = 1 / (d² + ε²)^(3/2)
```

L'intégration utilise la méthode d'Euler explicite :

```
v += a · DT
p += v · DT
```

Paramètres :

| Paramètre | Valeur |
|-----------|--------|
| Nombre de particules `N` | 2000 |
| Nombre de pas `PAS` | 100 |
| Graine aléatoire `SEED` | 42 |
| Pas de temps `DT` | 0.01 |
| Adoucissement `EPS2` | 0.01 |
| Seuil de rencontre `SEUIL` | 0.5 |

Le calcul des accélérations est en **O(N²)** : c'est la partie parallélisée.

---

## Modes d'exécution

| Mode | Principe |
|------|----------|
| `Sequential` | Un seul thread, sert de référence pour mesurer l'écart. |
| `Parallel Simple` | `T` threads créés à chaque pas, puis `join()` et déplacement par le thread principal. |
| `Monitor Barrier` | Threads persistants + barrière `synchronized` / `wait` / `notifyAll`. |
| `ReentrantLock Barrier` | Threads persistants + barrière `ReentrantLock` + `Condition`. |
| `Semaphore Barrier` | Threads persistants + barrière à sémaphores (`mutex` + `gate` par génération). |

Deux points de rendez-vous par pas : après le calcul des accélérations, puis après la mise
à jour des positions. Cela garantit que personne ne lit des positions encore en cours de
modification.

```mermaid
flowchart LR
    A[Initialisation N=2000, graine 42] --> B{Pour chaque pas 0..99}
    B --> C[Calcul des accélérations]
    C --> D[Barrière]
    D --> E[Mise à jour des positions]
    E --> F[Barrière]
    F --> B
    B --> G[Comptage des rencontres]
```

### Barrière à sémaphores

- Un sémaphore `mutex` protège le compteur d'arrivées.
- Un sémaphore `gate` **par génération** bloque les threads en attente.
- Le dernier thread arrivé incrémente la génération et libère le `gate`.
- Chaque génération ayant son propre sémaphore, la barrière est réutilisable sans conflit.

---

## Interface graphique

L'application se lance via `SimulationDashboard` et propose :

- **Simulation** : animation des particules, sélection du mode, du nombre de threads et de
  la vitesse d'animation, cartes de statistiques.
- **Documentation** : physique de la simulation et description de chaque partie.
- **Comparison** : lance tous les modes et affiche temps, accélération, écart maximal,
  rencontres, avec un graphique comparatif.
- **Synchronization Lab** : cours synthétique sur les barrières et les sémaphores.

---

## Résultats indicatifs

Mesures obtenues avec `T = 4` threads (les valeurs varient selon la machine) :

| Mode | Temps (ms) | Accélération | Écart max |
|------|-----------:|-------------:|----------:|
| Sequential | ~1017 | 1.00× | 0 |
| Parallel Simple | ~379 | ~2.7× | 0 |
| Monitor Barrier | ~355 | ~2.9× | 0 |
| ReentrantLock Barrier | ~335 | ~3.0× | 0 |
| Semaphore Barrier | ~339 | ~3.0× | 0 |

L'écart maximal reste à `0.0` : les versions parallèles reproduisent exactement le résultat
séquentiel. Le programme console affiche également les rencontres proches (ex. `830`).

---

## Prérequis

- **JDK 21** (le projet cible Java 21).
- **Eclipse** (facultatif, pour importer le projet).

---

## Lancer le projet

### Avec Eclipse

1. `File` → `Import` → `General` → `Existing Projects into Workspace`.
2. Sélectionner le dossier du projet.
3. Lancer la classe `simulation.SimulationDashboard` (interface) ou `simulation.Main` (console).

### En ligne de commande

Windows PowerShell :

```powershell
New-Item -ItemType Directory -Force bin | Out-Null
javac -encoding UTF-8 -d bin (Get-ChildItem src\simulation\*.java).FullName
java -cp bin simulation.SimulationDashboard
```

macOS / Linux :

```bash
mkdir -p bin
javac -encoding UTF-8 -d bin src/simulation/*.java
java -cp bin simulation.SimulationDashboard
```

Programme console (mesures et comparaisons) :

```bash
java -cp bin simulation.Main
```

---

## Structure du code

```
ParticleSimulation/
├── .classpath / .project / .settings/   Configuration Eclipse (Java 21)
├── src/simulation/
│   ├── Simulation.java            État des particules et physique (calculs, Euler)
│   ├── SimulationEngine.java      Exécution pas à pas + animation (tous les modes)
│   ├── SimulationDashboard.java   Interface Swing (navigation, docs, comparaison, logo)
│   ├── ParticlePanel.java         Rendu et animation des particules
│   ├── Barrier.java               Interface commune des barrières
│   ├── MonitorBarrier.java        Barrière via synchronized/wait/notifyAll
│   ├── LockBarrier.java           Barrière via ReentrantLock + Condition
│   ├── SemaphoreBarrier.java      Barrière via Semaphore (mutex + gate)
│   ├── Worker.java                Thread persistant (calcul + barrières)
│   ├── ParalleleSimple.java       Parallélisme simple (threads par pas)
│   ├── Compteur.java              Compteur partagé protégé par verrou
│   ├── Main.java                  Exécution console et mesures de performance
│   ├── Sequentiel.java            Mesure séquentielle isolée
│   ├── BugDemo.java               Démonstration de condition de course
│   └── CompteurTest.java          Test du compteur
├── bin/                           Classes compilées (ignoré par Git)
└── .gitignore
```

> `bin/` est exclu du dépôt : le projet se compile automatiquement dans Eclipse ou via les
> commandes ci-dessus.

---

## Concepts illustrés

- Parallélisation d'une boucle à double dépendance (calcul en O(N²)).
- Synchronisation par barrières réutilisables (moniteur, verrou, sémaphore).
- Mesure d'accélération (speedup) et validation par écart maximal.
- Interface Swing avec animation temps réel et composants personnalisés.
- Gestion correcte de l'interface (calcul en arrière-plan via `SwingWorker`).

---

## Auteur

**Omar Khecharem** — [GitHub @Omar-khecharem](https://github.com/Omar-khecharem)

Projet académique de calcul parallèle et de synchronisation en Java.
