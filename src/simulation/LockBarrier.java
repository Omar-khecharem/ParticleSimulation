
package simulation;

import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.Condition;

public class LockBarrier implements Barrier {

    private final int parties;

    private int count = 0;

    private int generation = 0;

    private final ReentrantLock lock = new ReentrantLock();

    private final Condition condition = lock.newCondition();

    public LockBarrier(int parties) {
        this.parties = parties;
    }

    @Override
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

            lock.unlock();
        }
    }
}
