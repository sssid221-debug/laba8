package lab9.thread;

import lab9.model.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Задание № 2. Producer–Consumer на ручных потоках.
 * n = 20 заказов, 4 потребителя по 5 заказов каждый.
 */
public class Main {

    private static final int QUEUE_CAPACITY = 5;
    private static final int ORDERS_PER_CONSUMER = 5;
    private static final int CONSUMERS = 4;
    private static final int TOTAL_ORDERS = ORDERS_PER_CONSUMER * CONSUMERS;
    private static final long PROCESSING_MS = 50;

    public static void main(String[] args) throws InterruptedException {
        ShoeWarehouse warehouse = new ShoeWarehouse(QUEUE_CAPACITY);
        List<Thread> threads = new ArrayList<>();

        Thread producer = new Thread(() -> {
            try {
                for (int id = 1; id <= TOTAL_ORDERS; id++) {
                    warehouse.receiveOrder(randomOrder(id));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "producer");
        threads.add(producer);

        for (int i = 1; i <= CONSUMERS; i++) {
            threads.add(new Thread(() -> {
                try {
                    for (int j = 0; j < ORDERS_PER_CONSUMER; j++) {
                        warehouse.fulfillOrder();
                        Thread.sleep(PROCESSING_MS); // имитация упаковки вне монитора
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "consumer-" + i));
        }

        threads.forEach(Thread::start);
        for (Thread t : threads) {
            t.join();
        }
        System.out.println("Все " + TOTAL_ORDERS + " заказов обработаны");
    }

    static Order randomOrder(int id) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        String type = ShoeWarehouse.SHOE_TYPES.get(rnd.nextInt(ShoeWarehouse.SHOE_TYPES.size()));
        return new Order(id, type, rnd.nextInt(1, 11));
    }
}
