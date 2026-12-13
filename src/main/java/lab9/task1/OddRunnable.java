package lab9.task1;

/**
 * Задача {@link Runnable}: выводит 5 нечётных чисел.
 */
public class OddRunnable implements Runnable {

    private static final int COUNT = 5;

    @Override
    public void run() {
        for (int i = 0; i < COUNT; i++) {
            System.out.println(Thread.currentThread().getName() + ": " + (i * 2 + 1));
        }
    }
}
