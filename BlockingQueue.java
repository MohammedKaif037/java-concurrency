public class BlockingQueue<T> {

    private final Object[] items;
    private final int capacity;
    private int head = 0;
    private int tail = 0;
    private int count = 0;

    public BlockingQueue(int capacity) {
        this.capacity = capacity;
        this.items = new Object[capacity];
    }

    public synchronized void enqueue(T item) throws InterruptedException {
        while (count == capacity) {
            wait();
        }
        items[tail] = item;
        tail = (tail + 1) % capacity;
        count++;
        notifyAll();
    }

    @SuppressWarnings("unchecked")
    public synchronized T dequeue() throws InterruptedException {
        while (count == 0) {
            wait();
        }
        T item = (T) items[head];
        items[head] = null;
        head = (head + 1) % capacity;
        count--;
        notifyAll();
        return item;
    }

    public synchronized int size() {
        return count;
    }

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<Integer> queue = new BlockingQueue<>(3);

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 6; i++) {
                    queue.enqueue(i);
                    System.out.println("Produced: " + i + ", queue size: " + queue.size());
                    Thread.sleep(50);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 0; i < 6; i++) {
                    int val = queue.dequeue();
                    System.out.println("Consumed: " + val + ", queue size: " + queue.size());
                    Thread.sleep(150);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        System.out.println("Done. Final size: " + queue.size());
    }
}