package data_structure;

/**
 * Hàng đợi ưu tiên tự cài đặt bằng Min-Heap trên mảng 0-indexed.
 * Độ phức tạp: insert O(log n), extractMin O(log n), peek O(1).
 */
public class BinaryHeapPriorityQueue<T extends Comparable<T>> {
    private static final int DEFAULT_CAPACITY = 16; // Sức chứa mặc định ban đầu của mảng Min-Heap

    private Object[] heap; // Mảng 0-indexed lưu trữ cây nhị phân Min-Heap
    private int size;      // Số lượng phần tử hiện có trong Heap

    public BinaryHeapPriorityQueue() {
        this(DEFAULT_CAPACITY);
    }

    public BinaryHeapPriorityQueue(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.heap = new Object[initialCapacity];
        this.size = 0;
    }

    public void insert(T item) {
        // TODO: Thêm vào cuối mảng rồi gọi siftUp(size - 1)
    }

    public T extractMin() {
        // TODO: Lấy phần tử gốc heap[0], đưa phần tử cuối lên gốc rồi gọi siftDown(0)
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public T peek() {
        // TODO: Trả về heap[0]
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            heap[i] = null;
        }
        size = 0;
    }

    private void siftUp(int index) {
        // TODO: Đẩy phần tử lên khi nhỏ hơn nút cha (index - 1) / 2
    }

    private void siftDown(int index) {
        // TODO: Đẩy phần tử xuống so với 2 con 2 * index + 1 và 2 * index + 2
    }

    private void swap(int i, int j) {
        Object temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    private void resize() {
        // TODO: Nhân đôi kích thước mảng heap khi đầy
    }
}
