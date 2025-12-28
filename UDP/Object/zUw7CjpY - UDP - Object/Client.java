package zUw7CjpY_UDP_Object;

import zUw7CjpY_UDP_Object.UDP.Product;
import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        InetAddress serverAddr = InetAddress.getByName("203.162.10.109");
        int serverPort = 2209;

        String studentCode = "B22DCCN472";
        String qCode = "zUw7CjpY";
        String request = ";" + studentCode + ";" + qCode;

        byte[] sendData = request.getBytes();
        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddr, serverPort);
        socket.send(sendPacket);

        byte[] receiveBuffer = new byte[4096];
        DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
        socket.receive(receivePacket);

        ByteArrayInputStream bais = new ByteArrayInputStream(receivePacket.getData(), 0, receivePacket.getLength());
        DataInputStream dis = new DataInputStream(bais);

        byte[] requestIdBytes = new byte[8];
        dis.readFully(requestIdBytes);
        String requestId = new String(requestIdBytes);

        ObjectInputStream ois = new ObjectInputStream(dis);
        Product p = (Product) ois.readObject();
        System.out.println("Nhận từ server (bị sai): " + p);

        // sửa
        p.setName(fixName(p.getName()));
        p.setQuantity(fixQuantity(p.getQuantity()));
        System.out.println("Sau khi sửa: " + p);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.write(requestIdBytes);
        ObjectOutputStream oos = new ObjectOutputStream(dos);
        oos.writeObject(p);
        oos.flush();

        byte[] responseData = baos.toByteArray();
        DatagramPacket responsePacket = new DatagramPacket(responseData, responseData.length, serverAddr, serverPort);
        socket.send(responsePacket);

        socket.close();
        System.out.println("Đã gửi lại sản phẩm đã sửa cho server.");
    }

    private static String fixName(String wrongName) {
        String[] parts = wrongName.split(" ");
        String tmp = parts[0];
        parts[0] = parts[parts.length - 1];
        parts[parts.length - 1] = tmp;
        return String.join(" ", parts);
    }

    private static int fixQuantity(int wrongQuantity) {
        String s = String.valueOf(wrongQuantity);
        String reversed = new StringBuilder(s).reverse().toString();
        return Integer.parseInt(reversed);
    }
}
