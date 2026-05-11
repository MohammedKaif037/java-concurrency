import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

class ComplexTask {

    private final int taskId;
    private int result;

    public ComplexTask(int taskId) {
        this.taskId = taskId;
    }

    public void execute() {
        try {
            System.out.println(Thread.currentThread().getName() + " running task " + taskId);
            Thread.sleep((long) (Math.random() * 300 + 100));
            result = taskId * 10;
            System.out.println(Thread.currentThread().getName() + " finished task " + taskId + ", result=" + result);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int getResult() {
        return result;
    }
}

class ComplexTaskExecutor {

    private final int numberOfTasks;

    public ComplexTaskExecutor(int numberOfTasks) {
        this.numberOfTasks = numberOfTasks;
    }

    public void executeTasks(int numberOfTasks) {
        List<Integer> results = Collections.synchronizedList(new ArrayList<>());

        CyclicBarrier barrier = new CyclicBarrier(numberOfTasks, () -> {
            int total = 0;
            for (int r : results) {
                total += r;
            }
            System.out.println("All tasks done. Combined result: " + total);
        });

        ExecutorService executor = Executors.newFixedThreadPool(numberOfTasks);

        for (int i = 1; i <= numberOfTasks; i++) {
            ComplexTask task = new ComplexTask(i);
            executor.submit(() -> {
                task.execute();
                results.add(task.getResult());
                try {
                    barrier.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (BrokenBarrierException e) {
                    e.printStackTrace();
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

class TestComplexTaskExecutor {
    public static void main(String[] args) {
        ComplexTaskExecutor taskExecutor = new ComplexTaskExecutor(5);

        Runnable testRunnable = () -> {
            System.out.println(Thread.currentThread().getName() + " started the test.");
            taskExecutor.executeTasks(5);
            System.out.println(Thread.currentThread().getName() + " completed the test.");
        };

        Thread thread1 = new Thread(testRunnable, "TestThread-1");
        Thread thread2 = new Thread(testRunnable, "TestThread-2");

        thread1.start();
        thread2.start();

        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}