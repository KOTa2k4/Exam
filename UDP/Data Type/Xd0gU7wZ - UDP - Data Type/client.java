import java.io.*;
import java.net.*;

public class UDPClient_Xd0gU7wZ {
    public static void main(String[] args) {
        String host = "localhost"; // hoặc IP của server
        int port = 2207;
        String studentCode = "B15DCCN011";
        String qCode = "Xd0gU7wZ";

        DatagramSocket socket = null;

        try {
            socket = new DatagramSocket();
            socket.setSoTimeout(5000); // timeout tối đa 5 giây

            InetAddress serverAddress = InetAddress.getByName(host);

            // a. Gửi thông điệp ";studentCode;qCode"
            String message = ";" + studentCode + ";" + qCode;
            byte[] sendData = message.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddress, port);
            socket.send(sendPacket);
            System.out.println("Đã gửi: " + message);

            // b. Nhận phản hồi từ server (requestId;num)
            byte[] recvBuf = new byte[1024];
            DatagramPacket recvPacket = new DatagramPacket(recvBuf, recvBuf.length);
            socket.receive(recvPacket);

            String received = new String(recvPacket.getData(), 0, recvPacket.getLength()).trim();
            System.out.println("Nhận từ server: " + received);

            // Phân tách requestId và num
            String[] parts = received.split(";");
            if (parts.length != 2) {
                System.err.println("Định dạng phản hồi không hợp lệ!");
                return;
            }

            String requestId = parts[0].trim();
            String numStr = parts[1].trim();

            // c. Tính tổng chữ số của num
            int sum = 0;
            for (char c : numStr.toCharArray()) {
                if (Character.isDigit(c)) sum += (c - '0');
            }

            String response = requestId + ";" + sum;
            byte[] sendSum = response.getBytes();
            DatagramPacket sumPacket = new DatagramPacket(sendSum, sendSum.length, serverAddress, port);
            socket.send(sumPacket);
            System.out.println("Đã gửi kết quả: " + response);

            // d. Đóng kết nối
            System.out.println("Hoàn tất, đóng socket.");

        } catch (SocketTimeoutException e) {
            System.err.println("Hết thời gian chờ phản hồi từ server (timeout 5s).");
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (socket != null && !socket.isClosed()) socket.close();
        }
    }
}
