package lab9.thread;

import lab9.model.Order;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

/**
 * Склад с ограниченной FIFO-очередью заказов (задание № 2).
 * Синхронизация построена на wait()/notifyAll() на мониторе самого склада.
 */
public class ShoeWarehouse {

    /** Типы товаров, доступные на складе. */
    public static final List<String> SHOE_TYPES =
            List.of("Nike", "Adidas", "Puma", "Reebok", "New Balance");

    private final Queue<Order> orders = new ArrayDeque<>();
    private final int capacity;

    public ShoeWarehouse(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
    }

    /** Вызывается производителем: добавляет заказ, ждёт при заполненной очереди. */
    public synchronized void receiveOrder(Order order) throws InterruptedException {
        while (orders.size() == capacity) {
            System.out.println("  [" + Thread.currentThread().getName()
                    + "] очередь заполнена, ожидание...");
            wait();
        }
        orders.add(order);
        System.out.println("[" + Thread.currentThread().getName() + "] принят " + order
                + " (в очереди: " + orders.size() + ")");
        notifyAll();
    }

    /** Вызывается потребителем: извлекает заказ, ждёт при пустой очереди. */
    public synchronized Order fulfillOrder() throws InterruptedException {
        while (orders.isEmpty()) {
            System.out.println("  [" + Thread.currentThread().getName()
                    + "] очередь пуста, ожидание...");
            wait();
        }
        Order order = orders.poll();
        System.out.println("[" + Thread.currentThread().getName() + "] обработан " + order
                + " (в очереди: " + orders.size() + ")");
        notifyAll();
        return order;
    }
}
