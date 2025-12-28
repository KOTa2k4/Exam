
package RMI;

import java.rmi.Naming;
import java.util.Arrays;
import java.util.Collections;

public class RMIClient {
    public static void main(String[] args) {
        String studentCode = "B23DCCN007"; // thay bằng mã SV của bạn
        String qCode = "vc7Mg5TU";        // mã câu hỏi

        try {
            // a. Lookup tới RMIDataService
            DataService service = (DataService) Naming.lookup("rmi://localhost:1099/RMIDataService");

            // Nhận dữ liệu từ server
            Object obj = service.requestData(studentCode, qCode);
            String data = (String) obj;
            System.out.println("Nhận dữ liệu từ server: " + data);

            // Chuỗi có dạng "3,1,5,12,2,11; 3"
            String[] parts = data.split(";");
            String[] arrStr = parts[0].trim().split(",");
            int K = Integer.parseInt(parts[1].trim());

            Integer[] numbers = Arrays.stream(arrStr)
                                      .map(String::trim)
                                      .map(Integer::parseInt)
                                      .toArray(Integer[]::new);

            // b. Tìm phần tử lớn thứ K
            Arrays.sort(numbers, Collections.reverseOrder()); // sắp xếp giảm dần
            int kthLargest = numbers[K - 1];
            System.out.println("Phần tử lớn thứ " + K + " là: " + kthLargest);

            // c. Gửi kết quả về server
            service.submitData(studentCode, qCode, kthLargest);
            System.out.println("Đã gửi kết quả về server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
