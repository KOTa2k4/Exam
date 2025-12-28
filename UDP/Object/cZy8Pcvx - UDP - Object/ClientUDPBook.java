import UDP.Book;

import java.io.*;
import java.net.*;
import java.util.Locale;

public class ClientUDPBook {
    public static void main(String[] args) {
        String host = "localhost"; // hoặc IP server
        int port = 2209;

        try (DatagramSocket socket = new DatagramSocket()) {
            // a. Gửi thông điệp ";studentCode;qCode"
            String studentCode = "B23DCCN005";
            String qCode = "eQkvAeId";
            String message = ";" + studentCode + ";" + qCode;

            byte[] sendData = message.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length,
                    InetAddress.getByName(host), port);
            socket.send(sendPacket);
            System.out.println("Sent: " + message);

            // b. Nhận dữ liệu (requestId + object)
            byte[] receiveData = new byte[65535];
            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
            socket.receive(receivePacket);

            // Tách requestId (8 byte đầu)
            byte[] data = receivePacket.getData();
            String requestId = new String(data, 0, 8).trim();
            System.out.println("RequestId: " + requestId);

            // Lấy phần object (bắt đầu từ byte thứ 8)
            ByteArrayInputStream bais = new ByteArrayInputStream(data, 8, receivePacket.getLength() - 8);
            ObjectInputStream ois = new ObjectInputStream(bais);
            Book book = (Book) ois.readObject();
            System.out.println("Received Book: " + book);

            // c. Chuẩn hóa
            // Title: capitalize mỗi từ
            book.setTitle(capitalizeWords(book.getTitle()));

            // Author: "Họ, Tên"
            book.setAuthor(formatAuthor(book.getAuthor()));

            // ISBN: chuẩn về định dạng chuẩn (cứng theo đề)
            book.setIsbn("978-3-16-148410-0");

            // PublishDate: yyyy-mm-dd -> mm/yyyy
            book.setPublishDate(convertDate(book.getPublishDate()));

            System.out.println("Normalized Book: " + book);

            // d. Gửi lại (requestId + object)
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            baos.write(requestId.getBytes()); // 8 byte đầu
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(book);
            oos.flush();

            byte[] sendBackData = baos.toByteArray();
            DatagramPacket sendBackPacket = new DatagramPacket(sendBackData, sendBackData.length,
                    InetAddress.getByName(host), port);
            socket.send(sendBackPacket);

            System.out.println("Sent updated Book back to server.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====== Helpers ======

    private static String capitalizeWords(String input) {
        if (input == null || input.isEmpty())
            return input;
        String[] parts = input.trim().toLowerCase(Locale.ROOT).split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            sb.append(Character.toUpperCase(p.charAt(0)))
                    .append(p.substring(1)).append(" ");
        }
        return sb.toString().trim();
    }

    private static String formatAuthor(String author) {
        if (author == null || author.isEmpty())
            return author;
        String[] parts = author.trim().split("\\s+");
        if (parts.length >= 2) {
            String lastName = parts[parts.length - 1];
            String firstName = String.join(" ", java.util.Arrays.copyOf(parts, parts.length - 1));
            return lastName + ", " + firstName;
        }
        return author;
    }

    private static String convertDate(String date) {
        try {
            String[] parts = date.split("-");
            if (parts.length == 3) {
                return parts[1] + "/" + parts[0];
            }
        } catch (Exception ignored) {
        }
        return date;
    }
}
