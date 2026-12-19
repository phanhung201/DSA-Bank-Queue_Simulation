package data_structure;

/**
 * Hàng đợi vòng (FIFO) tự cài đặt trên mảng, tự động mở rộng khi đầy.
 * Độ phức tạp: enqueue O(1) (amortized), dequeue O(1), peek O(1), isEmpty/size O(1), clear O(n).
 */
public class CircularQueue<T> {

    private Object[] data;
    private int front;
    private int next;
    private int size;

    // Hàm khởi tạo với capacity là input
    public CircularQueue(int inputCapacity) {
        if (inputCapacity <= 0)
            throw new IllegalArgumentException("Capacity must be positive");

        this.data = new Object[inputCapacity];
        this.front = 0;
        this.next = 0;
        this.size = 0;
    }

    // Chèn input vào vị trí cuối
    public void enqueue(T input) {
        if (this.size == data.length)
            resize();

        data[this.next] = input;
        this.next = (this.next + 1) % data.length;
        this.size++;
    }

    // Lấy và xóa data ở vị trí đầu của queue
    public T dequeue() {
        if (this.size == 0)
            return null;

        Object result = data[this.front];
        data[this.front] = null;

        this.front = (this.front + 1) % data.length;
        this.size -= 1;
        return (T) result;
    }

    // Trả về giá trị ở đầu queue
    public T peek() {
        Object result = (this.size == 0) ? null : data[this.front];
        return (T) result;
    }

    public boolean isEmpty() {
        return this.size == 0;
    }

    public int size() {
        return this.size;
    }

    // Xóa toàn bộ queue
    public void clear() {
        for (int index = 0; index < data.length; index++) {
            data[index] = null;
        }
        this.front = 0;
        this.next = 0;
        this.size = 0;
    }

    private void resize() {
        Object[] newData = new Object[data.length * 2];
        for (int index = 0; index < size; index++)
            newData[index] = data[(front + index) % data.length];

        this.data = newData;
        this.front = 0;
        this.next = this.size;
    }
}
