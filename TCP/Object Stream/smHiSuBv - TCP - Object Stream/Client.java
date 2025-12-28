import java.io.*;
import java.net.*;
import TCP.Product;

public class Client {
    public static void main(String[] args) {
        String host = "203.162.10.109";
        int port = 2209;

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000); // timeout 5s

            // Tạo luồng object
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            // a. Gửi chuỗi studentCode;qCode
            String studentCode = "B22DCCN472";
            String qCode = "1E08CA31";
            String message = studentCode + ";" + qCode;
            out.writeObject(message);
            out.flush();
            System.out.println("Sent: " + message);

            // b. Nhận đối tượng Product từ server
            Object obj = in.readObject();
            if (obj instanceof Product) {
                Product product = (Product) obj;
                System.out.println("Received Product: " + product);

                // c. Tính discount = tổng các chữ số trong phần nguyên của price
                long integerPart = (long) product.getPrice();
                int sumDigits = 0;
                while (integerPart > 0) {
                    sumDigits += integerPart % 10;
                    integerPart /= 10;
                }

                product.setDiscount(sumDigits);

                // Gửi lại đối tượng đã được cập nhật
                out.writeObject(product);
                out.flush();
                System.out.println("Sent updated Product: " + product);
            }

            // d. Đóng kết nối
            in.close();
            out.close();
            socket.close();
            System.out.println("Connection closed.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
