
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

public class TCPReverseGroupClient {
    public static void main(String[] args) {
        String studentCode = "B10DCCN003"; // thay bằng mã sinh viên thật
        String qCode = "DwT6zeW0";         // mã câu hỏi
        String host = "localhost";         // đổi thành Exam_IP khi thi
        int port = 2207;

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000); // timeout 5s

            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

            // a. Gửi "studentCode;qCode"
            String request = studentCode + ";" + qCode;
            dos.writeUTF(request);
            dos.flush();

            // b. Nhận k và chuỗi mảng số nguyên
            int k = dis.readInt();
            String arrayStr = dis.readUTF();
            System.out.println("Nhận k = " + k);
            System.out.println("Nhận mảng = " + arrayStr);

            // c. Chia mảng thành đoạn dài k và đảo ngược từng đoạn
            String[] parts = arrayStr.split(",");
            int n = parts.length;
            for (int i = 0; i < n; i += k) {
                int left = i;
                int right = Math.min(i + k - 1, n - 1);
                while (left < right) {
                    String tmp = parts[left];
                    parts[left] = parts[right];
                    parts[right] = tmp;
                    left++;
                    right--;
                }
            }

            // Ghép lại thành chuỗi kết quả
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < n; i++) {
                result.append(parts[i]);
                if (i < n - 1) result.append(",");
            }

            String resultStr = result.toString();
            System.out.println("Kết quả sau xử lý: " + resultStr);

            // Gửi kết quả lên server
            dos.writeUTF(resultStr);
            dos.flush();
            System.out.println("Đã gửi kết quả về server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
