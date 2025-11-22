package task2;

import java.io.File;
import java.util.Locale;
import java.util.Scanner;
import java.util.concurrent.ForkJoinPool;

public class FileFormatCounterApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Введіть шлях до директорії: ");
        String dirPath = scanner.nextLine().trim();

        File root = new File(dirPath);
        if (!root.exists() || !root.isDirectory()) {
            System.out.println("Помилка: вказаний шлях не існує або не є директорією.");
            return;
        }

        System.out.print("Введіть потрібний формат файлів (наприклад, pdf або .pdf): ");
        String extInput = scanner.nextLine().trim().toLowerCase(Locale.ROOT);

        if (extInput.isEmpty()) {
            System.out.println("Помилка: розширення не може бути порожнім.");
            return;
        }

        String normalizedExt = extInput.startsWith(".") ? extInput : "." + extInput;

        ForkJoinPool pool = new ForkJoinPool();

        long start = System.nanoTime();
        FileCountTask rootTask = new FileCountTask(root, normalizedExt);
        int count = pool.invoke(rootTask);
        long time = System.nanoTime() - start;

        System.out.println("\nКількість файлів з розширенням '" + normalizedExt + "': " + count);
        System.out.println("Час виконання: " + (time / 1_000_000.0) + " ms");

        scanner.close();
    }
}