
package simulation;

public class Main {

    static final int N = 2000;
    static final int PAS = 100;
    static final long SEED = 42;

    // Résultat d'une simulation parallèle
    static class Resultat {

        Simulation simulation;
        double temps;
        int rencontres;

        Resultat(Simulation simulation,
                 double temps,
                 int rencontres) {

            this.simulation = simulation;
            this.temps = temps;
            this.rencontres = rencontres;
        }
    }

    // Version séquentielle
    public static Simulation executerSequentiel()
            {

        Simulation sim = new Simulation(N, SEED);

        for (int k = 0; k < PAS; k++) {

            sim.computeAccelerations(0, sim.n);

            sim.updatePositions(0, sim.n);
        }

        return sim;
    }

    // Version parallèle simple
    public static Simulation executerSimple(int T)
            throws InterruptedException {

        Simulation sim = new Simulation(N, SEED);

        ParalleleSimple.executer(sim, T);

        return sim;
    }

    // Version avec threads persistants
    public static Resultat executerPersistant(
            int T,
            boolean utiliserLock,
            boolean compter) throws InterruptedException {

        return executerPersistant(
                T,
                utiliserLock ? "ReentrantLock Barrier" : "Monitor Barrier",
                compter
        );
    }

    // Version avec threads persistants et barrière choisie
    public static Resultat executerPersistant(
            int T,
            String typeBarriere,
            boolean compter) throws InterruptedException {

        Simulation sim = new Simulation(N, SEED);

        Barrier barrier = creerBarrier(typeBarriere, T);

        Compteur compteur = compter ? new Compteur() : null;

        Thread[] threads = new Thread[T];

        long t0 = System.nanoTime();

        for (int t = 0; t < T; t++) {

            int start = t * N / T;
            int end = (t + 1) * N / T;

            threads[t] = new Worker(
                    sim,
                    start,
                    end,
                    barrier,
                    true,
                    true,
                    compteur
            );

            threads[t].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        long t1 = System.nanoTime();

        int rencontres = 0;

        if (compter) {
            rencontres = compteur.getTotal();
        }

        double temps = (t1 - t0) / 1e6;

        return new Resultat(sim, temps, rencontres);
    }

    static Barrier creerBarrier(String type, int T) {

        if ("Monitor Barrier".equals(type)) {
            return new MonitorBarrier(T);
        }

        if ("ReentrantLock Barrier".equals(type)) {
            return new LockBarrier(T);
        }

        if ("Semaphore Barrier".equals(type)) {
            return new SemaphoreBarrier(T);
        }

        throw new IllegalArgumentException(
                "Barrière inconnue : " + type
        );
    }

    public static int compterRencontres(Simulation sim) {

        int total = 0;

        for (int i = 0; i < sim.n; i++) {

            if (sim.aUnVoisinProche(i)) {
                total++;
            }
        }

        return total;
    }

    // Mesurer trois fois et garder le meilleur temps
    public static double meilleurTemps(int T)
            throws InterruptedException {

        double meilleur = Double.MAX_VALUE;

        for (int i = 0; i < 3; i++) {

            Resultat resultat =
                    executerPersistant(T, false, false);

            meilleur = Math.min(meilleur, resultat.temps);
        }

        return meilleur;
    }

    public static void main(String[] args)
            throws InterruptedException {

        // 1. Référence séquentielle
        System.out.println("\n===== ETAPE 1 : SEQUENTIEL =====");

        long t0 = System.nanoTime();

        Simulation reference = executerSequentiel();

        long t1 = System.nanoTime();

        double tempsSeq = (t1 - t0) / 1e6;

        System.out.println("Temps : " + tempsSeq + " ms");

        // 2. Parallèle simple
        System.out.println("\n===== ETAPE 2 : PARALLELE SIMPLE =====");

        Simulation simple = executerSimple(4);

        System.out.println("Ecart maximal : "
                + simple.ecartMax(reference));

        // 3. MonitorBarrier
        System.out.println("\n===== ETAPE 3 : MONITOR BARRIER =====");

        Resultat monitor =
                executerPersistant(4, false, true);

        System.out.println("Temps : "
                + monitor.temps + " ms");

        System.out.println("Ecart maximal : "
                + monitor.simulation.ecartMax(reference));

        System.out.println("Rencontres : "
                + monitor.rencontres);

        // 5. LockBarrier
        System.out.println("\n===== ETAPE 5 : LOCK BARRIER =====");

        Resultat lock =
                executerPersistant(4, true, false);

        System.out.println("Temps : "
                + lock.temps + " ms");

        System.out.println("Ecart maximal : "
                + lock.simulation.ecartMax(reference));

        // 6. SemaphoreBarrier
        System.out.println("\n===== ETAPE 6 : SEMAPHORE BARRIER =====");

        Resultat semaphore =
                executerPersistant(4, "Semaphore Barrier", false);

        System.out.println("Temps : "
                + semaphore.temps + " ms");

        System.out.println("Ecart maximal : "
                + semaphore.simulation.ecartMax(reference));

        // 7. Mesures
        System.out.println("\n===== ETAPE 7 : PERFORMANCE =====");

        double temps1 = meilleurTemps(1);
        double temps2 = meilleurTemps(2);
        double temps4 = meilleurTemps(4);

        System.out.println("\nThreads | Temps (ms) | Acceleration");

        System.out.printf("1       | %.2f      | %.2f%n",
                temps1, temps1 / temps1);

        System.out.printf("2       | %.2f      | %.2f%n",
                temps2, temps1 / temps2);

        System.out.printf("4       | %.2f      | %.2f%n",
                temps4, temps1 / temps4);

        System.out.println("\n===== FIN DU PROGRAMME =====");
    }
}
