
package simulation;

public class ParalleleSimple {

    public static void executer(Simulation sim, int T)
            throws InterruptedException {

        for (int k = 0; k < 100; k++) {

            Thread[] threads = new Thread[T];

            for (int t = 0; t < T; t++) {

                int start = t * sim.n / T;
                int end = (t + 1) * sim.n / T;

                threads[t] = new Thread(() -> {
                    sim.computeAccelerations(start, end);
                });

                threads[t].start();
            }

            // Attendre la fin de tous les threads
            for (int t = 0; t < T; t++) {
                threads[t].join();
            }

            // Déplacement effectué par le main
            sim.updatePositions(0, sim.n);
        }
    }
}
