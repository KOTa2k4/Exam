package RMI;

import java.rmi.Naming;
import java.util.Base64;

public class RMIClient {
    public static void main(String[] args) {
        String studentCode = "B23DCCN008";  // thay mã SV của bạn
        String qCode = "kiDfAiJC";          // mã câu hỏi

        try {
            // a. Kết nối tới RMI Server và lookup đối tượng
            ByteService service = (ByteService) Naming.lookup("rmi://localhost:1099/RMIByteService");

            // Nhận dữ liệu Base64 dạng byte[]
            byte[] encodedData = service.requestData(studentCode, qCode);
            String base64Str = new String(encodedData); // chuyển byte[] sang String để dễ debug
            System.out.println("Nhận dữ liệu Base64 từ server: " + base64Str);

            // b. Giải mã Base64 về dữ liệu gốc
            byte[] decodedData = Base64.getDecoder().decode(base64Str);
            System.out.print("Dữ liệu gốc sau khi giải mã: [");
            for (int i = 0; i < decodedData.length; i++) {
                System.out.print(decodedData[i]);
                if (i < decodedData.length - 1) System.out.print(", ");
            }
            System.out.println("]");

            // c. Gửi dữ liệu gốc lại server
            service.submitData(studentCode, qCode, decodedData);
            System.out.println("Đã gửi dữ liệu gốc trở lại server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
