
package simulation;

import java.util.concurrent.locks.ReentrantLock;

public class Compteur {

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
}
