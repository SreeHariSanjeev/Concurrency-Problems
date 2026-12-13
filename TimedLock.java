class TimedLock {

    final ReentrantLock lock = new ReentrantLock();
   // timeoutMillis = 0 is handled by tryLock(0, TimeUnit.MILLISECONDS), and the 
   //finally block ensures release if task.run() throws. Separate TimedLock instances are independent 
   //because each owns its own lock.
    public TimedLock() {

    }

    public boolean tryRun(Runnable task, int timeoutMillis) throws InterruptedException {
        if(lock.tryLock(timeoutMillis, TimeUnit.MILLISECONDS))
        {
            try{
              task.run();
             return true;
            } finally{
                lock.unlock();
            }
        }
        return false;
    }
}

/*
For reference, the judge creates and runs threads against your class
along these lines, with more threads that all start at the same time
to force contention. In an interview, you can write a driver like this
yourself to demonstrate the full picture:

public class Main {
    public static void main(String[] args) throws InterruptedException {
        TimedLock lock = new TimedLock();
        int[] counter = new int[1];

        Runnable worker = () -> {
            try {
                for (int i = 0; i < 1000; i++) {
                    lock.tryRun(() -> counter[0]++, 5000);
                }
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
        };

        Thread first = new Thread(worker);
        Thread second = new Thread(worker);

        first.start();
        second.start();

        first.join();
        second.join();

        // The critical sections are short, so every acquisition succeeds
        // well before the timeout and this always prints 2000.
        System.out.println(counter[0]);
    }
}
*/
