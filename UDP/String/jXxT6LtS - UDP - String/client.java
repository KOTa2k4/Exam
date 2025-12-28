import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class UDPClient {
    public static void main(String[] args) {
        String SERVER_IP = "127.0.0.1"; // Thay bằng IP server
        int SERVER_PORT = 2208;
        String studentCode = "B15DCCN009";
        String qCode = "jXxT6LtS";

        DatagramSocket socket = null;

        try {
            // 1. Tạo socket UDP
            socket = new DatagramSocket();
            InetAddress serverAddress = InetAddress.getByName(SERVER_IP);

            // 2. Gửi thông điệp studentCode;qCode
            String message = studentCode + ";" + qCode;
            byte[] sendData = message.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddress, SERVER_PORT);
            socket.send(sendPacket);
            System.out.println("Sent to server: " + message);

            // 3. Nhận thông điệp từ server
            byte[] receiveBuffer = new byte[1024];
            DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
            socket.receive(receivePacket);

            String receivedMessage = new String(receivePacket.getData(), 0, receivePacket.getLength());
            System.out.println("Received from server: " + receivedMessage);

            // 4. Tách requestId và dữ liệu
            String[] parts = receivedMessage.split(";", 2);
            String requestId = parts[0];
            String data = parts[1];

            // 5. Tách từ và sắp xếp ngược (z -> a)
            List<String> words = Arrays.asList(data.split(" "));
            Collections.sort(words, Collections.reverseOrder());

            // 6. Gửi lại dữ liệu đã sắp xếp
            String responseMessage = requestId + ";" + String.join(",", words);
            byte[] responseData = responseMessage.getBytes();
            DatagramPacket responsePacket = new DatagramPacket(responseData, responseData.length, serverAddress, SERVER_PORT);
            socket.send(responsePacket);
            System.out.println("Sent sorted words to server: " + responseMessage);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                System.out.println("Socket closed. Program ended.");
            }
        }
    }
}
