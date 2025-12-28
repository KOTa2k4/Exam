import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Arrays;

public class UDPClientMaxMin {
    public static void main(String[] args) {
        String SERVER_IP = "127.0.0.1"; // Thay bằng IP server nếu khác
        int SERVER_PORT = 2207;
        String studentCode = "B15DCCN001";
        String qCode = "2O8pqnIJ";

        DatagramSocket socket = null;

        try {
            // 1. Tạo socket UDP
            socket = new DatagramSocket();
            InetAddress serverAddress = InetAddress.getByName(SERVER_IP);

            // 2. Gửi thông điệp ";studentCode;qCode"
            String message = ";" + studentCode + ";" + qCode;
            byte[] sendData = message.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddress, SERVER_PORT);
            socket.send(sendPacket);
            System.out.println("Sent to server: " + message);

            // 3. Nhận thông điệp từ server
            byte[] receiveBuffer = new byte[2048]; // buffer lớn để nhận 50 số nguyên
            DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
            socket.receive(receivePacket);

            String receivedMessage = new String(receivePacket.getData(), 0, receivePacket.getLength());
            System.out.println("Received from server: " + receivedMessage);

            // 4. Tách requestId và dãy số
            String[] parts = receivedMessage.split(";", 2);
            String requestId = parts[0];
            String[] numbersStr = parts[1].split(",");
            int[] numbers = Arrays.stream(numbersStr).mapToInt(s -> Integer.parseInt(s.trim())).toArray();

            // 5. Tìm max và min
            int max = Arrays.stream(numbers).max().orElseThrow();
            int min = Arrays.stream(numbers).min().orElseThrow();

            // 6. Gửi lại thông điệp theo định dạng "requestId;max,min"
            String responseMessage = requestId + ";" + max + "," + min;
            byte[] responseData = responseMessage.getBytes();
            DatagramPacket responsePacket = new DatagramPacket(responseData, responseData.length, serverAddress,
                    SERVER_PORT);
            socket.send(responsePacket);
            System.out.println("Sent max and min to server: " + responseMessage);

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
