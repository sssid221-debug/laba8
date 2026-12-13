package lab9.task1;

/**
 * Поток-наследник {@link Thread}: выводит 5 чётных чисел.
 */
public class EvenThread extends Thread {

    private static final int COUNT = 5;

    public EvenThread() {
        super("even-thread");
    }

    @Override
    public void run() {
        for (int i = 1; i <= COUNT; i++) {
            System.out.println(getName() + ": " + (i * 2));
        }
    }
}
