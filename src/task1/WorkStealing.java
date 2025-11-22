package task1;

import java.util.concurrent.RecursiveTask;

public class WorkStealing extends RecursiveTask<Long> {

    private static final int THRESHOLD = 20_000; // поріг для послідовного виконання

    private final int[] array;
    private final int startEdge;
    private final int endEdge;

    public WorkStealing(int[] array, int startEdge, int endEdge) {
        this.array = array;
        this.startEdge = startEdge;
        this.endEdge = endEdge;
    }

    @Override
    protected Long compute() {
        int length = endEdge - startEdge;
        if (length <= THRESHOLD) {
            long sum = 0L;
            for (int i = startEdge; i < endEdge; i++) {
                sum += array[i] + array[i + 1];
            }
            return sum;
        } else {
            int mid = startEdge + length / 2;
            WorkStealing leftTask =
                    new WorkStealing(array, startEdge, mid);
            WorkStealing rightTask =
                    new WorkStealing(array, mid, endEdge);

            leftTask.fork();
            long rightResult = rightTask.compute();
            long leftResult = leftTask.join();

            return leftResult + rightResult;
        }
    }
}
