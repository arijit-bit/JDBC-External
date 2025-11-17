class Printer {
    private int number = 1;  // Start from 1
    private final int MAX = 15;
    private boolean isOddTurn = true; // Odd prints first

    public synchronized void printOdd() {
        while (number <= MAX) {
            while (!isOddTurn) {   // Wait if it’s not odd’s turn
                try { wait(); } catch (InterruptedException e) {}
            }

            if (number <= MAX) {
                System.out.println("Odd Thread: " + number);
                number++;
            }
            isOddTurn = false;
            notify();  // Wake up even thread
        }
    }

    public synchronized void printEven() {
        while (number <= MAX) {
            while (isOddTurn) {   // Wait if it’s not even’s turn
                try { wait(); } catch (InterruptedException e) {}
            }

            if (number <= MAX) {
                System.out.println("Even Thread: " + number);
                number++;
            }
            isOddTurn = true;
            notify();  // Wake up odd thread
        }
    }
}

public class oddEven {
    public static void main(String[] args) {

        Printer printer = new Printer();

        Thread oddThread = new Thread(() -> printer.printOdd());
        Thread evenThread = new Thread(() -> printer.printEven());

        oddThread.start();
        evenThread.start();
    }
}
