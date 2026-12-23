package benchmark;

import data_structure.BinaryHeapPriorityQueue;
import data_structure.CircularQueue;
import model.CustomerType;
import model.QueueTicket;
import model.TransactionType;
import simulation.BankSimulationEngine;
import simulation.CustomerGenerator;
import simulation.SimulationStats;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Đo thực nghiệm hiệu năng các cấu trúc dữ liệu để đối chiếu với độ phức tạp lý thuyết trong báo cáo.
 * Có thể chạy trực tiếp qua {@code java -cp out benchmark.DsBenchmark} hoặc chọn mục 5 trong {@code ui.ConsoleApp}.
 */
public class DsBenchmark {
    private static final int[] TEST_SIZES = {1_000, 10_000, 50_000, 100_000}; // Các kích thước dữ liệu đầu vào
    private static final int WARMUP_RUNS = 2;      // Số lần chạy làm nóng JVM trước khi bắt đầu bấm giờ đo
    private static final int MEASURE_RUNS = 3;     // Số lần chạy đo chính thức để lấy thời gian trung bình
    private static final int INITIAL_CAPACITY = 16; // Dung lượng khởi tạo thống nhất (có kích hoạt resize)
    private static final long RANDOM_SEED = 42L;   // Seed cố định để kết quả có thể tái lập

    // Tham số mặc định cho bài đo mở rộng quy mô mô phỏng
    private static final int SIM_OPEN_MINUTE = 0;
    private static final int SIM_CLOSING_MINUTE = 480;     // 8 giờ làm việc (08:00 - 16:00)
    private static final double SIM_PRIORITY_RATIO = 0.25; // 25% khách ưu tiên (10% COMPANY, 15% VIP)
    private static final int SIM_NUM_TELLERS = 10;         // Số quầy cố định khi đo scaling

    // Biến volatile ngăn trình biên dịch JIT loại bỏ vòng lặp khi không dùng kết quả (dead-code elimination)
    private static volatile long blackhole;

    public static void main(String[] args) {
        runAll();
    }

    public static void runAll() {
        System.out.println("==============================================================================================");
        System.out.println("  BENCHMARK ĐO THỰC NGHIỆM CẤU TRÚC DỮ LIỆU & MÔ PHỎNG HÀNG ĐỢI NGÂN HÀNG");
        System.out.printf("  Cấu hình: warmup=%d lần, measure=%d lần (lấy TB), initialCapacity=%d, seed=%d%n",
                WARMUP_RUNS, MEASURE_RUNS, INITIAL_CAPACITY, RANDOM_SEED);
        System.out.println("==============================================================================================");

        benchmarkQueueComparison();
        benchmarkPriorityQueueComparison();
        benchmarkSimulationScaling();
    }

    /**
     * Bài 1: So sánh CircularQueue (enqueue O(1) amortized, dequeue O(1))
     * với ArrayList (add O(1) amortized, remove(0) O(n) -> tổng O(n^2)).
     */
    public static void benchmarkQueueComparison() {
        printSectionHeader(
                "1. SO SÁNH FIFO QUEUE: CircularQueue O(1) vs ArrayList.remove(0) O(n)",
                "Thao tác mỗi lượt: enqueue/add n vé -> dequeue/remove(0) đến khi rỗng (cùng initialCapacity = " + INITIAL_CAPACITY + ")"
        );
        System.out.printf("%-10s | %11s | %11s | %11s | %11s | %11s | %11s | %9s | %7s%n",
                "n",
                "CQ Enq(ms)", "CQ Deq(ms)", "CQ Sum(ms)",
                "AL Add(ms)", "AL Rm0(ms)", "AL Sum(ms)",
                "Tăng tốc", "Khớp");
        System.out.println("-----------+-------------+-------------+-------------+-------------+-------------+-------------+-----------+--------");

        for (int size : TEST_SIZES) {
            QueueTicket[] input = generateTickets(size, RANDOM_SEED).toArray(new QueueTicket[0]);

            // Làm nóng JVM trước khi đo chính thức
            for (int w = 0; w < WARMUP_RUNS; w++) {
                runCircularQueueOnce(input);
                runArrayListQueueOnce(input);
            }

            long cqEnqSum = 0;
            long cqDeqSum = 0;
            long alAddSum = 0;
            long alRemSum = 0;
            boolean orderMatched = true;

            for (int r = 0; r < MEASURE_RUNS; r++) {
                TimedResult cqResult = runCircularQueueOnce(input);
                TimedResult alResult = runArrayListQueueOnce(input);

                cqEnqSum += cqResult.insertNanos;
                cqDeqSum += cqResult.removeNanos;
                alAddSum += alResult.insertNanos;
                alRemSum += alResult.removeNanos;

                if (cqResult.checksum != alResult.checksum || cqResult.removedCount != input.length
                        || alResult.removedCount != input.length) {
                    orderMatched = false;
                }
            }

            double cqEnqMs = toMillis(cqEnqSum / (double) MEASURE_RUNS);
            double cqDeqMs = toMillis(cqDeqSum / (double) MEASURE_RUNS);
            double cqTotalMs = cqEnqMs + cqDeqMs;

            double alAddMs = toMillis(alAddSum / (double) MEASURE_RUNS);
            double alRemMs = toMillis(alRemSum / (double) MEASURE_RUNS);
            double alTotalMs = alAddMs + alRemMs;

            System.out.printf("%,10d | %11.3f | %11.3f | %11.3f | %11.3f | %11.3f | %11.3f | %9s | %7s%n",
                    size,
                    cqEnqMs, cqDeqMs, cqTotalMs,
                    alAddMs, alRemMs, alTotalMs,
                    formatSpeedup(alTotalMs, cqTotalMs),
                    orderMatched ? "OK" : "LỆCH");
        }
    }

    /**
     * Bài 2: So sánh BinaryHeapPriorityQueue (insert/extractMin O(log n) -> tổng O(n log n))
     * với mảng thường chưa sắp xếp (insert O(1) amortized, extractMin O(n) -> tổng O(n^2)).
     */
    public static void benchmarkPriorityQueueComparison() {
        printSectionHeader(
                "2. SO SÁNH PRIORITY QUEUE: BinaryHeapPriorityQueue O(log n) vs Mảng thường O(n)",
                "Thao tác mỗi lượt: insert n QueueTicket (trộn COMPANY/VIP/PERSONAL) -> extractMin đến khi rỗng"
        );
        System.out.printf("%-10s | %11s | %11s | %11s | %11s | %11s | %11s | %9s | %7s%n",
                "n",
                "HP Ins(ms)", "HP Ext(ms)", "HP Sum(ms)",
                "AR Ins(ms)", "AR Ext(ms)", "AR Sum(ms)",
                "Tăng tốc", "Khớp");
        System.out.println("-----------+-------------+-------------+-------------+-------------+-------------+-------------+-----------+--------");

        for (int size : TEST_SIZES) {
            QueueTicket[] input = generateTickets(size, RANDOM_SEED).toArray(new QueueTicket[0]);

            // Làm nóng JVM trước khi đo chính thức
            for (int w = 0; w < WARMUP_RUNS; w++) {
                runBinaryHeapOnce(input);
                runUnsortedArrayPqOnce(input);
            }

            long hpInsSum = 0;
            long hpExtSum = 0;
            long arInsSum = 0;
            long arExtSum = 0;
            boolean orderMatched = true;

            for (int r = 0; r < MEASURE_RUNS; r++) {
                TimedResult hpResult = runBinaryHeapOnce(input);
                TimedResult arResult = runUnsortedArrayPqOnce(input);

                hpInsSum += hpResult.insertNanos;
                hpExtSum += hpResult.removeNanos;
                arInsSum += arResult.insertNanos;
                arExtSum += arResult.removeNanos;

                if (hpResult.checksum != arResult.checksum || hpResult.removedCount != input.length
                        || arResult.removedCount != input.length) {
                    orderMatched = false;
                }
            }

            double hpInsMs = toMillis(hpInsSum / (double) MEASURE_RUNS);
            double hpExtMs = toMillis(hpExtSum / (double) MEASURE_RUNS);
            double hpTotalMs = hpInsMs + hpExtMs;

            double arInsMs = toMillis(arInsSum / (double) MEASURE_RUNS);
            double arExtMs = toMillis(arExtSum / (double) MEASURE_RUNS);
            double arTotalMs = arInsMs + arExtMs;

            System.out.printf("%,10d | %11.3f | %11.3f | %11.3f | %11.3f | %11.3f | %11.3f | %9s | %7s%n",
                    size,
                    hpInsMs, hpExtMs, hpTotalMs,
                    arInsMs, arExtMs, arTotalMs,
                    formatSpeedup(arTotalMs, hpTotalMs),
                    orderMatched ? "OK" : "LỆCH");
        }
    }

    /**
     * Bài 3: Đo khả năng mở rộng (scaling) của BankSimulationEngine.run() khi số lượng khách tăng dần.
     */
    public static void benchmarkSimulationScaling() {
        printSectionHeader(
                "3. ĐO KHẢ NĂNG MỞ RỘNG MÔ PHỎNG: BankSimulationEngine.run()",
                String.format("Cấu hình: numTellers=%d, openMinute=%d, closingMinute=%d, priorityRatio=%.0f%%",
                        SIM_NUM_TELLERS, SIM_OPEN_MINUTE, SIM_CLOSING_MINUTE, SIM_PRIORITY_RATIO * 100)
        );

        CustomerGenerator generator = new CustomerGenerator(SIM_OPEN_MINUTE, SIM_CLOSING_MINUTE, SIM_PRIORITY_RATIO);
        BankSimulationEngine engine = new BankSimulationEngine();

        // Kiểm tra trước xem CustomerGenerator.generateDay() đã có dữ liệu chưa để thông báo một lần duy nhất
        boolean useFallbackGenerator = generator.generateDay(10, RANDOM_SEED).isEmpty();
        if (useFallbackGenerator) {
            System.out.println("[Lưu ý] CustomerGenerator.generateDay() đang trả về rỗng -> tạm dùng bộ sinh dữ liệu nội bộ trong DsBenchmark.");
        }

        System.out.printf("%-10s | %10s | %14s | %14s | %14s | %12s%n",
                "n", "Số quầy", "Thời gian(ms)", "Phút kết thúc", "Chờ TB(phút)", "Đã phục vụ");
        System.out.println("-----------+------------+----------------+----------------+----------------+-------------");

        for (int size : TEST_SIZES) {
            List<QueueTicket> tickets = useFallbackGenerator
                    ? generateTickets(size, RANDOM_SEED)
                    : generator.generateDay(size, RANDOM_SEED);

            try {
                // Làm nóng JVM trước khi đo chính thức
                for (int w = 0; w < WARMUP_RUNS; w++) {
                    SimulationStats warmupStats = engine.run(tickets, SIM_NUM_TELLERS, SIM_CLOSING_MINUTE);
                    blackhole = warmupStats != null ? warmupStats.getTotalServed() : 0L;
                }

                long totalNanos = 0;
                SimulationStats lastStats = null;

                for (int r = 0; r < MEASURE_RUNS; r++) {
                    long start = System.nanoTime();
                    lastStats = engine.run(tickets, SIM_NUM_TELLERS, SIM_CLOSING_MINUTE);
                    long elapsed = System.nanoTime() - start;

                    totalNanos += elapsed;
                    blackhole = lastStats != null ? lastStats.getTotalServed() : 0L;
                }

                double avgMs = toMillis(totalNanos / (double) MEASURE_RUNS);
                int endMinute = lastStats != null ? lastStats.getActualEndMinute() : -1;
                double avgWait = lastStats != null ? lastStats.getAvgWaitTime() : -1.0;
                int totalServed = lastStats != null ? lastStats.getTotalServed() : -1;

                System.out.printf("%,10d | %10d | %14.3f | %,14d | %14.2f | %,12d%n",
                        size, SIM_NUM_TELLERS, avgMs, endMinute, avgWait, totalServed);
            } catch (UnsupportedOperationException ex) {
                System.out.println("[BỎ QUA] BankSimulationEngine.run() chưa được cài đặt: " + ex.getMessage());
                System.out.println("         Hãy hoàn thiện BankSimulationEngine.java rồi chạy lại để thu thập số liệu bài 3.");
                return;
            }
        }
    }

    private static TimedResult runCircularQueueOnce(QueueTicket[] input) {
        CircularQueue<QueueTicket> queue = new CircularQueue<>(INITIAL_CAPACITY);

        long startInsert = System.nanoTime();
        for (QueueTicket ticket : input) {
            queue.enqueue(ticket);
        }
        long insertNanos = System.nanoTime() - startInsert;

        long checksum = 1L;
        int removedCount = 0;

        long startRemove = System.nanoTime();
        while (!queue.isEmpty()) {
            QueueTicket ticket = queue.dequeue();
            checksum = checksum * 31L + ticket.getTicketId();
            removedCount++;
        }
        long removeNanos = System.nanoTime() - startRemove;

        blackhole = checksum;
        return new TimedResult(insertNanos, removeNanos, checksum, removedCount);
    }

    private static TimedResult runArrayListQueueOnce(QueueTicket[] input) {
        List<QueueTicket> list = new ArrayList<>(INITIAL_CAPACITY);

        long startInsert = System.nanoTime();
        for (QueueTicket ticket : input) {
            list.add(ticket);
        }
        long insertNanos = System.nanoTime() - startInsert;

        long checksum = 1L;
        int removedCount = 0;

        long startRemove = System.nanoTime();
        while (!list.isEmpty()) {
            QueueTicket ticket = list.remove(0);
            checksum = checksum * 31L + ticket.getTicketId();
            removedCount++;
        }
        long removeNanos = System.nanoTime() - startRemove;

        blackhole = checksum;
        return new TimedResult(insertNanos, removeNanos, checksum, removedCount);
    }

    private static TimedResult runBinaryHeapOnce(QueueTicket[] input) {
        BinaryHeapPriorityQueue<QueueTicket> heap = new BinaryHeapPriorityQueue<>(INITIAL_CAPACITY);

        long startInsert = System.nanoTime();
        for (QueueTicket ticket : input) {
            heap.insert(ticket);
        }
        long insertNanos = System.nanoTime() - startInsert;

        long checksum = 1L;
        int removedCount = 0;

        long startRemove = System.nanoTime();
        while (!heap.isEmpty()) {
            QueueTicket ticket = heap.extractMin();
            checksum = checksum * 31L + ticket.getTicketId();
            removedCount++;
        }
        long removeNanos = System.nanoTime() - startRemove;

        blackhole = checksum;
        return new TimedResult(insertNanos, removeNanos, checksum, removedCount);
    }

    private static TimedResult runUnsortedArrayPqOnce(QueueTicket[] input) {
        UnsortedArrayPriorityQueue<QueueTicket> arrayPq = new UnsortedArrayPriorityQueue<>(INITIAL_CAPACITY);

        long startInsert = System.nanoTime();
        for (QueueTicket ticket : input) {
            arrayPq.insert(ticket);
        }
        long insertNanos = System.nanoTime() - startInsert;

        long checksum = 1L;
        int removedCount = 0;

        long startRemove = System.nanoTime();
        while (!arrayPq.isEmpty()) {
            QueueTicket ticket = arrayPq.extractMin();
            checksum = checksum * 31L + ticket.getTicketId();
            removedCount++;
        }
        long removeNanos = System.nanoTime() - startRemove;

        blackhole = checksum;
        return new TimedResult(insertNanos, removeNanos, checksum, removedCount);
    }

    /**
     * Sinh danh sách QueueTicket cố định theo seed, sắp xếp tăng dần theo arrivalMinute rồi ticketId.
     * Tạo sẵn bên ngoài vùng bấm giờ để không làm sai lệch thời gian thao tác của CTDL.
     */
    private static List<QueueTicket> generateTickets(int count, long seed) {
        Random random = new Random(seed);
        TransactionType[] transactionTypes = TransactionType.values();
        int durationSpan = Math.max(1, SIM_CLOSING_MINUTE - SIM_OPEN_MINUTE);
        List<QueueTicket> tickets = new ArrayList<>(count);

        for (int i = 1; i <= count; i++) {
            double roll = random.nextDouble();
            CustomerType customerType;
            if (roll < 0.10) {
                customerType = CustomerType.COMPANY;   // 10% ưu tiên mức 1
            } else if (roll < SIM_PRIORITY_RATIO) {
                customerType = CustomerType.VIP;       // 15% ưu tiên mức 2
            } else {
                customerType = CustomerType.PERSONAL;  // 75% khách thường mức 99
            }

            TransactionType transactionType = transactionTypes[random.nextInt(transactionTypes.length)];
            int arrivalMinute = SIM_OPEN_MINUTE + random.nextInt(durationSpan);
            int serviceDuration = transactionType.randomDuration(random);

            tickets.add(new QueueTicket(
                    i,
                    "Khach " + i,
                    null,
                    customerType,
                    customerType.getDefaultPriorityLevel(),
                    transactionType,
                    arrivalMinute,
                    serviceDuration
            ));
        }

        tickets.sort(Comparator.comparingInt(QueueTicket::getArrivalMinute)
                .thenComparingInt(QueueTicket::getTicketId));
        return tickets;
    }

    private static void printSectionHeader(String title, String subtitle) {
        System.out.println();
        System.out.println(title);
        System.out.println("  " + subtitle);
        System.out.println();
    }

    private static double toMillis(double nanos) {
        return nanos / 1_000_000.0;
    }

    private static String formatSpeedup(double baselineMs, double fastMs) {
        if (fastMs <= 0.0) {
            return "∞";
        }
        return String.format("%.1fx", baselineMs / fastMs);
    }

    /**
     * Kết quả thời gian và mã kiểm tra của một lượt chạy benchmark.
     */
    private static class TimedResult {
        final long insertNanos;
        final long removeNanos;
        final long checksum;
        final int removedCount;

        TimedResult(long insertNanos, long removeNanos, long checksum, int removedCount) {
            this.insertNanos = insertNanos;
            this.removeNanos = removeNanos;
            this.checksum = checksum;
            this.removedCount = removedCount;
        }
    }

    /**
     * Hàng đợi ưu tiên cài đặt đối chứng bằng mảng thường chưa sắp xếp:
     * insert O(1) amortized, extractMin O(n) (duyệt tuyến tính tìm phần tử nhỏ nhất).
     */
    private static class UnsortedArrayPriorityQueue<T extends Comparable<T>> {
        private Object[] data;
        private int size;

        UnsortedArrayPriorityQueue(int initialCapacity) {
            if (initialCapacity <= 0) {
                throw new IllegalArgumentException("Capacity must be positive");
            }
            this.data = new Object[initialCapacity];
            this.size = 0;
        }

        void insert(T item) {
            if (size == data.length) {
                resize();
            }
            data[size++] = item;
        }

        @SuppressWarnings("unchecked")
        T extractMin() {
            if (size == 0) {
                return null;
            }
            int minIndex = 0;
            for (int i = 1; i < size; i++) {
                if (((Comparable<T>) data[i]).compareTo((T) data[minIndex]) < 0) {
                    minIndex = i;
                }
            }
            Object minItem = data[minIndex];
            // Hoán đổi phần tử cuối lấp vào chỗ trống để tránh phải dịch chuyển cả mảng
            data[minIndex] = data[--size];
            data[size] = null;
            return (T) minItem;
        }

        boolean isEmpty() {
            return size == 0;
        }

        private void resize() {
            Object[] newData = new Object[data.length * 2];
            System.arraycopy(data, 0, newData, 0, size);
            data = newData;
        }
    }
}
