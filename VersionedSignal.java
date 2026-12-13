class VersionedSignal {

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition changed = lock.newCondition();
    private int version; 
    public VersionedSignal() {
        version = 0;
    }

    public int currentVersion() {
        lock.lock();
        try{
            return version;
        } finally{
            lock.unlock();
        }
    }

    public int awaitNext(int observedVersion) throws InterruptedException {
        lock.lock();
        try{
            while(version <= observedVersion)
            {
                changed.await();
            }
            return version;
        } finally{
            lock.unlock();
        }
        
    }

    public void signal() {
        lock.lock();
        try{
            version++;
            changed.signalAll();
        } finally{
            lock.unlock();
        }
    }
}

/*
For reference, the judge creates and runs threads against your class
along these lines, with more threads that all start at the same time
to force contention. In an interview, you can write a driver like this
yourself to demonstrate the full picture:

public class Main {
    public static void main(String[] args) throws InterruptedException {
        VersionedSignal signal = new VersionedSignal();

        Runnable signaler = () -> {
            for (int i = 0; i < 500; i++) {
                signal.signal();
            }
        };

        Thread first = new Thread(signaler);
        Thread second = new Thread(signaler);

        first.start();
        second.start();

        first.join();
        second.join();

        // All 1000 signals have committed, so awaitNext returns without
        // blocking and this always prints 1000.
        System.out.println(signal.awaitNext(999));
    }
}
*/
