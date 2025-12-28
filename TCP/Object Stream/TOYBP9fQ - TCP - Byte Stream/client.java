import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Arrays;

public class TCPClient {
    public static void main(String[] args) {
        String studentCode = "B16DCCN999";  // thay bằng mã SV của bạn
        String qCode = "TOYBP9fQ";          // mã câu hỏi
        String serverHost = "localhost";    // IP server (hoặc thay bằng địa chỉ thật)
        int serverPort = 2206;

        try (Socket socket = new Socket(serverHost, serverPort)) {
            socket.setSoTimeout(5000); // timeout 5 giây

            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            // a. Gửi chuỗi "studentCode;qCode"
            String request = studentCode + ";" + qCode;
            out.write(request.getBytes());
            out.flush();

            // b. Nhận chuỗi số từ server
            byte[] buffer = new byte[4096];
            int bytesRead = in.read(buffer);
            String data = new String(buffer, 0, bytesRead).trim();
            System.out.println("Dãy nhận từ server: " + data);

            // Chuyển chuỗi thành mảng số nguyên
            String[] parts = data.split(",");
            int[] nums = Arrays.stream(parts).map(String::trim).mapToInt(Integer::parseInt).toArray();

            // c. Tìm vị trí có độ lệch nhỏ nhất
            int bestIndex = -1;
            int bestLeft = 0, bestRight = 0, bestDiff = Integer.MAX_VALUE;

            for (int i = 0; i < nums.length; i++) {
                int sumLeft = Arrays.stream(nums, 0, i).sum();           // tổng bên trái (0..i-1)
                int sumRight = Arrays.stream(nums, i + 1, nums.length).sum(); // tổng bên phải (i+1..end)
                int diff = Math.abs(sumLeft - sumRight);

                if (diff < bestDiff) {
                    bestDiff = diff;
                    bestIndex = i;
                    bestLeft = sumLeft;
                    bestRight = sumRight;
                }
            }

            // Kết quả theo format: "vị trí, tổng trái, tổng phải, độ lệch"
            String result = (bestIndex + 1) + "," + bestLeft + "," + bestRight + "," + bestDiff;
            System.out.println("Kết quả gửi server: " + result);

            out.write(result.getBytes());
            out.flush();

            // d. Đóng socket
            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
