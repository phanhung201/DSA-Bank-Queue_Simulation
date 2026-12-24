# Mô phỏng hàng đợi giao dịch ngân hàng (Bank Queue Simulation)

## Thông tin nhóm & đề tài

- **Tên nhóm**: Nhóm 7
- **Tên đề tài**: Đề tài 5 — Mô phỏng hàng đợi giao dịch ngân hàng (Bank Queue Simulation)
- **Môn học**: Cấu trúc dữ liệu và giải thuật (`DASA230179_08`)
- **Giảng viên hướng dẫn**: Lê Quang Thái
- **Repository GitHub**: https://github.com/phanhung201/bank-queue-simulation

### Danh sách thành viên

| STT | MSSV | Họ và tên | Vai trò / File phụ trách |
| :---: | :--- | :--- | :--- |
| 1 | `25133025` | Nguyễn Minh Hoàng | `src/benchmark/DsBenchmark.java` (3 bài đo thực nghiệm hiệu năng CTDL) |
| 2 | `25133026` | Lê Huân | `src/simulation/BankSimulationEngine.java`, `src/simulation/SimulationStats.java` |
| 3 | `25133028` | Phan Mạnh Hùng | `src/simulation/CustomerGenerator.java`, chuẩn bị 3 bộ dữ liệu CSV (`data/`) |
| 4 | `25133050` | Từ Minh Nhật | `src/simulation/TellerOptimizer.java`, `src/ui/ConsoleApp.java` |

Dự án được phát triển bằng **Java**, kế thừa và tinh gọn mô hình nghiệp vụ tài khoản/giao dịch từ project OOP (C#) trước đó, đồng thời tự cài đặt hoàn toàn hai cấu trúc dữ liệu cốt lõi là **Hàng đợi vòng (Circular Queue)** và **Hàng đợi ưu tiên dùng Heap (Binary Heap Priority Queue)** (không sử dụng `java.util.Queue` hay `java.util.PriorityQueue`).

---

## Cấu trúc thư mục

```text
bank-queue-simulation/
├── .gitignore
├── README.md
├── data/
│   ├── mixed_100.csv                  # 100 khách hỗn hợp (PERSONAL, VIP, COMPANY)
│   ├── personal_100.csv               # 100 khách cá nhân (chứng minh CircularQueue)
│   └── vip_company_100.csv            # 100 khách ưu tiên (chứng minh BinaryHeapPriorityQueue)
└── src/
    ├── report/                        # Báo cáo đồ án (.docx)
    │   └── Bao_Cao_DASA230179_Bank_Queue_Simulation.docx
    ├── data_structure/                # Cấu trúc dữ liệu tự cài đặt (KHÔNG dùng java.util Queue/PriorityQueue)
    │   ├── CircularQueue.java
    │   └── BinaryHeapPriorityQueue.java
    ├── model/                         # Mô hình nghiệp vụ (port & tinh gọn từ project OOP C# cũ)
    │   ├── CustomerType.java
    │   ├── TransactionType.java
    │   ├── BankAccount.java
    │   ├── TransactionInvoice.java
    │   ├── QueueTicket.java
    │   └── Teller.java
    ├── simulation/                    # Sinh dữ liệu, mô phỏng, thống kê & tối ưu số quầy
    │   ├── CustomerGenerator.java
    │   ├── CsvDataLoader.java
    │   ├── BankSimulationEngine.java
    │   ├── SimulationStats.java
    │   └── TellerOptimizer.java
    ├── ui/                            # Giao diện Console tương tác
    │   └── ConsoleApp.java
    └── benchmark/                     # Đo thực nghiệm hiệu năng cho báo cáo
        └── DsBenchmark.java
```

---

## Đặc tả chi tiết thuộc tính & phương thức từng file

### 1. Thư mục `src/data_structure/` — Cấu trúc dữ liệu tự cài đặt

#### `CircularQueue<T>` (`src/data_structure/CircularQueue.java`)
- **Thuộc tính**:
  - `private static final int DEFAULT_CAPACITY = 16;`
  - `private Object[] data;`
  - `private int front;` *(chỉ số phần tử đầu hàng)*
  - `private int next;` *(chỉ số vị trí trống tiếp theo ở cuối hàng)*
  - `private int size;`
- **Phương thức**:
  - `public CircularQueue()` / `public CircularQueue(int initialCapacity)`
  - `public void enqueue(T item)` — thêm vào cuối hàng, gọi `resize()` nếu đầy ($O(1)$ amortized)
  - `public T dequeue()` — lấy và xóa phần tử ở `front` ($O(1)$)
  - `public T peek()` — xem phần tử ở `front` không xóa ($O(1)$)
  - `public boolean isEmpty()`
  - `public int size()`
  - `public void clear()`
  - `private void resize()` — tạo mảng mới kích thước gấp đôi và chép lại các phần tử theo đúng thứ tự từ `front`

#### `BinaryHeapPriorityQueue<T extends Comparable<T>>` (`src/data_structure/BinaryHeapPriorityQueue.java`)
- **Thuộc tính**:
  - `private static final int DEFAULT_CAPACITY = 16;`
  - `private Object[] heap;` *(Min-Heap 0-indexed)*
  - `private int size;`
- **Phương thức**:
  - `public BinaryHeapPriorityQueue()` / `public BinaryHeapPriorityQueue(int initialCapacity)`
  - `public void insert(T item)` — thêm vào `heap[size]` rồi gọi `siftUp(size)` ($O(\log n)$)
  - `public T extractMin()` — lấy `heap[0]`, đưa phần tử cuối lên gốc rồi gọi `siftDown(0)` ($O(\log n)$)
  - `public T peek()` — trả về `heap[0]` ($O(1)$)
  - `public boolean isEmpty()`
  - `public int size()`
  - `public void clear()`
  - `private void siftUp(int index)` — đẩy phần tử lên khi nhỏ hơn nút cha `(index - 1) / 2`
  - `private void siftDown(int index)` — đẩy phần tử xuống so với 2 con `2 * index + 1` và `2 * index + 2`
  - `private void swap(int i, int j)`
  - `private void resize()` — nhân đôi mảng `heap` khi đầy

---

### 2. Thư mục `src/model/` — Đối tượng nghiệp vụ

#### `CustomerType` (`enum` — `src/model/CustomerType.java`)
- **Giá trị**: `PERSONAL(99, false)`, `VIP(2, true)`, `COMPANY(1, true)`
- **Thuộc tính**:
  - `private final int defaultPriorityLevel;`
  - `private final boolean priority;`
- **Phương thức**:
  - `public int getDefaultPriorityLevel()`
  - `public boolean isPriority()`

#### `TransactionType` (`enum` — `src/model/TransactionType.java`)
- **Giá trị**: `RECHARGE(2, 4)`, `WITHDRAW(3, 5)`, `TRANSFER(4, 7)`, `PAY_TAX(6, 10)`, `SAVINGS(7, 12)`, `LOAN(10, 15)`, `INVESTMENT(8, 14)`
- **Thuộc tính**:
  - `private final int minMinutes;`
  - `private final int maxMinutes;`
- **Phương thức**:
  - `public int getMinMinutes()`
  - `public int getMaxMinutes()`
  - `public int randomDuration(Random random)` — sinh ngẫu nhiên thời gian phục vụ trong `[minMinutes, maxMinutes]`

#### `BankAccount` (`src/model/BankAccount.java`)
- **Thuộc tính**:
  - `private long accountId;`
  - `private String customerName;`
  - `private CustomerType customerType;`
  - `private long balance;`
  - `private int serviceCount;` *(số dịch vụ đang dùng: Savings/Loan/Investment)*
  - `private boolean active;`
  - `private List<TransactionInvoice> invoices;`
- **Phương thức**:
  - Constructor đầy đủ tham số + các getter
  - `public boolean deposit(long amount)`
  - `public boolean withdraw(long amount)`
  - `public void addInvoice(TransactionInvoice invoice)`
  - `public boolean isPriorityCustomer()` — trả về `true` nếu `customerType.isPriority() || serviceCount >= 2`

#### `TransactionInvoice` (`src/model/TransactionInvoice.java`)
- **Thuộc tính**:
  - `private static long nextId = 1;`
  - `private long invoiceId;`
  - `private long accountId;`
  - `private TransactionType type;`
  - `private long amount;`
  - `private String details;`
  - `private int processedMinute;`
- **Phương thức**:
  - Constructor + các getter
  - `public String toString()`

#### `QueueTicket` (`implements Comparable<QueueTicket>` — `src/model/QueueTicket.java`)
- **Thuộc tính**:
  - `private final int ticketId;`
  - `private final String customerName;`
  - `private final BankAccount account;` *(có thể `null` khi đọc từ file CSV)*
  - `private final CustomerType customerType;`
  - `private final int priorityLevel;` *(nhỏ hơn = ưu tiên cao hơn)*
  - `private final TransactionType transactionType;`
  - `private final int arrivalMinute;` *(phút đến, từ `0` đến `480`)*
  - `private final int serviceDuration;` *(số phút phục vụ)*
  - `private int startServiceMinute = -1;`
  - `private int finishMinute = -1;`
- **Phương thức**:
  - Constructor + các getter
  - `public void setStartServiceMinute(int minute)` *(tự tính `finishMinute = minute + serviceDuration`)*
  - `public boolean isPriority()` — trả về `customerType.isPriority()`
  - `public int getWaitTime()` — trả về `startServiceMinute - arrivalMinute`
  - `public QueueTicket copy()` — tạo bản sao sạch (chưa phục vụ) để chạy lại với số quầy `k` khác
  - `public int compareTo(QueueTicket other)` — so sánh lần lượt: `priorityLevel` → `arrivalMinute` → `ticketId`

#### `Teller` (`src/model/Teller.java`)
- **Thuộc tính**:
  - `private final int tellerId;`
  - `private int busyUntilMinute;` *(mặc định `0`)*
  - `private int servedCount;`
  - `private int totalBusyMinutes;`
  - `private QueueTicket currentTicket;`
- **Phương thức**:
  - `public Teller(int tellerId)`
  - `public boolean isFreeAt(int currentMinute)` — trả về `currentMinute >= busyUntilMinute`
  - `public void assign(QueueTicket ticket, int currentMinute)` — gán vé, cập nhật `startServiceMinute`, `busyUntilMinute = currentMinute + ticket.getServiceDuration()`, tăng `servedCount` và `totalBusyMinutes`
  - `public double getUtilization(int totalMinutes)` — trả về `(totalBusyMinutes * 100.0) / totalMinutes`
  - `public void reset()` + các getter

---

### 3. Thư mục `src/simulation/` — Sinh dữ liệu, mô phỏng và thống kê

#### `CustomerGenerator` (`src/simulation/CustomerGenerator.java`)
- **Thuộc tính**:
  - `private final int openMinute;` *(mặc định `0`, tương ứng 08:00)*
  - `private final int closeMinute;` *(mặc định `480`, tương ứng 16:00 hoặc `540` = 17:00)*
  - `private final double priorityRatio;` *(vd `0.25` = 25% khách ưu tiên)*
- **Phương thức**:
  - `public CustomerGenerator(int openMinute, int closeMinute, double priorityRatio)`
  - `public List<QueueTicket> generateDay(int totalCustomers, long seed)` — sinh danh sách khách và sắp xếp tăng dần theo `arrivalMinute`
  - `private int randomArrivalMinute(Random random)` — sinh giờ đến (tăng xác suất ở khung giờ cao điểm)
  - `private CustomerType randomCustomerType(Random random)`
  - `private TransactionType randomTransactionType(Random random)`

#### `CsvDataLoader` (`src/simulation/CsvDataLoader.java`)
- **Thuộc tính**:
  - `private static final String HEADER = "ticketId,customerName,customerType,priorityLevel,transactionType,arrivalMinute,serviceDuration";`
- **Phương thức** (`static`):
  - `public static List<QueueTicket> loadFromCsv(String filePath) throws IOException`
  - `public static void saveToCsv(List<QueueTicket> tickets, String filePath) throws IOException`

#### `BankSimulationEngine` (`src/simulation/BankSimulationEngine.java`)
- **Phương thức**:
  - `public SimulationStats run(List<QueueTicket> incomingTickets, int numTellers, int closingMinute)`:
    - Nhân bản & sắp xếp `incomingTickets` theo `arrivalMinute`.
    - Khởi tạo `CircularQueue<QueueTicket> normalQueue`, `BinaryHeapPriorityQueue<QueueTicket> priorityQueue`, và `Teller[] tellers`.
    - Chạy vòng lặp theo từng phút `t`: nhận khách đến → điều phối quầy rảnh (rút `priorityQueue` trước, rồi `normalQueue`) → ghi nhận độ dài hàng đợi theo giờ → tiếp tục sau `closingMinute` đến khi hết khách.
    - Trả về `SimulationStats`.
  - `private List<QueueTicket> cloneAndSort(List<QueueTicket> tickets)`

#### `SimulationStats` (`src/simulation/SimulationStats.java`)
- **Thuộc tính**:
  - `private int numTellers;`
  - `private int totalServed, priorityServed, normalServed;`
  - `private double avgWaitTime, avgPriorityWaitTime, avgNormalWaitTime;`
  - `private int maxWaitTime;`
  - `private double[] avgQueueLengthByHour;` *(độ dài trung bình mỗi khung giờ)*
  - `private int[] maxQueueLengthByHour;` *(độ dài cực đại mỗi khung giờ)*
  - `private double[] tellerUtilization;` *(% thời gian bận của từng quầy)*
  - `private int actualEndMinute;` *(phút thực tế phục vụ xong khách cuối)*
- **Phương thức**:
  - Constructor + các getter
  - `public void printSummary()` — in tổng quan: số quầy, tổng khách, chờ TB (chung / ưu tiên / thường), chờ lâu nhất, hiệu suất quầy
  - `public void printHourlyQueueTable()` — in bảng độ dài hàng đợi trung bình & cực đại theo từng giờ

#### `TellerOptimizer` (`src/simulation/TellerOptimizer.java`)
- **Thuộc tính**:
  - `private final BankSimulationEngine engine;`
- **Phương thức**:
  - `public TellerOptimizer(BankSimulationEngine engine)`
  - `public SimulationStats findMinimumTellers(List<QueueTicket> tickets, double maxAvgWaitMinutes, int closingMinute)` — tìm số quầy `k` nhỏ nhất thỏa `avgWaitTime < maxAvgWaitMinutes` (mặc định `10.0` phút)
  - `public List<SimulationStats> compareTellerCounts(List<QueueTicket> tickets, int minK, int maxK, int closingMinute)` — chạy từ `minK` đến `maxK` để in bảng so sánh

---

### 4. Thư mục `src/ui/` — Giao diện tương tác

#### `ConsoleApp` (`src/ui/ConsoleApp.java`)
- **Thuộc tính**:
  - `private final Scanner scanner;`
  - `private List<QueueTicket> currentTickets;`
  - `private final CustomerGenerator generator;`
  - `private final BankSimulationEngine engine;`
  - `private final TellerOptimizer optimizer;`
- **Phương thức**:
  - `public static void main(String[] args)`
  - `public void start()` — vòng lặp hiển thị menu
  - `private void printMenu()`
  - `private void handleGenerateData()` — nhập số khách, seed, tỉ lệ ưu tiên; tùy chọn lưu ra CSV
  - `private void handleLoadCsv()` — nhập đường dẫn file CSV mẫu
  - `private void handleRunSimulation()` — nhập số quầy `k` và in kết quả + bảng theo giờ
  - `private void handleFindMinTellers()` — tìm số quầy ít nhất (chờ TB < 10 phút) + in bảng so sánh các mức `k`
  - `private void handleRunBenchmark()` — gọi `DsBenchmark.runAll()`

---

### 5. Thư mục `src/benchmark/` — Đo thực nghiệm cho báo cáo

#### `DsBenchmark` (`src/benchmark/DsBenchmark.java`)
- **Thuộc tính**:
  - `private static final int[] TEST_SIZES = {1_000, 10_000, 50_000, 100_000};`
  - `private static final int WARMUP_RUNS = 2;`
  - `private static final int MEASURE_RUNS = 3;`
- **Phương thức** (`static`):
  - `public static void runAll()` — chạy toàn bộ 3 bài đo và in bảng kết quả (`ms`)
  - `public static void benchmarkQueueComparison()` — `CircularQueue` ($O(1)$) vs `ArrayList.remove(0)` ($O(n)$)
  - `public static void benchmarkPriorityQueueComparison()` — `BinaryHeapPriorityQueue` ($O(\log n)$) vs mảng thường ($O(n)$)
  - `public static void benchmarkSimulationScaling()` — đo thời gian `BankSimulationEngine.run()` với quy mô khách tăng dần

---

## Định dạng dữ liệu CSV (`data/*.csv`)

```csv
ticketId,customerName,customerType,priorityLevel,transactionType,arrivalMinute,serviceDuration
1,Nguyen Van A,PERSONAL,99,RECHARGE,5,3
2,Cong Ty ABC,COMPANY,1,PAY_TAX,8,8
```

---

## Phân biệt 2 cấu trúc dữ liệu & Hướng dẫn triển khai bộ test (cho team)

Để cả nhóm dễ nắm logic khi code và chuẩn bị dữ liệu demo trên GitHub, luồng xử lý được chia rõ như sau:

### 1. Quy tắc phân loại & điều phối tại quầy
- **Khách thường (`PERSONAL`, `priorityLevel = 99`)** → Đưa vào **`CircularQueue`** (xử lý theo thứ tự đến trước phục vụ trước - FIFO).
- **Khách ưu tiên (`COMPANY = 1`, `VIP = 2`)** → Đưa vào **`BinaryHeapPriorityQueue`** (Min-Heap tự sắp xếp theo `priorityLevel` → `arrivalMinute` → `ticketId`).
- **Quy tắc gọi khách khi quầy rảnh**: Hệ thống **luôn kiểm tra và rút khách từ `BinaryHeapPriorityQueue` trước**. Chỉ khi hàng đợi ưu tiên rỗng, quầy mới gọi tiếp khách `PERSONAL` từ `CircularQueue`.

### 2. Việc cần triển khai: Chuẩn bị 3 bộ dữ liệu test (`data/*.csv`)
Team cần chuẩn bị và chạy đủ **3 kịch bản test** dưới đây để chứng minh đúng chức năng của từng cấu trúc dữ liệu:

1. **Bộ test 1 — Chứng minh `CircularQueue`**
   - **Dữ liệu cần tạo**: File CSV **chỉ chứa khách hàng tag `PERSONAL`**, cho các khách đến dồn dập trong thời gian ngắn.
   - **Cách chạy**: Chạy với **`1` quầy** để hàng đợi tích tụ nhanh, kiểm tra được thao tác `enqueue`/`dequeue` đúng FIFO, con trỏ `front`/`next` xoay vòng và tự động `resize()`.
2. **Bộ test 2 — Chứng minh `BinaryHeapPriorityQueue`**
   - **Dữ liệu cần tạo**: File CSV **chỉ chứa khách hàng có độ ưu tiên (`VIP` và `COMPANY`)**, trong đó cố tình cho `VIP` đến trước và `COMPANY` đến sau.
   - **Cách chạy**: Chạy với **`1` quầy** để quan sát rõ `siftUp` (`COMPANY` mức `1` vượt lên trên `VIP` mức `2`) và `siftDown` mỗi khi quầy rút khách ở gốc `heap[0]`.
3. **Bộ test 3 — Kịch bản thực tế (Mix cả 2 loại)**
   - **Dữ liệu cần tạo**: File CSV **trộn cả 3 tag `PERSONAL`, `VIP`, `COMPANY`** (tham khảo `data/sample_peak_day.csv`).
   - **Cách chạy**: Cho phép **chọn số quầy `k`** (thử từ `k = 1, 2, 3...` hoặc dùng `TellerOptimizer`) để kiểm tra đồng thời cả 2 hàng đợi:
     - Xác nhận khi cả 2 hàng đợi đều có khách, quầy luôn ưu tiên rút `BinaryHeapPriorityQueue` trước rồi mới tới `CircularQueue`.
     - Dựa vào chỉ số chờ trung bình (`avgWaitTime < 10.0` phút) và hiệu suất quầy để xác định số quầy tối thiểu cần nâng cấp.

---

## Phân công nhiệm vụ nhóm (4 thành viên)

| Thành viên | File / Thư mục phụ trách | Nhiệm vụ chính |
| :--- | :--- | :--- |
| **Huân** | `src/simulation/BankSimulationEngine.java`, `src/simulation/SimulationStats.java` | Hoàn thiện bộ máy mô phỏng từng phút và in thống kê / bảng hàng đợi theo giờ |
| **Hùng** | `src/simulation/CustomerGenerator.java`, `data/` | Hoàn thiện bộ sinh dữ liệu khách hàng ngẫu nhiên và chuẩn bị các file CSV test trong `data/` |
| **Nhật** | `src/simulation/TellerOptimizer.java`, `src/ui/ConsoleApp.java` | Hoàn thiện toàn bộ các method trong 2 file (`findMinimumTellers`, `compareTellerCounts`, menu tương tác) |
| **Hoàng** | `src/benchmark/DsBenchmark.java` | Hoàn thiện bài đo hiệu năng với các lượng test size khác nhau (`benchmarkQueueComparison`, `benchmarkPriorityQueueComparison`, `benchmarkSimulationScaling`) |

---

## Hướng dẫn biên dịch và chạy (Java JDK 17+)

```bash
# Biên dịch toàn bộ mã nguồn vào thư mục out/
javac -encoding UTF-8 -d out src/data_structure/*.java src/model/*.java src/simulation/*.java src/benchmark/*.java src/ui/*.java

# Chạy chương trình chính
java -cp out ui.ConsoleApp
```

---

## Quy trình làm việc với Git (Branching Rules)

- **`dev` (nhánh phát triển)**: Mọi thay đổi sau khi code xong đều phải commit và push lên nhánh `dev`. Không commit trực tiếp lên `main` trong quá trình phát triển.
- **`main` (nhánh ổn định)**: Chỉ merge từ `dev` sang `main` (hoặc tạo Pull Request `dev` → `main` trên GitHub) khi đã kiểm tra, biên dịch và xác nhận toàn bộ tính năng hoạt động ổn định.

```bash
# 1. Làm việc và đẩy code hàng ngày lên nhánh dev
git checkout dev
git add .
git commit -m "Mô tả thay đổi"
git push origin dev

# 2. Khi mọi thứ đã ổn định, gộp dev vào main
git checkout main
git merge dev
git push origin main
```
