import UDP.Student;
import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        InetAddress serverAddr = InetAddress.getByName("localhost");
        int serverPort = 2209;

        // a. Gửi request
        String studentCode = "B15DCCN001"; // thay MSSV thật
        String qCode = "L76ZMEOw"; // mã câu hỏi
        String request = ";" + studentCode + ";" + qCode;

        byte[] sendData = request.getBytes();
        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddr, serverPort);
        socket.send(sendPacket);

        // b. Nhận dữ liệu từ server
        byte[] receiveBuffer = new byte[4096];
        DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
        socket.receive(receivePacket);

        ByteArrayInputStream bais = new ByteArrayInputStream(receivePacket.getData(), 0, receivePacket.getLength());
        DataInputStream dis = new DataInputStream(bais);

        // đọc requestId (8 byte đầu)
        byte[] requestIdBytes = new byte[8];
        dis.readFully(requestIdBytes);
        String requestId = new String(requestIdBytes);

        // đọc đối tượng Student
        ObjectInputStream ois = new ObjectInputStream(dis);
        Student st = (Student) ois.readObject();
        System.out.println("Nhận từ server (chưa xử lý): " + st);

        // c. Xử lý
        st.setName(normalizeName(st.getName()));
        st.setEmail(genEmail(st.getName()));

        System.out.println("Sau khi xử lý: " + st);

        // gửi lại server
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.write(requestIdBytes);
        ObjectOutputStream oos = new ObjectOutputStream(dos);
        oos.writeObject(st);
        oos.flush();

        byte[] responseData = baos.toByteArray();
        DatagramPacket responsePacket = new DatagramPacket(responseData, responseData.length, serverAddr, serverPort);
        socket.send(responsePacket);

        socket.close();
        System.out.println("Đã gửi lại Student đã xử lý cho server.");
    }

    // chuẩn hóa tên: mỗi từ chỉ viết hoa chữ cái đầu
    private static String normalizeName(String raw) {
        String[] parts = raw.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String s : parts) {
            sb.append(Character.toUpperCase(s.charAt(0)))
                    .append(s.substring(1))
                    .append(" ");
        }
        return sb.toString().trim();
    }

    // tạo email: tên + chữ cái đầu họ và tên đệm + @ptit.edu.vn
    private static String genEmail(String normalizedName) {
        String[] parts = normalizedName.split("\\s+");
        String lastName = parts[parts.length - 1].toLowerCase(); // tên chính
        StringBuilder sb = new StringBuilder(lastName);
        for (int i = 0; i < parts.length - 1; i++) {
            sb.append(Character.toLowerCase(parts[i].charAt(0)));
        }
        sb.append("@ptit.edu.vn");
        return sb.toString();
    }
}
