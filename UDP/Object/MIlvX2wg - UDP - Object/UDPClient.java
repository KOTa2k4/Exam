package UDP;

import java.io.*;
import java.net.*;
import java.util.*;

public class UDPClient {

    public static void main(String[] args) {
        String host = "localhost";
        int port = 2209;
        String studentCode = "B15DCCN001";
        String qCode = "MIlvX2wg";

        try (DatagramSocket socket = new DatagramSocket()) {

            // ====== (1) Gửi mã sinh viên + mã câu hỏi ======
            String request = ";" + studentCode + ";" + qCode;
            byte[] sendData = request.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length,
                    InetAddress.getByName(host), port);
            socket.send(sendPacket);
            System.out.println("Đã gửi: " + request);

            // ====== (2) Nhận phản hồi chứa 8 byte requestId + object Product ======
            byte[] receiveData = new byte[4096];
            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
            socket.receive(receivePacket);

            // Lấy 8 byte đầu là requestId
            byte[] idBytes = Arrays.copyOfRange(receiveData, 0, 8);
            String requestId = new String(idBytes).trim();

            // Phần còn lại là đối tượng Product
            byte[] objBytes = Arrays.copyOfRange(receiveData, 8, receivePacket.getLength());
            ByteArrayInputStream bais = new ByteArrayInputStream(objBytes);
            ObjectInputStream ois = new ObjectInputStream(bais);
            Product product = (Product) ois.readObject();

            System.out.println("Nhận được requestId: " + requestId);
            System.out.println("Sản phẩm gốc từ server: " + product);

            // ====== (3) Chuẩn hóa lại thông tin sai ======
            // a) Đảo ngược từ đầu tiên và từ cuối cùng trong tên
            String correctedName = fixProductName(product.getName());

            // b) Đảo ngược số lượng (ví dụ: 9981 -> 1899)
            int correctedQuantity = reverseNumber(product.getQuantity());

            product.setName(correctedName);
            product.setQuantity(correctedQuantity);

            System.out.println("Sau khi sửa: " + product);

            // ====== (4) Gửi lại dữ liệu gồm 8 byte requestId + object Product ======
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(product);
            oos.flush();

            byte[] productBytes = baos.toByteArray();
            byte[] sendBack = new byte[8 + productBytes.length];
            System.arraycopy(idBytes, 0, sendBack, 0, 8);
            System.arraycopy(productBytes, 0, sendBack, 8, productBytes.length);

            DatagramPacket sendBackPacket = new DatagramPacket(sendBack, sendBack.length,
                    InetAddress.getByName(host), port);
            socket.send(sendBackPacket);
            System.out.println("Đã gửi lại đối tượng đã sửa về server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Hàm sửa tên: đổi chỗ từ đầu tiên và cuối cùng
    private static String fixProductName(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length <= 1)
            return name;
        String temp = parts[0];
        parts[0] = parts[parts.length - 1];
        parts[parts.length - 1] = temp;
        return String.join(" ", parts);
    }

    // Hàm đảo ngược số lượng (ví dụ: 9981 -> 1899)
    private static int reverseNumber(int num) {
        String reversed = new StringBuilder(String.valueOf(num)).reverse().toString();
        return Integer.parseInt(reversed);
    }
}
