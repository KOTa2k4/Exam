import wsclient.DataService;
import wsclient.DataService_Service;

import java.util.*;

public class ClientData {
    public static void main(String[] args) {
        try {
            // --- Thông tin sinh viên và mã câu hỏi ---
            String studentCode = "B22DCCN472"; // Thay bằng mã của bạn
            String qCode = "w8KKSHBD";

            // --- (a) Kết nối dịch vụ ---
            DataService_Service service = new DataService_Service();
            DataService port = service.getDataServicePort();

            // --- Gọi hàm getData ---
            List<Integer> numbers = port.getData(studentCode, qCode);
            System.out.println("Danh sách số nhận được từ server: " + numbers);

            // --- (b) Chuyển từng số sang nhị phân ---
            List<String> binaryList = new ArrayList<>();
            for (Integer num : numbers) {
                String bin = Integer.toBinaryString(num);
                binaryList.add(bin);
            }

            System.out.println("Danh sách chuỗi nhị phân: " + binaryList);

            // --- (c) Gửi danh sách chuỗi về server ---
            port.submitDataStringArray(studentCode, qCode, binaryList);

            System.out.println("Đã gửi dữ liệu nhị phân về server thành công!");
            System.out.println("Kết thúc chương trình.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
