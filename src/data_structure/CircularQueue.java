package data_structure;

/**
 * Hàng đợi vòng (Circular Queue) tự cài đặt bằng mảng vòng.
 * Độ phức tạp: enqueue O(1) amortized, dequeue O(1), peek O(1).
 */
public class CircularQueue<T> {

    private Object[] data; // Mảng vòng lưu trữ các phần tử trong hàng đợi
    private int front; // Chỉ số của phần tử đầu hàng đợi (vị trí sẽ dequeue)
    private int next; // Chỉ số vị trí trống tiếp theo ở cuối hàng đợi (vị trí sẽ enqueue)
    private int size; // Số lượng phần tử hiện có trong hàng đợi

    public CircularQueue(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.data = new Object[initialCapacity];
        this.front = 0;
        this.next = 0;
        this.size = 0;
    }

    public void enqueue(T item) {
        // TODO: Triển khai thêm phần tử vào cuối hàng đợi vòng, gọi resize() khi đầy
    }

    public T dequeue() {
        // TODO: Triển khai lấy và xóa phần tử tại front
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public T peek() {
        // TODO: Triển khai xem phần tử tại front
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void clear() {
        for (int i = 0; i < data.length; i++) {
            data[i] = null;
        }
        front = 0;
        next = 0;
        size = 0;
    }

    private void resize() {
        // TODO: Nhân đôi kích thước mảng và chép lại phần tử theo thứ tự từ front
    }
}
