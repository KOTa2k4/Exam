import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.Arrays;

public class TCPClient {
    public static void main(String[] args) {
        String studentCode = "B10DCCN002";  // thay bằng mã SV của bạn
        String qCode = "lSPmMTe2";          // mã câu hỏi
        String serverHost = "localhost";    // IP server (hoặc thay bằng địa chỉ thật)
        int serverPort = 2207;

        try (Socket socket = new Socket(serverHost, serverPort)) {
            socket.setSoTimeout(5000); // timeout 5 giây

            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            // a. Gửi chuỗi "studentCode;qCode"
            String request = studentCode + ";" + qCode;
            out.writeUTF(request);
            out.flush();

            // b. Nhận chuỗi số từ server
            String data = in.readUTF().trim();
            System.out.println("Dãy nhận từ server: " + data);

            // Chuyển chuỗi thành mảng số nguyên
            int[] nums = Arrays.stream(data.split(","))
                               .map(String::trim)
                               .mapToInt(Integer::parseInt)
                               .toArray();

            // c1. Tính tổng độ biến thiên
            int totalVariation = 0;
            for (int i = 0; i < nums.length - 1; i++) {
                totalVariation += Math.abs(nums[i + 1] - nums[i]);
            }

            // c2. Tính số lần đổi chiều
            int changeCount = 0;
            int prevDir = 0; // -1: giảm, 1: tăng, 0: chưa xác định
            for (int i = 1; i < nums.length; i++) {
                int diff = nums[i] - nums[i - 1];
                int currDir = (diff > 0) ? 1 : (diff < 0 ? -1 : 0);

                if (currDir != 0) {
                    if (prevDir != 0 && currDir != prevDir) {
                        changeCount++;
                    }
                    prevDir = currDir;
                }
            }

            // In kết quả
            System.out.println("Số lần đổi chiều: " + changeCount);
            System.out.println("Tổng độ biến thiên: " + totalVariation);

            // Gửi lên server (2 số nguyên)
            out.writeInt(changeCount);
            out.writeInt(totalVariation);
            out.flush();

            // d. Đóng kết nối
            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
