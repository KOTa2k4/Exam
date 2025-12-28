import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class TCPClientSum {
    public static void main(String[] args) {
        String SERVER_IP = "127.0.0.1"; // Thay bằng IP server nếu khác
        int SERVER_PORT = 2206;
        String studentCode = "B16DCCN999";
        String qCode = "QcsTkL1z";

        Socket socket = null;

        try {
            // 1. Kết nối TCP tới server với timeout 5s
            socket = new Socket(SERVER_IP, SERVER_PORT);
            socket.setSoTimeout(5000); // 5 giây timeout

            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            // 2. Gửi "studentCode;qCode"
            String message = studentCode + ";" + qCode;
            out.write(message.getBytes());
            out.flush();
            System.out.println("Sent to server: " + message);

            // 3. Nhận dữ liệu từ server
            byte[] buffer = new byte[1024];
            int bytesRead = in.read(buffer);
            if (bytesRead == -1) {
                System.out.println("No data received from server.");
                return;
            }

            String received = new String(buffer, 0, bytesRead).trim();
            System.out.println("Received from server: " + received);

            // 4. Tách các giá trị nguyên, tính tổng
            String[] parts = received.split("\\|");
            int sum = 0;
            for (String part : parts) {
                sum += Integer.parseInt(part.trim());
            }
            System.out.println("Calculated sum: " + sum);

            // 5. Gửi tổng lên server
            String sumMessage = String.valueOf(sum);
            out.write(sumMessage.getBytes());
            out.flush();
            System.out.println("Sent sum to server: " + sumMessage);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 6. Đóng kết nối
            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                    System.out.println("Socket closed. Program ended.");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
