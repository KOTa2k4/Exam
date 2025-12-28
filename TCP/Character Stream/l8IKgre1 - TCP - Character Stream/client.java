import java.io.*;
import java.net.Socket;
import java.util.*;

public class TCPWordSortClient {
    public static void main(String[] args) {
        String studentCode = "B15DCCN999"; // thay bằng mã sinh viên thật
        String qCode = "l8IKgre1";         // mã câu hỏi
        String host = "localhost";         // đổi thành Exam_IP khi thi
        int port = 2208;

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000); // timeout 5s

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream()));

            // a. Gửi "studentCode;qCode"
            String request = studentCode + ";" + qCode;
            writer.write(request);
            writer.newLine(); // kết thúc dòng
            writer.flush();

            // b. Nhận chuỗi từ server
            String data = reader.readLine();
            System.out.println("Nhận từ server: " + data);

            // c. Sắp xếp từ theo độ dài, giữ thứ tự khi cùng độ dài
            String[] words = data.split("\\s+");
            List<String> wordList = Arrays.asList(words);

            wordList.sort(Comparator.comparingInt(String::length));

            // Ghép lại thành chuỗi với ", "
            String result = String.join(", ", wordList);
            System.out.println("Kết quả sau xử lý: " + result);

            // Gửi kết quả lên server
            writer.write(result);
            writer.newLine();
            writer.flush();
            System.out.println("Đã gửi kết quả về server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
