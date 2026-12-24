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
