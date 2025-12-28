import java.io.*;
import java.net.*;

public class TCPClient_IoiQnxZ3 {
    public static void main(String[] args) {
        String host = "localhost"; // hoặc địa chỉ IP của server
        int port = 2207;
        String studentCode = "B15DCCN999";
        String qCode = "IoiQnxZ3";

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000); // timeout tối đa 5 giây

            // Tạo luồng data
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

            // a. Gửi mã sinh viên và mã câu hỏi
            String message = studentCode + ";" + qCode;
            dos.writeUTF(message);
            dos.flush();
            System.out.println("Đã gửi: " + message);

            // b. Nhận số nguyên từ server
            int number = dis.readInt();
            System.out.println("Nhận từ server số nguyên: " + number);

            // c. Chuyển đổi sang nhị phân và thập lục phân
            String binary = Integer.toBinaryString(number);
            String hex = Integer.toHexString(number).toUpperCase();

            String result = binary + ";" + hex;
            System.out.println("Chuỗi chuyển đổi: " + result);

            // Gửi kết quả lên server
            dos.writeUTF(result);
            dos.flush();
            System.out.println("Đã gửi kết quả lên server.");

            // d. Đóng kết nối
            System.out.println("Hoàn tất, đóng kết nối.");
        } catch (SocketTimeoutException e) {
            System.err.println("Hết thời gian chờ server (timeout 5s).");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
