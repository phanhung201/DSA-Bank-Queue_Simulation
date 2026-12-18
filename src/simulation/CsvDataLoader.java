package simulation;

import model.QueueTicket;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Đọc và ghi danh sách khách hàng từ file CSV để dùng cho dữ liệu mẫu và dữ liệu chấm bài.
 */
public class CsvDataLoader {
    private static final String HEADER = "ticketId,customerName,customerType,priorityLevel,transactionType,arrivalMinute,serviceDuration"; // Dòng tiêu đề chuẩn của file CSV dữ liệu vé xếp hàng

    public static List<QueueTicket> loadFromCsv(String filePath) throws IOException {
        // TODO: Đọc từng dòng CSV (bỏ qua HEADER) và parse thành List<QueueTicket>
        return new ArrayList<>();
    }

    public static void saveToCsv(List<QueueTicket> tickets, String filePath) throws IOException {
        // TODO: Ghi HEADER và từng QueueTicket ra file CSV
    }
}
