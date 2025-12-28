import java.io.*;
import java.net.*;
import java.util.*;

public class Client {
    public static void main(String[] args) {
        final String SERVER = "localhost"; // hoặc IP thật của server
        final int PORT = 2206;
        final String STUDENT_CODE = "B22DCCN472"; // đổi thành mã của bạn
        final String Q_CODE = "OvUOoJbC";

        try (Socket socket = new Socket()) {
            // ====== a. Kết nối tới server (timeout 5s) ======
            socket.connect(new InetSocketAddress(SERVER, PORT), 5000);
            socket.setSoTimeout(5000);

            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            // ====== a. Gửi "studentCode;qCode" ======
            String message = STUDENT_CODE + ";" + Q_CODE;
            out.write(message.getBytes());
            out.flush();
            System.out.println("Sent: " + message);

            // ====== b. Nhận chuỗi dữ liệu từ server ======
            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            String data = reader.readLine();  // đọc 1 dòng chuỗi số
            System.out.println("Received: " + data);

            if (data == null || data.trim().isEmpty()) {
                System.out.println("No data received from server!");
                return;
            }

            // ====== c. Xử lý: tìm chuỗi con tăng dần dài nhất ======
            String result = findLongestIncreasingSubsequence(data);
            System.out.println("Result: " + result);

            // ====== Gửi lại cho server ======
            out.write(result.getBytes());
            out.flush();
            System.out.println("Sent back: " + result);

            // ====== d. Đóng kết nối ======
            socket.close();
            System.out.println("Client finished.");

        } catch (SocketTimeoutException e) {
            System.out.println("Timeout: Server không phản hồi trong 5 giây.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ===== Hàm tìm chuỗi con tăng dần dài nhất =====
    private static String findLongestIncreasingSubsequence(String csv) {
        String[] parts = csv.trim().split(",");
        List<Integer> numbers = new ArrayList<>();
        for (String s : parts) {
            try {
                numbers.add(Integer.parseInt(s.trim()));
            } catch (NumberFormatException ignored) {}
        }

        int maxLen = 1, currentLen = 1;
        int startIndex = 0, bestStart = 0;

        for (int i = 1; i < numbers.size(); i++) {
            if (numbers.get(i) > numbers.get(i - 1)) {
                currentLen++;
            } else {
                if (currentLen > maxLen) {
                    maxLen = currentLen;
                    bestStart = startIndex;
                }
                startIndex = i;
                currentLen = 1;
            }
        }

        // kiểm tra chuỗi cuối cùng
        if (currentLen > maxLen) {
            maxLen = currentLen;
            bestStart = startIndex;
        }

        // tạo chuỗi kết quả
        StringBuilder subSeq = new StringBuilder();
        for (int i = 0; i < maxLen; i++) {
            if (i > 0) subSeq.append(",");
            subSeq.append(numbers.get(bestStart + i));
        }

        return subSeq.toString() + ";" + maxLen;
    }
}
