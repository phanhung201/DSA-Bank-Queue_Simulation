package simulation;

import model.CustomerType;
import model.QueueTicket;
import model.TransactionType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Đọc và ghi danh sách khách hàng từ file CSV để dùng cho dữ liệu mẫu và dữ liệu chấm bài.
 */
public class CsvDataLoader {
    private static final String HEADER = "ticketId,customerName,customerType,priorityLevel,transactionType,arrivalMinute,serviceDuration"; // Dòng tiêu đề chuẩn của file CSV dữ liệu vé xếp hàng

    public static List<QueueTicket> loadFromCsv(String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Duong dan file CSV khong duoc rong");
        }

        List<QueueTicket> tickets = new ArrayList<>();
        Path path = Paths.get(filePath);

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            boolean checkedHeader = false;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                if (!checkedHeader) {
                    checkedHeader = true;
                    if (trimmed.equalsIgnoreCase(HEADER) || trimmed.toLowerCase().startsWith("ticketid,")) {
                        continue;
                    }
                }

                String[] parts = trimmed.split(",", -1);
                if (parts.length < 7) {
                    throw new IllegalArgumentException("Dong " + lineNumber + " khong du 7 cot CSV: " + line);
                }

                int ticketId = Integer.parseInt(parts[0].trim());
                String customerName = parts[1].trim();
                CustomerType customerType = CustomerType.valueOf(parts[2].trim());
                int priorityLevel = Integer.parseInt(parts[3].trim());
                TransactionType transactionType = TransactionType.valueOf(parts[4].trim());
                int arrivalMinute = Integer.parseInt(parts[5].trim());
                int serviceDuration = Integer.parseInt(parts[6].trim());

                tickets.add(new QueueTicket(ticketId, customerName, null, customerType,
                        priorityLevel, transactionType, arrivalMinute, serviceDuration));
            }
        }

        return tickets;
    }

    public static void saveToCsv(List<QueueTicket> tickets, String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Duong dan file CSV khong duoc rong");
        }

        Path path = Paths.get(filePath);
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();

            if (tickets == null) {
                return;
            }

            for (QueueTicket ticket : tickets) {
                if (ticket == null) {
                    continue;
                }
                writer.write(ticket.getTicketId() + ","
                        + ticket.getCustomerName() + ","
                        + ticket.getCustomerType().name() + ","
                        + ticket.getPriorityLevel() + ","
                        + ticket.getTransactionType().name() + ","
                        + ticket.getArrivalMinute() + ","
                        + ticket.getServiceDuration());
                writer.newLine();
            }
        }
    }
}
