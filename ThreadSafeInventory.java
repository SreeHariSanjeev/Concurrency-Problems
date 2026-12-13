class ThreadSafeInventory {
    private int stock = 0;
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final ReentrantReadWriteLock.ReadLock rlock = rwLock.readLock();
    private final ReentrantReadWriteLock.WriteLock lock = rwLock.writeLock();
    public ThreadSafeInventory(int initialStock) {
        stock = initialStock;
    }

    public boolean tryPurchase(int quantity, Runnable onPurchased) {
        lock.lock();
        try{
            if(stock < quantity)
            {
                return false;
            }
            stock -= quantity;
        }
        finally
        {
            lock.unlock();
        }
        onPurchased.run();
        return true;
    }

    public void restock(int quantity) {
        lock.lock();
        try{
            stock += quantity;
        }
        finally{
            lock.unlock();
        }
    }

    public int available() {
        rlock.lock();
        try{
            return stock;
        } finally{
            rlock.unlock();
        }
        
    }
}
