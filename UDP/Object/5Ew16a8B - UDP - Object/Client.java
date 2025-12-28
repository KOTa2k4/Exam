
import UDP.Customer;
import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        InetAddress serverAddr = InetAddress.getByName("localhost");
        int serverPort = 2209;

        // 1. Gửi request
        String studentCode = "B15DCCN001"; // thay bằng MSSV thật
        String qCode = "5Ew16a8B"; // mã câu hỏi
        String request = ";" + studentCode + ";" + qCode;

        byte[] sendData = request.getBytes();
        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddr, serverPort);
        socket.send(sendPacket);

        // 2. Nhận dữ liệu từ server
        byte[] receiveBuffer = new byte[4096];
        DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
        socket.receive(receivePacket);

        ByteArrayInputStream bais = new ByteArrayInputStream(receivePacket.getData(), 0, receivePacket.getLength());
        DataInputStream dis = new DataInputStream(bais);

        // đọc requestId (8 byte đầu)
        byte[] requestIdBytes = new byte[8];
        dis.readFully(requestIdBytes);
        String requestId = new String(requestIdBytes);

        // đọc đối tượng Customer
        ObjectInputStream ois = new ObjectInputStream(dis);
        Customer c = (Customer) ois.readObject();
        System.out.println("Nhận từ server (chưa sửa): " + c);

        // 3. Sửa thông tin
        c.setName(fixName(c.getName()));
        c.setDayOfBirth(fixDate(c.getDayOfBirth()));
        c.setUserName(genUserName(c.getName()));

        System.out.println("Sau khi sửa: " + c);

        // 4. Gửi lại server
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.write(requestIdBytes);
        ObjectOutputStream oos = new ObjectOutputStream(dos);
        oos.writeObject(c);
        oos.flush();

        byte[] responseData = baos.toByteArray();
        DatagramPacket responsePacket = new DatagramPacket(responseData, responseData.length, serverAddr, serverPort);
        socket.send(responsePacket);

        socket.close();
        System.out.println("Đã gửi lại khách hàng đã sửa cho server.");
    }

    // chuẩn hóa tên: duong -> DUONG, Nguyen Van Hai
    private static String fixName(String wrongName) {
        String[] parts = wrongName.trim().toLowerCase().split("\\s+");
        String last = parts[parts.length - 1].toUpperCase();
        StringBuilder middle = new StringBuilder();
        for (int i = 0; i < parts.length - 1; i++) {
            middle.append(Character.toUpperCase(parts[i].charAt(0)))
                    .append(parts[i].substring(1)).append(" ");
        }
        return last + ", " + middle.toString().trim();
    }

    // chuyển mm-dd-yyyy -> dd/mm/yyyy
    private static String fixDate(String wrongDate) {
        String[] parts = wrongDate.split("-");
        return parts[1] + "/" + parts[0] + "/" + parts[2];
    }

    // tạo username
    private static String genUserName(String fixedName) {
        // fixedName dạng: "DUONG, Nguyen Van Hai"
        String[] parts = fixedName.split(",\\s*");
        String last = parts[0].toLowerCase();
        String[] others = parts[1].split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String s : others) {
            sb.append(Character.toLowerCase(s.charAt(0)));
        }
        sb.append(last);
        return sb.toString();
    }
}
