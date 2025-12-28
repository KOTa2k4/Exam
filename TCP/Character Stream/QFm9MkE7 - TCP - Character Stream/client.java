import java.io.*;
import java.net.*;
import java.util.*;

public class DomainClient {
    public static void main(String[] args) {
        String host = "localhost"; // hoặc IP server thật nếu có
        int port = 2208;
        String studentCode = "B15DCCN999";
        String qCode = "QFm9MkE7";

        try (
            Socket socket = new Socket();
        ) {
            // Thiết lập timeout 5 giây
            socket.connect(new InetSocketAddress(host, port), 5000);
            socket.setSoTimeout(5000);

            // Khởi tạo luồng đọc/ghi dạng ký tự
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );
            BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(socket.getOutputStream())
            );

            // a. Gửi chuỗi "studentCode;qCode"
            String request = studentCode + ";" + qCode;
            writer.write(request);
            writer.newLine();
            writer.flush();
            System.out.println("Đã gửi: " + request);

            // b. Nhận danh sách tên miền từ server
            String domains = reader.readLine();
            System.out.println("Nhận từ server: " + domains);

            // c. Tìm các tên miền .edu
            List<String> eduDomains = new ArrayList<>();
            if (domains != null && !domains.isEmpty()) {
                String[] parts = domains.split(",");
                for (String d : parts) {
                    String domain = d.trim();
                    if (domain.endsWith(".edu")) {
                        eduDomains.add(domain);
                    }
                }
            }

            // Ghép lại danh sách các tên miền .edu để gửi lên server
            String result = String.join(", ", eduDomains);
            writer.write(result);
            writer.newLine();
            writer.flush();
            System.out.println("Gửi lại các domain .edu: " + result);

            // d. Đóng kết nối
            reader.close();
            writer.close();
            socket.close();
            System.out.println("Đã đóng kết nối.");

        } catch (SocketTimeoutException e) {
            System.err.println("Lỗi: Quá thời gian chờ (timeout 5s).");
        } catch (IOException e) {
            System.err.println("Lỗi IO: " + e.getMessage());
        }
    }
}
