class BoundedBlockingQueue {

    private Queue<Integer> queue;
   
    ReentrantLock lock = new ReentrantLock();
    private Condition notFull = lock.newCondition();
    private Condition notEmpty =  lock.newCondition();
    private final int capacity;
    public BoundedBlockingQueue(int capacity) {
        queue = new LinkedList<Integer>();
        this.capacity = capacity;
    }

    public void enqueue(int element) throws InterruptedException {
        lock.lock();
        try{
            while(queue.size() == capacity)
            {
                notFull.await();
            }

            queue.offer(element);
            notEmpty.signalAll();
        } finally{
            lock.unlock();
        }
    }

    public int dequeue() throws InterruptedException {
       lock.lock();
        try{
            while(queue.size() == 0)
            {
                notEmpty.await();
            }

            int item = queue.poll();
            notFull.signalAll();
            return item;
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try{
            return queue.size();
        } finally{
            lock.unlock();
        }
    }
}

/*
For reference, the judge creates one thread per producer and consumer
along these lines. In an interview, you can write a driver like this
yourself to demonstrate the full picture:

public class Main {
    public static void main(String[] args) throws InterruptedException {
        BoundedBlockingQueue queue = new BoundedBlockingQueue(5);
        long[] totals = new long[2];

        Thread firstProducer = new Thread(() -> {
            try {
                for (int value = 1; value <= 300; value++) {
                    queue.enqueue(value);
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        });
        Thread secondProducer = new Thread(() -> {
            try {
                for (int value = 301; value <= 600; value++) {
                    queue.enqueue(value);
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        });
        Thread firstConsumer = new Thread(() -> {
            try {
                for (int count = 0; count < 300; count++) {
                    totals[0] += queue.dequeue();
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        });
        Thread secondConsumer = new Thread(() -> {
            try {
                for (int count = 0; count < 300; count++) {
                    totals[1] += queue.dequeue();
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        });

        firstProducer.start();
        secondProducer.start();
        firstConsumer.start();
        secondConsumer.start();

        firstProducer.join();
        secondProducer.join();
        firstConsumer.join();
        secondConsumer.join();

        // Every produced value from 1 to 600 is consumed exactly once,
        // so this always prints 180300.
        System.out.println(totals[0] + totals[1]);
    }
}
*/
