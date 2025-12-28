import java.io.*;
import java.net.*;

public class TCPClientData {
    public static void main(String[] args) {
        String host = "localhost"; // hoặc IP server thật
        int port = 2207;
        String studentCode = "B15DCCN999";
        String qCode = "WFMsu6Vo";

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000); // timeout 5 giây

            // Tạo Data streams
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

            // a. Gửi "studentCode;qCode"
            String request = studentCode + ";" + qCode;
            dos.writeUTF(request);
            dos.flush();
            System.out.println("Đã gửi: " + request);

            // b. Nhận 2 số nguyên từ server
            int a = dis.readInt();
            int b = dis.readInt();
            System.out.println("Nhận từ server: a = " + a + ", b = " + b);

            // c. Tính toán tổng và tích
            int sum = a + b;
            int product = a * b;

            // Gửi lần lượt sum và product
            dos.writeInt(sum);
            dos.writeInt(product);
            dos.flush();
            System.out.println("Đã gửi tổng = " + sum + ", tích = " + product);

            // d. Đóng kết nối
            socket.close();
            System.out.println("Kết thúc chương trình.");
        } catch (SocketTimeoutException e) {
            System.err.println("Lỗi: Quá thời gian chờ (5s).");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
