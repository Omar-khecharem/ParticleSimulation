
package simulation;

public class MonitorBarrier implements Barrier {

    private final int parties;

    private int count = 0;

    private int generation = 0;

    public MonitorBarrier(int parties) {
        this.parties = parties;
    }

    @Override
    public synchronized void await() throws InterruptedException {

        int currentGeneration = generation;

        count++;

        if (count == parties) {

            count = 0;

            generation++;

            notifyAll();

        } else {

            while (currentGeneration == generation) {

                wait();
            }
        }
    }
}
