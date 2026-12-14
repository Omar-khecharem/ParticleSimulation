# Particle Simulation — Fiche de révision : séquentiel, parallèle et synchronisation

Projet Java (Swing + threads) qui simule le mouvement de **2000 particules** et compare
plusieurs façons de paralléliser le calcul : **séquentiel**, **parallèle simple**, et
**barrières de synchronisation** (Monitor, ReentrantLock, Sémaphore).

Ce document est écrit comme une **fiche de révision** : chaque notion est expliquée,
accompagnée du code réel du projet et du raisonnement à retenir.

---

## Sommaire

1. Objectif du projet
2. Le problème physique
3. Notion : exécution séquentielle
4. Notion : exécution parallèle
5. Notion : synchronisation et barrières
6. Threads persistants (Worker)
7. Protéger un compteur partagé
8. Animation temps réel et orchestration
9. Mesures et interprétation
10. Interface graphique
11. Structure du projet
12. Lancer le projet
13. Glossaire
14. Questions de révision
15. Auteur

---

## 1. Objectif du projet

On dispose de `N = 2000` particules. À chaque pas de temps, chaque particule subit
l'influence de **toutes les autres**, ce qui coûte **O(N²)** opérations. Le but est de :

- calculer la simulation sur **un seul cœur** (séquentiel) — c'est la **référence** ;
- la découper sur **plusieurs threads** (parallèle) ;
- garantir que les threads restent **cohérents** grâce à des **barrières** ;
- vérifier que le résultat parallèle est **identique** au résultat séquentiel.

> Idée centrale : on ne parallélise pas « le résultat », on parallélise **le travail**.
> Le résultat doit rester le même, seule la vitesse change.

---

## 2. Le problème physique

### 2.1 Calcul des accélérations

Pour chaque particule `i`, on additionne la force exercée par toutes les autres `j` :

```java
// Simulation.java
void computeAccelerations(int start, int end) {
    for (int i = start; i < end; i++) {
        double axi = 0;
        double ayi = 0;
        for (int j = 0; j < n; j++) {
            if (i == j) continue;
            double dx = x[j] - x[i];
            double dy = y[j] - y[i];
            double d2 = dx * dx + dy * dy + EPS2;   // distance au carré + adoucissement
            double f  = 1.0 / (d2 * Math.sqrt(d2));  // 1 / (d²+ε²)^(3/2)
            axi += dx * f;
            ayi += dy * f;
        }
        ax[i] = axi;
        ay[i] = ayi;
    }
}
```

- `start` et `end` délimitent la **tranche** de particules traitée : c'est ce qui rend la
  méthode parallélisable.
- Le terme `EPS2` évite une force infinie quand deux particules sont très proches.
- Coût : pour chaque `i`, on parcourt tous les `j` → **N × N = O(N²)**.

### 2.2 Mise à jour des positions

```java
// Simulation.java
void updatePositions(int start, int end) {
    for (int i = start; i < end; i++) {
        vx[i] += ax[i] * DT;   // v += a·DT
        vy[i] += ay[i] * DT;
        x[i]  += vx[i] * DT;   // p += v·DT
        y[i]  += vy[i] * DT;
    }
}
```

C'est l'intégration d'**Euler explicite**. Chaque particule n'utilise que **ses propres**
valeurs : cette phase est donc facilement parallélisable elle aussi.

### 2.3 Paramètres

| Paramètre | Valeur | Rôle |
|-----------|--------|------|
| `N` | 2000 | nombre de particules |
| `PAS` | 100 | nombre de pas de temps |
| `SEED` | 42 | graine aléatoire (résultat reproductible) |
| `DT` | 0.01 | pas d'intégration |
| `EPS2` | 0.01 | adoucissement de la force |
| `SEUIL` | 0.5 | distance pour compter une « rencontre » |

---

## 3. Notion : exécution séquentielle

### 3.1 Définition

**Séquentiel** = un seul thread exécute tout le travail, instruction après instruction.
Un seul cœur du processeur est utilisé.

### 3.2 Code du projet

```java
// Main.java
public static Simulation executerSequentiel() {
    Simulation sim = new Simulation(N, SEED);

    for (int k = 0; k < PAS; k++) {
        sim.computeAccelerations(0, sim.n); // toute la tranche 0..N
        sim.updatePositions(0, sim.n);
    }
    return sim;
}
```

Le cœur de la boucle est simple : **calculer** puis **déplacer**, `100` fois.

### 3.3 Complexité

- Un pas : `N` particules × `N−1` voisines ≈ **N²**.
- Total : `PAS × N²` = `100 × 2000²` = **400 millions** d'interactions.

### 3.4 Avantages / inconvénients

| Avantages | Inconvénients |
|-----------|---------------|
| Simple, lisible, sans synchronisation | N'utilise qu'un seul cœur |
| Totalement déterministe | Lent pour de grands `N` |
| Sert de **référence** pour vérifier le parallèle | Aucune accélération possible |

### 3.5 À retenir

> Le séquentiel est la **vérité de référence**. Tout le reste doit produire le **même
> résultat** (écart ≈ 0), simplement plus vite.

---

## 4. Notion : exécution parallèle

### 4.1 Définition

**Parallèle** = plusieurs threads travaillent **en même temps** sur des parties différentes
du problème. Ici on utilise le **parallélisme de données** : on découpe les particules en
`T` tranches, chaque thread traite **sa** tranche.

```
Tranche 0 : i = 0        .. N/T - 1      -> thread 0
Tranche 1 : i = N/T      .. 2N/T - 1     -> thread 1
...
Tranche T-1: i = (T-1)N/T .. N - 1       -> thread T-1
```

Le découpage se fait simplement avec :

```java
int start = t * sim.n / T;
int end   = (t + 1) * sim.n / T;
```

### 4.2 Pourquoi c'est correct sans conflit d'écriture ?

Dans `computeAccelerations(start, end)` :

- chaque thread **lit** toutes les positions `x[j], y[j]` (lecture partagée, sans danger) ;
- chaque thread **écrit** uniquement `ax[i], ay[i]` pour **sa** tranche (pas de conflit).

Donc la phase de calcul peut être parallélisée **sans verrou**. En revanche, il faudra une
**barrière** entre le calcul et le déplacement (voir section 5).

### 4.3 Parallèle simple : un thread par pas

```java
// ParalleleSimple.java
public static void executer(Simulation sim, int T) throws InterruptedException {
    for (int k = 0; k < 100; k++) {

        Thread[] threads = new Thread[T];

        for (int t = 0; t < T; t++) {
            int start = t * sim.n / T;
            int end   = (t + 1) * sim.n / T;

            threads[t] = new Thread(() -> sim.computeAccelerations(start, end));
            threads[t].start();          // lance le thread
        }

        for (int t = 0; t < T; t++) {
            threads[t].join();           // attend que le thread termine
        }

        sim.updatePositions(0, sim.n);   // déplacement par le thread principal
    }
}
```

**Explication :**

- `start()` : démarre le thread (asynchrone, ne bloque pas).
- `join()` : le thread appelant **attend** la fin de ce thread.
- Ici, on crée `T` threads **à chaque pas** (100 × T créations), puis on les attend.
- Le déplacement est fait une seule fois, par le thread principal, après le `join`.

### 4.4 Coût caché : la création de threads

Créer un thread n'est **pas gratuit**. Faire `100 × T` créations ajoute un surcoût
important, surtout si le calcul par thread est court. C'est pourquoi on introduit ensuite
les **threads persistants** (section 6) qui réutilisent les mêmes threads.

### 4.5 Accélération (speedup) et loi d'Amdahl

```
Accélération S(T) = temps_séquentiel / temps_parallèle(T)
Efficacité E(T)   = S(T) / T
```

- Idéal : `S(T) = T` (efficacité 100 %).
- En pratique, `S(T) < T` à cause : du coût de synchronisation, de la création de threads,
  des accès mémoire partagés, et de la partie non parallélisable (Amdahl).
- **Loi d'Amdahl** : si une fraction `p` du code est parallélisable,
  `S_max = 1 / ((1 − p) + p/T)`. Même avec des threads infinis, `S_max → 1/(1−p)`.

### 4.6 À retenir

> Paralléliser = **découper le travail**, pas le résultat. On mesure le gain avec
> l'accélération `S`, et on vérifie la justesse avec l'écart au séquentiel.

---

## 5. Notion : synchronisation et barrières

### 5.1 Pourquoi synchroniser ? (condition de course)

Un thread peut être **interrompu à tout moment**. Si deux threads modifient une même
variable sans protection, on a une **condition de course** (*race condition*) :

```java
total += k;   // PAS atomique !
```

Cette ligne fait en réalité : `lire total` → `ajouter k` → `écrire total`. Si deux threads
l'exécutent en même temps, une des mises à jour peut être **perdue**.

Dans la simulation, le danger est analogue : si un thread commence à **déplacer** les
particules alors qu'un autre est encore en train de **lire** les positions pour calculer,
il lit des valeurs **incohérentes** (moitié anciennes, moitié nouvelles).

### 5.2 Définition d'une barrière

Une **barrière** est un point de rendez-vous :

> Chaque thread appelle `await()` ; il est **bloqué** tant que **tous** les threads ne sont
> pas arrivés. Quand le dernier arrive, tout le monde repart **ensemble**.

```java
public interface Barrier {
    void await() throws InterruptedException;
}
```

Ici, la barrière sépare deux phases à **chaque pas** :

```
Calcul des accélérations  ──barrière──►  Mise à jour des positions  ──barrière──►  pas suivant
```

Ainsi, personne ne déplace avant que **tous** aient fini de calculer, et personne ne
recalcule avant que **tous** aient fini de déplacer.

### 5.3 L'astuce de génération (indispensable)

La barrière est **réutilisée à chaque pas**. Il faut donc éviter qu'un thread du pas
suivant ne soit libéré par erreur. La solution classique :

- un compteur `count` du nombre d'arrivées ;
- un numéro de `generation` ;
- quand `count == parties` : on remet `count = 0`, on fait `generation++` et on réveille
  tout le monde ;
- les autres threads attendent **tant que `generation` n'a pas changé**.

C'est ce qui évite les faux réveils et les libérations prématurées entre deux pas.

### 5.4 Barrière « Monitor » (`synchronized` / `wait` / `notifyAll`)

```java
// MonitorBarrier.java
public synchronized void await() throws InterruptedException {

    int currentGeneration = generation;
    count++;

    if (count == parties) {
        count = 0;
        generation++;
        notifyAll();                 // réveille tous les threads en attente
    } else {
        while (currentGeneration == generation) {
            wait();                  // libère le verrou et attend
        }
    }
}
```

**Comment ça marche :**

| Élément | Rôle |
|---------|------|
| `synchronized` | un seul thread à la fois dans `await()` → protège `count`/`generation` |
| `count++` | enregistre l'arrivée |
| `count == parties` | c'est le **dernier** arrivé |
| `generation++` + `notifyAll()` | libère la barrière pour tout le monde |
| `wait()` | le thread se bloque **et relâche le verrou** |
| `while (currentGeneration == generation)` | se réveille seulement si la génération a changé (protège des faux réveils) |

Points de vigilance :
- `wait()` doit **toujours** être dans une boucle `while`, jamais un `if`
  (réveils spontanés possibles).
- `notifyAll()` (et non `notify()`) : il faut réveiller **tous** les threads de la barrière.

### 5.5 Barrière « ReentrantLock » (`ReentrantLock` + `Condition`)

```java
// LockBarrier.java
public void await() throws InterruptedException {

    lock.lock();
    try {
        int currentGeneration = generation;
        count++;

        if (count == parties) {
            count = 0;
            generation++;
            condition.signalAll();
        } else {
            while (currentGeneration == generation) {
                condition.await();
            }
        }
    } finally {
        lock.unlock();               // toujours libérer, même en cas d'exception
    }
}
```

**Différences avec le Monitor :**

| Monitor | ReentrantLock |
|---------|---------------|
| `synchronized` implicite | `lock.lock()` / `lock.unlock()` explicites |
| `wait()` / `notifyAll()` | `condition.await()` / `condition.signalAll()` |
| un seul verrou pour l'objet | possibilité de plusieurs `Condition`, verrou équitable |
| libération automatique | **doit** être dans `try/finally` |

`condition.await()` **relâche le verrou** pendant l'attente, comme `wait()`, puis le
reprend au réveil. Le `finally` garantit que le verrou est toujours rendu.

### 5.6 Notion de sémaphore

Un **sémaphore** est un compteur de **jetons** (permits) :

- `acquire()` : prend un jeton ; s'il n'y en a plus (compteur à 0), le thread **bloque**.
- `release()` : rend un jeton (ou plusieurs) et réveille des threads en attente.

Exemples d'usage :
- `Semaphore(1)` = **mutex** (un seul thread à la fois) ;
- `Semaphore(0)` = barrière d'attente (le thread attend qu'un jeton soit donné).

### 5.7 Barrière « Sémaphore » (`Semaphore`)

```java
// SemaphoreBarrier.java
private final Semaphore mutex = new Semaphore(1);   // protège count/generation
private final Map<Integer, Semaphore> gates = new HashMap<>();
private int count = 0;
private int generation = 0;

public void await() throws InterruptedException {

    mutex.acquire();

    int currentGeneration = generation;
    count++;

    if (count == parties) {                 // dernier arrivé
        count = 0;
        generation++;

        Semaphore gate = gates.remove(currentGeneration);
        mutex.release();                    // libère le mutex AVANT de réveiller

        if (gate != null) {
            gate.release(parties);          // réveille tous les threads bloqués
        }
    } else {
        Semaphore gate = gates.computeIfAbsent(
                currentGeneration,
                g -> new Semaphore(0)       // un gate par génération
        );
        mutex.release();
        gate.acquire();                     // attend le dernier arrivé
    }
}
```

**Comment ça marche, étape par étape :**

1. Un thread prend le `mutex` (section critique) et incrémente `count`.
2. S'il **n'est pas** le dernier, il récupère le `gate` **de sa génération** et se bloque
   avec `gate.acquire()` (sémaphore à 0 → attente).
3. Le **dernier** arrivé remet `count = 0`, incrémente `generation`, retire le `gate` de la
   `Map`, puis fait `gate.release(parties)` : tous les threads bloqués se réveillent.
4. Au pas suivant, une **nouvelle génération** utilise un **nouveau** `gate`.

**Pourquoi un gate par génération ?**
Si on réutilisait le même sémaphore, des jetons non consommés pourraient « fuiter » vers la
génération suivante et libérer des threads trop tôt. En supprimant le `gate` de la `Map` et
en en créant un nouveau pour chaque génération, chaque attente est **isolée**.

**Pourquoi libérer le `mutex` avant `gate.release` ?**
Sinon les threads réveillés voudraient reprendre un `mutex` encore détenu, ce qui
sérialiserait inutilement le réveil. On protège uniquement `count`/`generation`.

### 5.8 Tableau comparatif des barrières

| Critère | Monitor | ReentrantLock | Sémaphore |
|---------|---------|---------------|-----------|
| Mécanisme | `synchronized`, `wait/notifyAll` | `ReentrantLock`, `Condition` | `Semaphore` |
| Verrou | implicite | explicite (`try/finally`) | via `mutex` (permit 1) |
| Attente | `wait()` | `condition.await()` | `gate.acquire()` |
| Réveil | `notifyAll()` | `signalAll()` | `gate.release(n)` |
| Réutilisable | oui (génération) | oui (génération) | oui (gate par génération) |
| Avantage | simple, intégré au langage | flexible, équitable, plusieurs conditions | pas d'attente active, contrôle fin |
| Risque | oublier la boucle `while` | oublier `unlock` | mal gérer les jetons/générations |

---

## 6. Threads persistants (`Worker`)

Créer des threads à chaque pas est coûteux. La version **persistante** crée `T` threads
**une seule fois**, et chaque thread boucle sur les `100` pas :

```java
// Worker.java (boucle simplifiée)
for (int k = 0; k < 100; k++) {

    sim.computeAccelerations(start, end); // 1) calcul de ma tranche

    if (barrierAfterCompute) {
        barrier.await();                  // 2) tout le monde a fini de calculer
    }

    sim.updatePositions(start, end);      // 3) déplacement de ma tranche

    if (barrierAfterUpdate) {
        barrier.await();                  // 4) tout le monde a fini de déplacer
    }
}
```

**Deux barrières par pas :**

- après le **calcul** : empêche un thread de déplacer pendant que d'autres calculent ;
- après le **déplacement** : empêche un thread de recalculer sur des positions incomplètes.

Le thread principal crée les `T` workers, les démarre, puis fait `join()` sur chacun pour
attendre la fin de toute la simulation (voir `Main.executerPersistant`).

---

## 7. Protéger un compteur partagé

Le comptage des rencontres est réparti entre les threads : chacun compte sa tranche puis
**ajoute** son résultat au total commun. Comme `total += k` n'est pas atomique, on protège
l'accès :

```java
// Compteur.java
private int total = 0;
private final ReentrantLock lock = new ReentrantLock();

public void ajouter(int k) {
    lock.lock();
    try {
        total += k;
    } finally {
        lock.unlock();
    }
}

public int getTotal() {
    lock.lock();
    try {
        return total;
    } finally {
        lock.unlock();
    }
}
```

**À retenir :**

- Une **section critique** = portion de code qui ne doit être exécutée que par un thread à
  la fois (ici l'accès à `total`).
- Le verrou garantit l'**atomicité** de la mise à jour.
- `BugDemo` illustre justement ce qui se passe **sans** protection.

---

## 8. Animation temps réel et orchestration (`SimulationEngine`)

Pour **voir** le mouvement, il faut avancer **un pas à la fois** et redessiner. Le moteur
utilise **trois barrières** et fait participer le thread principal `Main` :

- `startBarrier(parties = T + 1)` : le thread principal **libère** les workers pour un pas ;
- `computeBarrier(parties = T)` : tous les workers finissent le calcul avant tout déplacement ;
- `finishBarrier(parties = T + 1)` : le thread principal attend que **tous** aient déplacé.

Côté worker :

```java
for (int k = 0; k < PAS; k++) {
    startBarrier.await();                 // attend le feu vert du principal
    sim.computeAccelerations(start, end);
    computeBarrier.await();               // calcul terminé pour tous
    sim.updatePositions(start, end);
    finishBarrier.await();                // déplacement terminé pour tous
}
```

Côté thread principal :

```java
for (int k = 0; k < PAS; k++) {
    startBarrier.await();                 // donne le feu vert
    long t0 = System.nanoTime();
    finishBarrier.await();                // attend la fin du pas
    long t1 = System.nanoTime();

    emitSnapshot(sim, k);                 // copie x[]/y[] pour l'affichage
    Thread.sleep(frameDelayMs);           // ralentit pour rendre le mouvement visible
}
```

**Pourquoi `parties = T + 1` pour `start` et `finish` ?**
Parce que le thread principal **participe** à ces deux barrières (il pilote le rythme).
En revanche, `computeBarrier` ne concerne que les `T` workers.

**Pourquoi copier les positions (`emitSnapshot`) ?**
L'interface Swing dessine sur un autre thread (EDT). On copie `x[]`/`y[]` dans des tableaux
dédiés, puis on redessine : l'affichage lit ainsi une image **stable**, sans être modifié
pendant le dessin.

**Mesure du temps :** on chronomètre seulement `t0 → t1` (calcul + déplacement), **hors**
pause d'animation, pour que le temps affiché reste comparable entre les modes.

---

## 9. Mesures et interprétation

### 9.1 Les trois cartes de l'interface

| Statistique | Signification |
|-------------|---------------|
| **Execution Time** | temps de calcul pur (hors animation) |
| **Maximum Deviation** | écart max de position avec le séquentiel (`ecartMax`) |
| **Close Encounters** | nombre de particules ayant un voisin à moins de `0.5` |

### 9.2 Vérifier la justesse

```java
// Simulation.java
double ecartMax(Simulation autre) {
    double m = 0;
    for (int i = 0; i < n; i++) {
        m = Math.max(m, Math.max(
                Math.abs(x[i] - autre.x[i]),
                Math.abs(y[i] - autre.y[i])));
    }
    return m;
}
```

Si l'écart est **0.0**, la version parallèle produit exactement le même résultat que le
séquentiel : la synchronisation est **correcte**.

### 9.3 Résultats indicatifs (`T = 4`)

| Mode | Temps (ms) | Accélération | Écart max |
|------|-----------:|-------------:|----------:|
| Sequential | ~1017 | 1.00× | 0 |
| Parallel Simple | ~379 | ~2.7× | 0 |
| Monitor Barrier | ~355 | ~2.9× | 0 |
| ReentrantLock Barrier | ~335 | ~3.0× | 0 |
| Semaphore Barrier | ~339 | ~3.0× | 0 |

**Interprétation :**

- On n'atteint pas `4×` : coût des barrières, accès mémoire, démarrage des threads, loi
  d'Amdahl. C'est **normal** et c'est un bon sujet d'analyse.
- L'**écart nul** prouve que le parallélisme est bien synchronisé.
- Les barrières persistantes battent le « parallèle simple » car elles évitent de recréer
  des threads à chaque pas.

---

## 10. Interface graphique

L'application (`SimulationDashboard`) est organisée en quatre pages accessibles depuis la
barre latérale :

- **Simulation** : animation des particules, choix du mode (`Sequential`, `Parallel Simple`,
  `Monitor Barrier`, `ReentrantLock Barrier`, `Semaphore Barrier`), nombre de threads,
  vitesse d'animation (`Instant`, `Fast`, `Normal`, `Slow`), cartes de statistiques.
- **Documentation** : rappel de la physique et description de chaque partie.
- **Comparison** : lance tous les modes, affiche temps, accélération, écart max, rencontres,
  plus un graphique en barres et le mode le plus rapide.
- **Synchronization Lab** : synthèse sur les barrières et les sémaphores.

L'animation est calculée en arrière-plan (`SwingWorker`) pour ne **jamais** bloquer
l'interface.

---

## 11. Structure du projet

```
ParticleSimulation/
├── .classpath / .project / .settings/   Configuration Eclipse (Java 21)
├── src/simulation/
│   ├── Simulation.java          État des particules + physique (accélérations, Euler)
│   ├── SimulationEngine.java    Exécution pas à pas pour l'animation (tous les modes)
│   ├── SimulationDashboard.java Interface Swing (navigation, docs, comparaison, logo)
│   ├── ParticlePanel.java       Rendu et animation des particules
│   ├── Barrier.java             Interface commune des barrières (await)
│   ├── MonitorBarrier.java      Barrière synchronized / wait / notifyAll
│   ├── LockBarrier.java         Barrière ReentrantLock + Condition
│   ├── SemaphoreBarrier.java    Barrière Semaphore (mutex + gate par génération)
│   ├── Worker.java              Thread persistant (calcul + 2 barrières par pas)
│   ├── ParalleleSimple.java     Parallèle « simple » (threads créés à chaque pas)
│   ├── Compteur.java            Compteur partagé protégé par ReentrantLock
│   ├── Main.java                Console : étapes, mesures de performance, comparaisons
│   ├── Sequentiel.java          Mesure séquentielle isolée
│   ├── BugDemo.java             Démonstration d'une condition de course
│   └── CompteurTest.java        Test du compteur
├── bin/                         Classes compilées (ignoré par Git)
└── .gitignore
```

---

## 12. Lancer le projet

### Prérequis

- **JDK 21** (le projet cible Java 21).

### Avec Eclipse (recommandé)

1. `File` → `Import` → `General` → `Existing Projects into Workspace`.
2. Sélectionner le dossier du projet.
3. Exécuter `simulation.SimulationDashboard` (interface) ou `simulation.Main` (console).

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

## 13. Glossaire

| Terme | Définition |
|-------|------------|
| **Thread** | fil d'exécution indépendant au sein d'un processus |
| **Parallélisme de données** | découper les **données** (particules) entre threads |
| **Section critique** | code qui ne doit être exécuté que par un thread à la fois |
| **Condition de course** | résultat dépendant de l'ordre non contrôlé des threads |
| **Atomique** | opération indivisible (pas d'état intermédiaire visible) |
| **Mutex** | verrou d'exclusion mutuelle (un seul détenteur) |
| **Sémaphore** | compteur de jetons : `acquire`/`release` |
| **Barrière** | point de rendez-vous : tous attendent le dernier |
| **Génération** | numéro de « tour » permettant de réutiliser une barrière |
| **join()** | attendre la fin d'un thread |
| **Speedup** | `S = T_séquentiel / T_parallèle` |
| **Efficacité** | `E = S / T` (en %) |
| **Loi d'Amdahl** | limite du gain due à la partie non parallélisable |
| **SwingWorker** | classe Swing pour exécuter du calcul en arrière-plan |

---

## 14. Questions de révision

**Q1. Pourquoi le calcul est-il en O(N²) ?**
Chaque particule interagit avec toutes les autres : `N` particules × `N−1` voisines.

**Q2. Pourquoi peut-on paralléliser le calcul sans verrou ?**
Chaque thread lit toutes les positions (lecture seule) et n'écrit que **sa** tranche de
`ax/ay` : pas de conflit d'écriture.

**Q3. Pourquoi faut-il quand même une barrière ?**
Pour empêcher qu'un thread déplace des particules pendant que d'autres lisent encore les
positions, et pour éviter de recalculer sur des positions partiellement mises à jour.

**Q4. Quelle est la différence entre `wait()` et `notifyAll()` ?**
`wait()` bloque le thread et **relâche** le verrou ; `notifyAll()` réveille tous les
threads en attente sur l'objet.

**Q5. Pourquoi `wait()` doit-il être dans une boucle `while` ?**
Pour gérer les réveils spontanés et re-vérifier la condition réelle.

**Q6. Quelle est la différence entre un sémaphore et un verrou ?**
Un verrou a **un** détenteur ; un sémaphore compte des **jetons** et peut autoriser plusieurs
threads (ou bloquer à 0).

**Q7. Pourquoi un `gate` par génération dans la barrière sémaphore ?**
Pour éviter que des jetons non consommés ne libèrent prématurément la génération suivante.

**Q8. Pourquoi les threads persistants sont-ils plus rapides que le parallèle simple ?**
Ils évitent de recréer `100 × T` threads ; le coût de création disparaît.

**Q9. Pourquoi l'accélération n'atteint-elle pas `T` ?**
Coût de synchronisation, accès mémoire, démarrage, et partie non parallélisable (Amdahl).

**Q10. Comment vérifie-t-on que le parallèle est correct ?**
On compare les positions finales au séquentiel avec `ecartMax` : il doit valoir `0.0`.

**Q11. Rôle de `join()` dans le parallèle simple ?**
Il permet au thread principal d'attendre que tous les threads de calcul aient terminé avant
de déplacer les particules et de passer au pas suivant.

**Q12. Pourquoi copier les positions pour l'animation ?**
Pour que l'interface (EDT) dessine une image stable sans que le calcul ne modifie les
tableaux pendant le rendu.

---

## 15. Auteur

**Omar Khecharem** — [GitHub @Omar-khecharem](https://github.com/Omar-khecharem)

Projet académique de calcul parallèle et de synchronisation en Java.
