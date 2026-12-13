package lab9.executor;

import lab9.model.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * Задание № 3. Producer–Consumer на ExecutorService.
 * Пул в main отправляет заказы на склад, пул внутри ShoeWarehouse их обрабатывает.
 */
public class Main {

    private static final int QUEUE_CAPACITY = 5;
    private static final int TOTAL_ORDERS = 20;
    private static final int SUBMIT_THREADS = 2;
    private static final int PROCESSING_THREADS = 4;

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        ExecutorService submitPool = Executors.newFixedThreadPool(SUBMIT_THREADS);

        try (ShoeWarehouse warehouse = new ShoeWarehouse(QUEUE_CAPACITY, PROCESSING_THREADS)) {
            // Ровно TOTAL_ORDERS задач обработки: на каждый заказ по одной задаче.
            List<Future<Order>> processed = new ArrayList<>();
            for (int i = 0; i < TOTAL_ORDERS; i++) {
                processed.add(warehouse.submitFulfillment());
            }

            // Отправка заказов на склад во втором пуле.
            List<Future<Void>> submitted = new ArrayList<>();
            for (int id = 1; id <= TOTAL_ORDERS; id++) {
                Order order = randomOrder(id);
                submitted.add(submitPool.submit(() -> {
                    warehouse.receiveOrder(order);
                    return null;
                }));
            }

            for (Future<Void> f : submitted) {
                f.get();
            }
            for (Future<Order> f : processed) {
                f.get();
            }
            System.out.println("Все " + TOTAL_ORDERS + " заказов обработаны");
        } finally {
            submitPool.shutdown();
            if (!submitPool.awaitTermination(30, TimeUnit.SECONDS)) {
                submitPool.shutdownNow();
            }
        }
    }

    private static Order randomOrder(int id) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        String type = ShoeWarehouse.SHOE_TYPES.get(rnd.nextInt(ShoeWarehouse.SHOE_TYPES.size()));
        return new Order(id, type, rnd.nextInt(1, 11));
    }
}
