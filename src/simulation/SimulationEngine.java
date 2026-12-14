package simulation;

public class SimulationEngine {

    public enum Mode {

        SEQUENTIAL("Sequential"),
        PARALLEL_SIMPLE("Parallel Simple"),
        MONITOR("Monitor Barrier"),
        LOCK("ReentrantLock Barrier"),
        SEMAPHORE("Semaphore Barrier");

        public final String label;

        Mode(String label) {
            this.label = label;
        }

        public static Mode fromLabel(String value) {

            for (Mode mode : values()) {

                if (mode.label.equals(value)) {
                    return mode;
                }
            }

            return SEQUENTIAL;
        }
    }

    public interface FrameListener {

        void onStep(double[] xs, double[] ys, int step, int totalSteps);
    }

    public static class Result {

        public final Simulation simulation;

        public final double computeTimeMs;

        public final int encounters;

        public final Mode mode;

        public final int threads;

        Result(Simulation simulation,
               double computeTimeMs,
               int encounters,
               Mode mode,
               int threads) {

            this.simulation = simulation;

            this.computeTimeMs = computeTimeMs;

            this.encounters = encounters;

            this.mode = mode;

            this.threads = threads;
        }
    }

    private final Mode mode;

    private final int threads;

    private final long frameDelayMs;

    private final FrameListener listener;

    public SimulationEngine(Mode mode,
                            int threads,
                            long frameDelayMs,
                            FrameListener listener) {

        this.mode = mode;

        this.threads = Math.max(1, threads);

        this.frameDelayMs = frameDelayMs;

        this.listener = listener;
    }

    public Result run() throws InterruptedException {

        Simulation simulation = new Simulation(Main.N, Main.SEED);

        long computeNanos;

        switch (mode) {

            case SEQUENTIAL:
                computeNanos = runSequential(simulation);
                break;

            case PARALLEL_SIMPLE:
                computeNanos = runParallelSimple(simulation);
                break;

            default:
                computeNanos = runBarrier(simulation);
                break;
        }

        int encounters = countEncounters(simulation);

        return new Result(
                simulation,
                computeNanos / 1e6,
                encounters,
                mode,
                threads
        );
    }

    private long runSequential(Simulation simulation)
            throws InterruptedException {

        long nanos = 0;

        for (int k = 0; k < Main.PAS; k++) {

            long t0 = System.nanoTime();

            simulation.computeAccelerations(0, simulation.n);

            simulation.updatePositions(0, simulation.n);

            nanos += System.nanoTime() - t0;

            emit(simulation, k);

            pause();
        }

        return nanos;
    }

    private long runParallelSimple(Simulation simulation)
            throws InterruptedException {

        long nanos = 0;

        int n = simulation.n;

        int workers = Math.min(threads, n);

        for (int k = 0; k < Main.PAS; k++) {

            long t0 = System.nanoTime();

            Thread[] pool = new Thread[workers];

            for (int t = 0; t < workers; t++) {

                final int start = t * n / workers;
                final int end = (t + 1) * n / workers;

                pool[t] = new Thread(
                        () -> simulation.computeAccelerations(start, end)
                );

                pool[t].start();
            }

            for (Thread thread : pool) {
                thread.join();
            }

            simulation.updatePositions(0, n);

            nanos += System.nanoTime() - t0;

            emit(simulation, k);

            pause();
        }

        return nanos;
    }

    private long runBarrier(Simulation simulation)
            throws InterruptedException {

        int n = simulation.n;

        int workers = Math.min(threads, n);

        Barrier startBarrier = createBarrier(workers + 1);

        Barrier computeBarrier = createBarrier(workers);

        Barrier finishBarrier = createBarrier(workers + 1);

        Thread[] pool = new Thread[workers];

        for (int t = 0; t < workers; t++) {

            final int start = t * n / workers;
            final int end = (t + 1) * n / workers;

            pool[t] = new Thread(() -> {

                try {

                    for (int k = 0; k < Main.PAS; k++) {

                        startBarrier.await();

                        simulation.computeAccelerations(start, end);

                        computeBarrier.await();

                        simulation.updatePositions(start, end);

                        finishBarrier.await();
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();
                }
            });

            pool[t].start();
        }

        long nanos = 0;

        try {

            for (int k = 0; k < Main.PAS; k++) {

                startBarrier.await();

                long t0 = System.nanoTime();

                finishBarrier.await();

                long t1 = System.nanoTime();

                nanos += t1 - t0;

                emit(simulation, k);

                pause();
            }

        } finally {

            for (Thread thread : pool) {
                thread.join();
            }
        }

        return nanos;
    }

    private Barrier createBarrier(int parties) {

        switch (mode) {

            case MONITOR:
                return new MonitorBarrier(parties);

            case LOCK:
                return new LockBarrier(parties);

            case SEMAPHORE:
                return new SemaphoreBarrier(parties);

            default:
                throw new IllegalStateException(
                        "Barrière non supportée : " + mode
                );
        }
    }

    private void emit(Simulation simulation, int step) {

        if (listener == null) {
            return;
        }

        double[] xs = new double[simulation.n];
        double[] ys = new double[simulation.n];

        System.arraycopy(simulation.x, 0, xs, 0, simulation.n);
        System.arraycopy(simulation.y, 0, ys, 0, simulation.n);

        listener.onStep(xs, ys, step, Main.PAS);
    }

    private void pause() throws InterruptedException {

        if (frameDelayMs > 0) {
            Thread.sleep(frameDelayMs);
        }
    }

    private int countEncounters(Simulation simulation) {

        int total = 0;

        for (int i = 0; i < simulation.n; i++) {

            if (simulation.aUnVoisinProche(i)) {
                total++;
            }
        }

        return total;
    }
}
