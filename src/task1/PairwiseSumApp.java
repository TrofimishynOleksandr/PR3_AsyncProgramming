package task1;

import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.ForkJoinPool;

public class PairwiseSumApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int n = readInt(scanner,
                "Введіть кількість елементів масиву (n >= 2): ",
                2, Integer.MAX_VALUE);

        int minVal = readInt(scanner,
                "Введіть мінімальне значення елементів: ",
                Integer.MIN_VALUE, Integer.MAX_VALUE);

        int maxVal = readInt(scanner,
                "Введіть максимальне значення елементів: ",
                minVal, Integer.MAX_VALUE);

        int[] array = generateArray(n, minVal, maxVal);

        System.out.println("\nЗгенерований масив:");
        System.out.println(Arrays.toString(array));

        long seqStart = System.nanoTime();
        long seqResult = sequentialPairwiseSum(array);
        long seqTime = System.nanoTime() - seqStart;
        System.out.println("\n[Послідовна версія]");
        System.out.println("Результат: " + seqResult);
        System.out.println("Час: " + (seqTime / 1_000_000.0) + " ms");

        // ---- Work Stealing (ForkJoinPool) ----
        ForkJoinPool stealingPool = new ForkJoinPool();
        WorkStealing stealingTask =
                new WorkStealing(array, 0, array.length - 1);

        long wsStart = System.nanoTime();
        long wsResult = stealingPool.invoke(stealingTask);
        long wsTime = System.nanoTime() - wsStart;

        System.out.println("\n[Work Stealing версія (ForkJoinPool)]");
        System.out.println("Результат: " + wsResult);
        System.out.println("Час: " + (wsTime / 1_000_000.0) + " ms");

        // ---- Work Dealing (Fixed Thread Pool + ExecutorService) ----
        int parallelism = Runtime.getRuntime().availableProcessors();
        long wdStart = System.nanoTime();
        long wdResult = WorkDealing.compute(array, parallelism);
        long wdTime = System.nanoTime() - wdStart;

        System.out.println("\n[Work Dealing версія (FixedThreadPool)]");
        System.out.println("Кількість потоків: " + parallelism);
        System.out.println("Результат: " + wdResult);
        System.out.println("Час: " + (wdTime / 1_000_000.0) + " ms");

        // ---- Перевірка коректності ----
        if (seqResult == wsResult && seqResult == wdResult) {
            System.out.println("\nВСІ ТРИ РЕЗУЛЬТАТИ СПІВПАДАЮТЬ");
        } else {
            System.out.println("\nУВАГА: результати відрізняються");
        }

        scanner.close();
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextInt()) {
                System.out.println("Помилка: введіть ціле число.");
                scanner.next(); // очистити некоректний ввід
                continue;
            }
            int val = scanner.nextInt();
            if (val < min || val > max) {
                System.out.println("Помилка: число має бути у діапазоні [" + min + "; " + max + "].");
                continue;
            }
            return val;
        }
    }

    private static int[] generateArray(int n, int minVal, int maxVal) {
        Random rnd = new Random();
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = minVal + rnd.nextInt(maxVal - minVal + 1);
        }
        return arr;
    }

    private static long sequentialPairwiseSum(int[] arr) {
        if (arr.length < 2) return 0L;
        long sum = 0L;
        for (int i = 0; i < arr.length - 1; i++) {
            sum += arr[i] + arr[i + 1];
        }
        return sum;
    }
}