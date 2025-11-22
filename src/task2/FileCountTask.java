package task2;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.RecursiveTask;

public class FileCountTask extends RecursiveTask<Integer> {

    private final File directory;
    private final String extensionLower;

    public FileCountTask(File directory, String extensionLower) {
        this.directory = directory;
        this.extensionLower = extensionLower.toLowerCase(Locale.ROOT);
    }

    @Override
    protected Integer compute() {
        File[] files = directory.listFiles();
        if (files == null || files.length == 0) {
            return 0;
        }

        int count = 0;
        List<FileCountTask> subTasks = new ArrayList<>();

        for (File f : files) {
            if (f.isDirectory()) {
                FileCountTask subTask = new FileCountTask(f, extensionLower);
                subTask.fork(); // запускаємо підзадачу асинхронно
                subTasks.add(subTask);
            } else {
                String name = f.getName().toLowerCase(Locale.ROOT);
                if (name.endsWith(extensionLower)) {
                    count++;
                }
            }
        }

        // Додаємо результати підзадач
        for (FileCountTask task : subTasks) {
            count += task.join();
        }

        return count;
    }
}