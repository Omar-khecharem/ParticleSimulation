
package simulation;

public class BugDemo {

    public static void tester(boolean premiere,
                              boolean deuxieme)
            throws InterruptedException {

        int T = 4;

        Simulation reference = Main.executerSequentiel();

        Simulation sim = new Simulation(2000, 42);

        Barrier barrier = new MonitorBarrier(T);

        Thread[] threads = new Thread[T];

        for (int t = 0; t < T; t++) {

            int start = t * sim.n / T;
            int end = (t + 1) * sim.n / T;

            threads[t] = new Worker(
                    sim,
                    start,
                    end,
                    barrier,
                    premiere,
                    deuxieme,
                    null
            );

            threads[t].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println(
                "Première barrière : " + premiere);

        System.out.println(
                "Deuxième barrière : " + deuxieme);

        System.out.println(
                "Ecart maximal : " + sim.ecartMax(reference));
    }

    public static void main(String[] args)
            throws InterruptedException {

        System.out.println("===== SANS BARRIERE 1 =====");

        tester(false, true);

        System.out.println("\n===== SANS BARRIERE 2 =====");

        tester(true, false);
    }
}
