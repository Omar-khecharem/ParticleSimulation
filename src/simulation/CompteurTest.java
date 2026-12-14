
package simulation;

public class CompteurTest {

    public static void main(String[] args)
            throws InterruptedException {

        int[] compteur = {0};

        int T = 4;

        int repetitions = 1_000_000;

        Thread[] threads = new Thread[T];

        for (int t = 0; t < T; t++) {

            threads[t] = new Thread(() -> {

                for (int i = 0; i < repetitions; i++) {

                    compteur[0]++;
                }
            });

            threads[t].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("Résultat obtenu : "
                + compteur[0]);

        System.out.println("Résultat attendu : 4000000");
    }
}
