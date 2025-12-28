import java.io.*;
import java.net.*;
import java.util.*;

public class TCPClient_Niny8kU3 {
    public static void main(String[] args) {
        String host = "localhost"; // hoặc IP của server
        int port = 2208;
        String studentCode = "B15DCCN999";
        String qCode = "Niny8kU3";

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000); // Giới hạn thời gian đọc 5 giây

            // Tạo luồng ký tự
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            // a. Gửi mã sinh viên và mã câu hỏi
            String message = studentCode + ";" + qCode;
            writer.write(message);
            writer.newLine();
            writer.flush();
            System.out.println("Đã gửi: " + message);

            // b. Nhận chuỗi ngẫu nhiên từ server
            String received = reader.readLine();
            System.out.println("Nhận từ server: " + received);

            // c. Xử lý chuỗi theo yêu cầu
            String processed = processString(received);
            System.out.println("Chuỗi sau xử lý: " + processed);

            // Gửi lại chuỗi đã xử lý
            writer.write(processed);
            writer.newLine();
            writer.flush();
            System.out.println("Đã gửi chuỗi kết quả lên server.");

            // d. Đóng kết nối
            System.out.println("Hoàn tất, đóng kết nối.");
        } catch (SocketTimeoutException e) {
            System.err.println("Hết thời gian chờ server (timeout 5s).");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loại bỏ ký tự đặc biệt, số, ký tự trùng và giữ nguyên thứ tự xuất hiện
     */
    private static String processString(String input) {
        if (input == null) return "";

        Set<Character> seen = new LinkedHashSet<>();
        StringBuilder result = new StringBuilder();

        for (char c : input.toCharArray()) {
            // Giữ lại chỉ chữ cái (A–Z, a–z)
            if (Character.isLetter(c)) {
                char lower = c; // giữ nguyên kiểu chữ (nếu đề không yêu cầu đổi)
                if (!seen.contains(lower)) {
                    seen.add(lower);
                    result.append(lower);
                }
            }
        }

        return result.toString();
    }
}
