import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Arrays;

public class TCPClient {
    public static void main(String[] args) {
        String studentCode = "B16DCCN999";  // thay bằng mã SV của bạn
        String qCode = "CmDjTtlv";          // mã câu hỏi
        String serverHost = "localhost";    // hoặc IP server
        int serverPort = 2206;              // cổng theo đề

        try (Socket socket = new Socket(serverHost, serverPort)) {
            socket.setSoTimeout(5000); // timeout tối đa 5 giây

            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            // a. Gửi "studentCode;qCode"
            String request = studentCode + ";" + qCode;
            out.write(request.getBytes());
            out.flush();

            // b. Nhận dữ liệu từ server (chuỗi số cách nhau bởi ,)
            byte[] buffer = new byte[4096];
            int bytesRead = in.read(buffer);
            String data = new String(buffer, 0, bytesRead).trim();
            System.out.println("Dãy nhận được: " + data);

            // c. Xử lý tìm 2 số gần nhất với gấp đôi giá trị trung bình
            String[] parts = data.split(",");
            int[] nums = Arrays.stream(parts).mapToInt(Integer::parseInt).toArray();

            double avg = Arrays.stream(nums).average().orElse(0);
            double target = 2 * avg;

            int num1 = 0, num2 = 0;
            double minDiff = Double.MAX_VALUE;

            for (int i = 0; i < nums.length; i++) {
                for (int j = i + 1; j < nums.length; j++) {
                    int sum = nums[i] + nums[j];
                    double diff = Math.abs(sum - target);
                    if (diff < minDiff) {
                        minDiff = diff;
                        num1 = Math.min(nums[i], nums[j]);
                        num2 = Math.max(nums[i], nums[j]);
                    }
                }
            }

            String response = num1 + "," + num2;
            System.out.println("Kết quả gửi lại: " + response);

            out.write(response.getBytes());
            out.flush();

            // d. Đóng kết nối
            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
