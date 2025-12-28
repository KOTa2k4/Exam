import java.net.*;
import java.io.*;

public class UDPClientNormalize {
    public static void main(String[] args) {
        String host = "localhost"; // hoặc IP của server
        int port = 2208;
        String studentCode = "B15DCCN001";
        String qCode = "Jr9J8mXn";

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(5000); // timeout 5s

            // a. Gửi chuỗi ";studentCode;qCode"
            String requestMsg = ";" + studentCode + ";" + qCode;
            byte[] sendData = requestMsg.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(
                    sendData, sendData.length, InetAddress.getByName(host), port);
            socket.send(sendPacket);
            System.out.println("Đã gửi: " + requestMsg);

            // b. Nhận thông điệp "requestId;data"
            byte[] buffer = new byte[4096];
            DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
            socket.receive(receivePacket);
            String received = new String(receivePacket.getData(), 0, receivePacket.getLength()).trim();
            System.out.println("Nhận từ server: " + received);

            // Tách requestId và data
            String[] parts = received.split(";", 2);
            if (parts.length < 2) {
                System.err.println("Thông điệp không hợp lệ.");
                return;
            }
            String requestId = parts[0];
            String data = parts[1];

            // c. Chuẩn hóa data
            String normalized = normalize(data);
            System.out.println("Chuỗi chuẩn hóa: " + normalized);

            // Gửi lại theo format "requestId;data"
            String response = requestId + ";" + normalized;
            byte[] responseBytes = response.getBytes();
            DatagramPacket responsePacket = new DatagramPacket(
                    responseBytes, responseBytes.length,
                    receivePacket.getAddress(), receivePacket.getPort());
            socket.send(responsePacket);
            System.out.println("Đã gửi lại: " + response);

            // d. Đóng socket
            System.out.println("Kết thúc chương trình.");
        } catch (SocketTimeoutException e) {
            System.err.println("Timeout sau 5s không nhận được dữ liệu.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Hàm chuẩn hóa: chữ cái đầu in hoa, còn lại in thường
    private static String normalize(String input) {
        String[] words = input.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty()) {
                sb.append(Character.toUpperCase(w.charAt(0)))
                  .append(w.substring(1))
                  .append(" ");
            }
        }
        return sb.toString().trim();
    }
}
