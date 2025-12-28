package UDP;

import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ClientEmployee {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 2209;

        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress serverAddr = InetAddress.getByName(host);

            // a. Gửi thông điệp ";studentCode;qCode"
            String studentCode = "B23DCCN006"; // thay bằng mã SV của bạn
            String qCode = "cbxGJGCM";
            String request = ";" + studentCode + ";" + qCode;

            byte[] sendData = request.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, serverAddr, port);
            socket.send(sendPacket);

            // b. Nhận phản hồi
            byte[] buffer = new byte[8192];
            DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
            socket.receive(receivePacket);

            byte[] data = receivePacket.getData();
            String requestId = new String(data, 0, 8);
            System.out.println("RequestId: " + requestId);

            // Giải tuần tự Employee
            ByteArrayInputStream bais = new ByteArrayInputStream(data, 8, receivePacket.getLength() - 8);
            ObjectInputStream ois = new ObjectInputStream(bais);
            Employee emp = (Employee) ois.readObject();
            ois.close();

            System.out.println("Received Employee: " + emp);

            // c. Chuẩn hóa dữ liệu
            emp.setName(normalizeName(emp.getName()));
            emp.setSalary(increaseSalary(emp.getSalary(), emp.getHireDate()));
            emp.setHireDate(normalizeDate(emp.getHireDate()));

            System.out.println("Normalized Employee: " + emp);

            // d. Gửi lại về server
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(emp);
            oos.flush();

            byte[] empData = baos.toByteArray();
            byte[] finalData = new byte[8 + empData.length];

            System.arraycopy(requestId.getBytes(), 0, finalData, 0, 8);
            System.arraycopy(empData, 0, finalData, 8, empData.length);

            DatagramPacket sendBack = new DatagramPacket(finalData, finalData.length, serverAddr, port);
            socket.send(sendBack);

            System.out.println("Sent normalized Employee back to server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Viết hoa chữ cái đầu mỗi từ
    private static String normalizeName(String name) {
        String[] words = name.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            sb.append(Character.toUpperCase(w.charAt(0)))
                    .append(w.substring(1))
                    .append(" ");
        }
        return sb.toString().trim();
    }

    // Tăng salary theo tổng các chữ số của năm
    private static double increaseSalary(double salary, String hireDate) {
        try {
            String year = hireDate.substring(0, 4);
            int sumDigits = 0;
            for (char c : year.toCharArray()) {
                sumDigits += c - '0';
            }
            return salary * (1 + sumDigits / 100.0); // tăng x%
        } catch (Exception e) {
            return salary;
        }
    }

    // yyyy-mm-dd -> dd/MM/yyyy
    private static String normalizeDate(String date) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd").parse(date);
            return new SimpleDateFormat("dd/MM/yyyy").format(d);
        } catch (Exception e) {
            return date;
        }
    }
}
