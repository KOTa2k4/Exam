
import java.io.*;
import java.net.Socket;

public class TCPRLEClient {
    public static void main(String[] args) {
        String studentCode = "B15DCCN999"; // thay bằng mã SV thật
        String qCode = "OgmEXUqm";         // mã câu hỏi
        String host = "localhost";         // đổi sang Exam_IP khi thi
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
            writer.newLine();
            writer.flush();

            // b. Nhận dữ liệu từ server
            String data = reader.readLine();
            System.out.println("Nhận từ server: " + data);

            // c. Xử lý: đảo ngược từ + nén RLE
            String[] words = data.split("\\s+");
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < words.length; i++) {
                String reversed = new StringBuilder(words[i]).reverse().toString();
                String rle = encodeRLE(reversed);
                result.append(rle);
                if (i < words.length - 1) {
                    result.append(" ");
                }
            }

            String finalResult = result.toString();
            System.out.println("Kết quả xử lý: " + finalResult);

            // Gửi kết quả lên server
            writer.write(finalResult);
            writer.newLine();
            writer.flush();
            System.out.println("Đã gửi kết quả về server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Hàm RLE: ví dụ "aabb" -> "a2b2"
    private static String encodeRLE(String s) {
        if (s.isEmpty()) return "";
        StringBuilder encoded = new StringBuilder();
        int count = 1;
        for (int i = 1; i <= s.length(); i++) {
            if (i < s.length() && s.charAt(i) == s.charAt(i - 1)) {
                count++;
            } else {
                encoded.append(s.charAt(i - 1));
                if (count > 1) {
                    encoded.append(count);
                }
                count = 1;
            }
        }
        return encoded.toString();
    }
}

