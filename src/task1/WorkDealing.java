package task1;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class WorkDealing {
    public static long compute(int[] array, int workers) {
        if (array.length < 2) return 0L;

        int edges = array.length - 1;
        workers = Math.max(1, workers);

        ExecutorService executor = Executors.newFixedThreadPool(workers);
        List<Future<Long>> futures = new ArrayList<>();

        int chunkSize = (edges + workers - 1) / workers;

        int startEdge = 0;
        while (startEdge < edges) {
            int endEdge = Math.min(startEdge + chunkSize, edges);
            int from = startEdge;
            int to = endEdge;

            Callable<Long> task = () -> {
                long localSum = 0L;
                for (int i = from; i < to; i++) {
                    localSum += array[i] + array[i + 1];
                }
                return localSum;
            };

            futures.add(executor.submit(task));
            startEdge = endEdge;
        }

        long total = 0L;
        for (Future<Long> future : futures) {
            try {
                total += future.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Потік перервано: " + e.getMessage());
            } catch (ExecutionException e) {
                System.err.println("Помилка виконання задачі: " + e.getCause());
            }
        }

        executor.shutdown();
        return total;
    }
}
