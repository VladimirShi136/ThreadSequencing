package com.thread.sequencing;

public class Main {
    private static int currentNumber = 1;
    private static boolean isIncreasing = true;
    private static boolean isThread1Turn = true;
    private static final Object monitor = new Object();

    public static void main(String[] args) throws InterruptedException {
        Thread thread1 = new Thread(new NumberPrinter("Поток 1", true));
        Thread thread2 = new Thread(new NumberPrinter("Поток 2", false));

        thread1.start();
        thread2.start();

        Thread.sleep(2000);

        thread1.interrupt();
        thread2.interrupt();

        thread1.join();
        thread2.join();
        System.out.println("Программа завершена");
    }

    static class NumberPrinter implements Runnable {
        private final String name;
        private final boolean isThread1;

        public NumberPrinter(String name, boolean isThread1) {
            this.name = name;
            this.isThread1 = isThread1;
        }

        @Override
        public void run() {
            while (!Thread.currentThread().isInterrupted()) {
                synchronized (monitor) {
                    while (isThread1Turn != isThread1) {
                        try {
                            monitor.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }

                    // ПЕЧАТАЕМ ТЕКУЩЕЕ ЧИСЛО
                    System.out.println(name + ": " + currentNumber);

                    // МЕНЯЕМ ЧИСЛО ТОЛЬКО ПОСЛЕ ТОГО, КАК ОБА ПОТОКА ЕГО НАПЕЧАТАЛИ.
                    // Переключаем очередь на другой поток
                    isThread1Turn = !isThread1Turn;

                    // Если очередь переключилась на Поток 1 - значит, оба потока напечатали
                    // Теперь можно менять число
                    if (isThread1Turn) { // Сейчас очередь Потока 1, значит Поток 2 уже напечатал.
                        // Меняем число
                        if (isIncreasing) {
                            currentNumber++;
                            if (currentNumber > 10) {
                                currentNumber = 9;
                                isIncreasing = false;
                            }
                        } else {
                            currentNumber--;
                            if (currentNumber < 1) {
                                currentNumber = 2;
                                isIncreasing = true;
                            }
                        }
                    }

                    monitor.notifyAll();
                }
            }
        }
    }
}