[Mã câu hỏi (qCode): mh2rQcL9].  Một chương trình server cho phép kết nối qua giao thức UDP tại cổng 2208. Yêu cầu là xây dựng một chương trình client trao đổi thông tin với server theo kịch bản dưới đây:
a.	Gửi thông điệp là một chuỗi chứa mã sinh viên và mã câu hỏi theo định dạng ";studentCode;qCode". Ví dụ: ";B15DCCN001;5B35BCC1"
b.	Nhận thông điệp từ server theo định dạng "requestId;data" 
-	requestId là một chuỗi ngẫu nhiên duy nhất
-	data là chuỗi dữ liệu cần xử lý
c.	Xử lý chuẩn hóa chuỗi đã nhận thành theo nguyên tắc 
i.	Ký tự đầu tiên của từng từ trong chuỗi là in hoa
ii.	Các ký tự còn lại của chuỗi là in thường
Gửi thông điệp chứa chuỗi đã được chuẩn hóa lên server theo định dạng "requestId;data"
d.	Đóng socket và kết thúc chương trình

import java.net.*;
import java.nio.charset.StandardCharsets;

public class Client1111 {
    public static void main(String[] args) {
        final String SERVER_ADDRESS = "203.162.10.109"; // hoặc IP của server thật
        final int SERVER_PORT = 2208;
        final String STUDENT_CODE = "B22DCCN472"; // 🔹 Đổi thành mã sinh viên của bạn
        final String Q_CODE = "mh2rQcL9";

        DatagramSocket socket = null;

        try {
            // ===== Khởi tạo socket UDP =====
            socket = new DatagramSocket();
            socket.setSoTimeout(5000); // timeout 5 giây

            // ===== a. Gửi thông điệp ";studentCode;qCode" =====
            String message = ";" + STUDENT_CODE + ";" + Q_CODE;
            byte[] sendData = message.getBytes(StandardCharsets.UTF_8);
            DatagramPacket sendPacket = new DatagramPacket(
                    sendData,
                    sendData.length,
                    InetAddress.getByName(SERVER_ADDRESS),
                    SERVER_PORT);
            socket.send(sendPacket);
            System.out.println("Sent: " + message);

            // ===== b. Nhận thông điệp "requestId;data" từ server =====
            byte[] receiveBuffer = new byte[1024];
            DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
            socket.receive(receivePacket);

            String received = new String(receivePacket.getData(), 0, receivePacket.getLength(), StandardCharsets.UTF_8);
            System.out.println("Received: " + received);

            // Tách requestId và data
            String[] parts = received.split(";", 2);
            if (parts.length < 2) {
                System.out.println("Invalid message format from server!");
                return;
            }
            String requestId = parts[0].trim();
            String data = parts[1].trim();

            // ===== c. Chuẩn hóa chuỗi data =====
            String normalized = normalizeString(data);
            System.out.println("Normalized: " + normalized);

            // ===== Gửi lại "requestId;data" sau khi chuẩn hóa =====
            String reply = requestId + ";" + normalized;
            byte[] replyData = reply.getBytes(StandardCharsets.UTF_8);
            DatagramPacket replyPacket = new DatagramPacket(
                    replyData,
                    replyData.length,
                    receivePacket.getAddress(),
                    receivePacket.getPort());
            socket.send(replyPacket);
            System.out.println("Sent back: " + reply);

        } catch (SocketTimeoutException e) {
            System.out.println("Timeout: Không nhận được phản hồi từ server trong 5 giây.");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // ===== d. Đóng socket =====
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            System.out.println("Client finished.");
        }
    }

    // Hàm chuẩn hóa chuỗi: viết hoa chữ cái đầu mỗi từ
    private static String normalizeString(String input) {
        input = input.trim().toLowerCase();
        String[] words = input.split("\\s+");
        StringBuilder sb = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                sb.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1)
                    sb.append(word.substring(1));
                sb.append(" ");
            }
        }
        return sb.toString().trim();
    }
}
