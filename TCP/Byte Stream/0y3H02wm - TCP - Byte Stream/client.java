
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class TCPPrimeSumClient {
    // Hàm kiểm tra số nguyên tố
    private static boolean isPrime(int n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        for (int i = 3; i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        String studentCode = "B16DCCN999";  // thay bằng mã sinh viên thật
        String qCode = "0y3H02wm";          // mã câu hỏi
        String host = "localhost";          // đổi thành Exam_IP khi thi
        int port = 2206;

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000); // timeout 5s

            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            // a. Gửi chuỗi "studentCode;qCode"
            String request = studentCode + ";" + qCode;
            out.write(request.getBytes());
            out.flush();

            // b. Nhận chuỗi dữ liệu từ server
            byte[] buffer = new byte[4096];
            int bytesRead = in.read(buffer);
            String data = new String(buffer, 0, bytesRead).trim();
            System.out.println("Nhận từ server: " + data);

            // c. Tính tổng số nguyên tố
            String[] parts = data.split(",");
            int sum = 0;
            for (String p : parts) {
                int num = Integer.parseInt(p.trim());
                if (isPrime(num)) {
                    sum += num;
                }
            }
            System.out.println("Tổng các số nguyên tố = " + sum);

            // Gửi kết quả lên server
            out.write(String.valueOf(sum).getBytes());
            out.flush();

            System.out.println("Đã gửi kết quả về server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
