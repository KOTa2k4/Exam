import java.io.*;
import java.net.*;
import java.math.BigInteger;

public class ClientUDPBigInt {
    public static void main(String[] args) {
        String host = "localhost"; // hoặc IP server
        int port = 2207;

        try (DatagramSocket socket = new DatagramSocket()) {
            // a. Gửi thông điệp ";studentCode;qCode"
            String studentCode = "B15DCCN010";
            String qCode = "D3F9A7B8";
            String message = ";" + studentCode + ";" + qCode;

            byte[] sendData = message.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(
                    sendData, sendData.length,
                    InetAddress.getByName(host), port
            );
            socket.send(sendPacket);
            System.out.println("Sent: " + message);

            // b. Nhận thông điệp "requestId;a;b"
            byte[] receiveData = new byte[65535];
            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
            socket.receive(receivePacket);

            String received = new String(receivePacket.getData(), 0, receivePacket.getLength()).trim();
            System.out.println("Received: " + received);

            String[] parts = received.split(";");
            if (parts.length != 3) {
                System.out.println("Invalid response format!");
                return;
            }
            String requestId = parts[0];
            BigInteger a = new BigInteger(parts[1]);
            BigInteger b = new BigInteger(parts[2]);

            // c. Tính sum và difference
            BigInteger sum = a.add(b);
            BigInteger diff = a.subtract(b);

            String result = requestId + ";" + sum + ";" + diff;
            byte[] sendBack = result.getBytes();
            DatagramPacket sendBackPacket = new DatagramPacket(
                    sendBack, sendBack.length,
                    InetAddress.getByName(host), port
            );
            socket.send(sendBackPacket);
            System.out.println("Sent result: " + result);

            // d. Đóng socket
            socket.close();
            System.out.println("Connection closed.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
