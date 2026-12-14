
package simulation;

public class Sequentiel {

    public static void main(String[] args) {

        Simulation sim = new Simulation(2000, 42);

        long t0 = System.nanoTime();

        for (int k = 0; k < 100; k++) {

            sim.computeAccelerations(0, sim.n);

            sim.updatePositions(0, sim.n);
        }

        long t1 = System.nanoTime();

        System.out.println("Temps séquentiel : "
                + (t1 - t0) / 1e6 + " ms");
    }
}
