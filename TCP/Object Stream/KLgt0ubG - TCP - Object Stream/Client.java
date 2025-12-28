import java.io.*;
import java.net.*;
import java.util.*;

public class Client {
    public static void main(String[] args) {
        String host = "203.162.10.109"; // hoặc IP server
        int port = 2209;
        String studentCode = "B22DCCN472";
        String qCode = "KLgt0ubG";

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000); // giới hạn thời gian 5 giây

            // === Sử dụng Object Streams ===
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());

            // 1) Gửi mã sinh viên + mã câu hỏi
            String message = studentCode + ";" + qCode;
            oos.writeObject(message);
            oos.flush();
            System.out.println("Đã gửi: " + message);

            // 2) Nhận đối tượng Customer từ server
            Customer customer = (Customer) ois.readObject();
            System.out.println("Nhận từ server: " + customer);

            // 3) Chuẩn hóa thông tin
            normalizeCustomer(customer);

            System.out.println("Sau khi chuẩn hóa: " + customer);

            // Gửi lại đối tượng đã chỉnh sửa
            oos.writeObject(customer);
            oos.flush();
            System.out.println("Đã gửi đối tượng Customer đã chuẩn hóa lên server.");

            // 4) Đóng kết nối
            System.out.println("Hoàn tất, đóng kết nối.");
        } catch (SocketTimeoutException e) {
            System.err.println("Hết thời gian chờ server (timeout 5s).");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Hàm chuẩn hóa thông tin khách hàng theo yêu cầu:
     * - Tên: "nguyen van hai duong" -> "DUONG, Nguyen Van Hai"
     * - Ngày sinh: mm-dd-yyyy -> dd/mm/yyyy
     * - userName: "nguyen van hai duong" -> "nvhduong"
     */
    private static void normalizeCustomer(Customer c) {
        if (c == null || c.getName() == null || c.getDayOfBirth() == null)
            return;

        // Chuẩn hóa tên
        String name = c.getName().trim().toLowerCase();
        String[] parts = name.split("\\s+");
        if (parts.length == 0)
            return;

        String lastName = parts[parts.length - 1];
        StringBuilder firstMiddle = new StringBuilder();
        for (int i = 0; i < parts.length - 1; i++) {
            firstMiddle.append(Character.toUpperCase(parts[i].charAt(0)))
                    .append(parts[i].substring(1))
                    .append(" ");
        }

        String normalizedName = lastName.toUpperCase() + ", " + firstMiddle.toString().trim();
        c.setName(normalizedName);

        // Chuẩn hóa ngày sinh mm-dd-yyyy -> dd/mm/yyyy
        String[] dobParts = c.getDayOfBirth().split("-");
        if (dobParts.length == 3) {
            c.setDayOfBirth(dobParts[1] + "/" + dobParts[0] + "/" + dobParts[2]);
        }

        // Tạo userName: chữ cái đầu của các từ trừ từ cuối + từ cuối đầy đủ
        StringBuilder username = new StringBuilder();
        for (int i = 0; i < parts.length - 1; i++) {
            username.append(parts[i].charAt(0));
        }
        username.append(lastName);
        c.setUserName(username.toString().toLowerCase());
    }
}
