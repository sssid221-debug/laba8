package lab9.task1;

/**
 * Задание № 1. Два потока: подкласс Thread и поток на основе Runnable.
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {
        Thread evenThread = new EvenThread();
        Thread oddThread = new Thread(new OddRunnable(), "odd-thread");

        evenThread.start();
        oddThread.start();

        // Дожидаемся завершения, чтобы вывод main шёл после потоков
        evenThread.join();
        oddThread.join();
        System.out.println("Оба потока завершены");
    }
}
