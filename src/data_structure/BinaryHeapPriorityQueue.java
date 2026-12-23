package data_structure;

/**
 * Hàng đợi ưu tiên tự cài đặt bằng Min-Heap trên mảng 0-indexed.
 * Độ phức tạp: insert O(log n), extractMin O(log n), peek O(1).
 */
/*
 * (Comparable<T>) heap[right]).compareTo((T) heap[left]) < 0
 * Kiểm tra xem heap tại right có bé hơn heap tại left hay không
 * Chỉ là interface, cần ép kiểu để sử dụng
 * -> Để so sánh được thì hàm compareTo ở QueueTicket.java
 */

public class BinaryHeapPriorityQueue<T extends Comparable<T>> {
    private static final int DEFAULT_CAPACITY = 16;
    private Object[] heap;
    private int size;

    public BinaryHeapPriorityQueue(int inputCapacity) {
        if (inputCapacity <= 0)
            throw new IllegalArgumentException("Capacity must be positive");
        this.heap = new Object[inputCapacity];
        this.size = 0;
    }

    public BinaryHeapPriorityQueue() {
        this(DEFAULT_CAPACITY);
    }

    public void insert(T input) {
        if (this.size == heap.length)
            resize();

        heap[size] = input;
        int index = this.size;
        while (index > 0 && ((Comparable<T>) heap[index]).compareTo((T) heap[(index - 1) / 2]) < 0) {
            swap(index, (index - 1) / 2);
            index = (index - 1) / 2;
        }
        size++;
    }

    public T extractMin() {
        if (isEmpty())
            return null;

        Object temp = heap[0];
        heap[0] = heap[--this.size];
        heap[this.size] = null;

        int index = 0;
        while (true) {
            int saveIndex = index;
            int left = 2 * index + 1;
            int right = 2 * index + 2;

            if (left < this.size && ((Comparable<T>) heap[left]).compareTo((T) heap[saveIndex]) < 0) {
                saveIndex = left;
            }

            if (right < this.size && ((Comparable<T>) heap[right]).compareTo((T) heap[saveIndex]) < 0) {
                saveIndex = right;
            }

            if (saveIndex == index)
                break;
            swap(index, saveIndex);
            index = saveIndex;
        }
        return (T) temp;

    }

    public T peek() {
        if (this.size == 0)
            return null;
        return (T) heap[0];
    }

    public boolean isEmpty() {
        return this.size == 0;
    }

    public int size() {
        return this.size;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            heap[i] = null;
        }
        size = 0;
    }

    private void swap(int i, int j) {
        Object temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    private void resize() {
        Object[] newData = new Object[heap.length * 2];
        for (int index = 0; index < heap.length; index++)
            newData[index] = heap[index];

        heap = newData;
    }
}
