package lab9.executor;

import lab9.model.Order;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Склад с ограниченной FIFO-очередью и собственным пулом потоков для обработки заказов
 * (задание № 3). Пул обработки отделён от пула отправки заказов в {@code Main},
 * поэтому потребители, ждущие заказов, не могут занять потоки производителей
 * (и наоборот), и взаимной блокировки пулов не возникает.
 */
public class ShoeWarehouse implements AutoCloseable {

    /** Типы товаров, доступные на складе. */
    public static final List<String> SHOE_TYPES =
            List.of("Nike", "Adidas", "Puma", "Reebok", "New Balance");

    private static final long PROCESSING_MS = 50;

    private final Queue<Order> orders = new ArrayDeque<>();
    private final int capacity;
    private final ExecutorService processingPool;

    public ShoeWarehouse(int capacity, int processingThreads) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
        this.processingPool = Executors.newFixedThreadPool(processingThreads);
    }

    /** Добавляет заказ в очередь, ждёт при заполненной очереди. */
    public synchronized void receiveOrder(Order order) throws InterruptedException {
        while (orders.size() == capacity) {
            wait();
        }
        orders.add(order);
        System.out.println("[" + Thread.currentThread().getName() + "] принят " + order
                + " (в очереди: " + orders.size() + ")");
        notifyAll();
    }

    /** Извлекает заказ из очереди, ждёт при пустой очереди. */
    public Order fulfillOrder() throws InterruptedException {
        Order order;
        synchronized (this) {
            while (orders.isEmpty()) {
                wait();
            }
            order = orders.poll();
            System.out.println("[" + Thread.currentThread().getName() + "] взят " + order
                    + " (в очереди: " + orders.size() + ")");
            notifyAll();
        }
        Thread.sleep(PROCESSING_MS); // имитация упаковки вне монитора
        return order;
    }

    /** Отправляет обработку одного заказа в пул склада. */
    public Future<Order> submitFulfillment() {
        return processingPool.submit(this::fulfillOrder);
    }

    /** Завершает пул обработки: ждёт уже отправленные задачи. */
    @Override
    public void close() {
        processingPool.shutdown();
        try {
            if (!processingPool.awaitTermination(30, TimeUnit.SECONDS)) {
                processingPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            processingPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
