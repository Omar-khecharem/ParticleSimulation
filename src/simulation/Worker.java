
package simulation;

public class Worker extends Thread {

    private final Simulation sim;

    private final int start;
    private final int end;

    private final Barrier barrier;

    private final boolean barrierAfterCompute;
    private final boolean barrierAfterUpdate;

    private final Compteur compteur;

    public Worker(
            Simulation sim,
            int start,
            int end,
            Barrier barrier,
            boolean barrierAfterCompute,
            boolean barrierAfterUpdate,
            Compteur compteur) {

        this.sim = sim;

        this.start = start;
        this.end = end;

        this.barrier = barrier;

        this.barrierAfterCompute = barrierAfterCompute;
        this.barrierAfterUpdate = barrierAfterUpdate;

        this.compteur = compteur;
    }

    @Override
    public void run() {

        try {

            for (int k = 0; k < 100; k++) {

                // Phase 1 : calcul
                sim.computeAccelerations(start, end);

                if (barrierAfterCompute) {
                    barrier.await();
                }

                // Phase 2 : déplacement
                sim.updatePositions(start, end);

                if (barrierAfterUpdate) {
                    barrier.await();
                }
            }

            // Comptage des rencontres
            if (compteur != null) {

                int local = 0;

                for (int i = start; i < end; i++) {

                    if (sim.aUnVoisinProche(i)) {
                        local++;
                    }
                }

                compteur.ajouter(local);
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.err.println("Thread interrompu : "
                    + getName());
        }
    }
}
