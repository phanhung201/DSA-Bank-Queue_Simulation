package benchmark;

/**
 * Đo thực nghiệm hiệu năng các cấu trúc dữ liệu để đối chiếu với độ phức tạp lý thuyết trong báo cáo.
 */
public class DsBenchmark {
    private static final int[] TEST_SIZES = {1_000, 10_000, 50_000, 100_000};
    private static final int WARMUP_RUNS = 2;
    private static final int MEASURE_RUNS = 3;

    public static void runAll() {
        benchmarkQueueComparison();
        benchmarkPriorityQueueComparison();
        benchmarkSimulationScaling();
    }

    public static void benchmarkQueueComparison() {
        // TODO: So sánh CircularQueue O(1) với ArrayList.remove(0) O(n) trên các cỡ TEST_SIZES
        System.out.println("[TODO] Benchmark CircularQueue vs ArrayList.remove(0)");
    }

    public static void benchmarkPriorityQueueComparison() {
        // TODO: So sánh BinaryHeapPriorityQueue O(log n) với mảng thường O(n)
        System.out.println("[TODO] Benchmark BinaryHeapPriorityQueue vs Array");
    }

    public static void benchmarkSimulationScaling() {
        // TODO: Đo thời gian chạy BankSimulationEngine.run() khi số lượng khách tăng dần
        System.out.println("[TODO] Benchmark Simulation Scaling");
    }
}
