import java.io.*;
import java.net.*;
import java.util.*;

public class TCPClient {
    public static void main(String[] args) {
        String host = "localhost"; // hoặc IP server thật
        int port = 2208;
        String studentCode = "B15DCCN999"; 
        String qCode = "vyxG7CXX"; // theo đề

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000); // timeout 5 giây

            // Tạo luồng đọc ghi
            BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream()));
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            // a. Gửi "studentCode;qCode"
            String request = studentCode + ";" + qCode;
            writer.write(request);
            writer.newLine(); // kết thúc dòng
            writer.flush();
            System.out.println("Đã gửi: " + request);

            // b. Nhận danh sách tên miền từ server
            String domainsLine = reader.readLine();
            System.out.println("Nhận từ server: " + domainsLine);

            // c. Lọc các tên miền .edu
            List<String> eduDomains = new ArrayList<>();
            if (domainsLine != null) {
                String[] domains = domainsLine.split(",\\s*"); // tách theo dấu phẩy
                for (String domain : domains) {
                    if (domain.endsWith(".edu")) {
                        eduDomains.add(domain.trim());
                    }
                }
            }

            // Ghép lại thành chuỗi để gửi
            String response = String.join(", ", eduDomains);
            writer.write(response);
            writer.newLine();
            writer.flush();
            System.out.println("Gửi lại các tên miền .edu: " + response);

            // d. Đóng kết nối
            socket.close();
            System.out.println("Đã đóng kết nối.");
        } catch (SocketTimeoutException e) {
            System.err.println("Quá thời gian chờ (timeout 5s).");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
