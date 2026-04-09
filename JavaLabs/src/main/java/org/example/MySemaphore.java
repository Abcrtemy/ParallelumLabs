package org.example;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class MySemaphore extends Semaphore {

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition permitsAvailable = lock.newCondition();
    private int permits;

    public MySemaphore(int initialPermits) {
        super(initialPermits);
        this.permits = initialPermits;
    }

    @Override
    public void acquire() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            // Ждём, пока не освободится хотя бы один пермит
            while (permits == 0) {
                permitsAvailable.await();
            }
            permits--;
            System.out.printf("  [МойСемафор] захвачен потоком %s  (осталось разрешений: %d)%n",
                    Thread.currentThread().getName(), permits);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void release() {
        lock.lock();
        try {
            permits++;
            System.out.printf("  [МойСемафор] освобождён потоком %s  (осталось разрешений: %d)%n",
                    Thread.currentThread().getName(), permits);
            // Будим один поток, который ждёт пермита
            permitsAvailable.signal();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int availablePermits() {
        lock.lock();
        try {
            return permits;
        } finally {
            lock.unlock();
        }
    }
}