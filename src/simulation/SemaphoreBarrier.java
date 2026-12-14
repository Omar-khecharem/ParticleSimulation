package simulation;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Semaphore;

public class SemaphoreBarrier implements Barrier {

    private final int parties;

    private final Semaphore mutex = new Semaphore(1);

    private final Map<Integer, Semaphore> gates = new HashMap<>();

    private int count = 0;

    private int generation = 0;

    public SemaphoreBarrier(int parties) {

        this.parties = parties;
    }

    @Override
    public void await() throws InterruptedException {

        mutex.acquire();

        int currentGeneration = generation;

        count++;

        if (count == parties) {

            count = 0;

            generation++;

            Semaphore gate = gates.remove(currentGeneration);

            mutex.release();

            if (gate != null) {

                gate.release(parties);
            }

        } else {

            Semaphore gate = gates.computeIfAbsent(
                    currentGeneration,
                    g -> new Semaphore(0)
            );

            mutex.release();

            gate.acquire();
        }
    }
}
