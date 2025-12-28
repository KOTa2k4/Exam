import wsobject.ObjectService;
import wsobject.ObjectService_Service;
import wsobject.EmployeeY;

import java.util.*;

public class ClientObject {
    public static void main(String[] args) {
        try {
            String studentCode = "B22DCCN472"; // thay bằng mã của bạn
            String qCode = "Mjd9Mn40";

            ObjectService_Service service = new ObjectService_Service();
            ObjectService port = service.getObjectServicePort();

            List<EmployeeY> employees = port.requestListEmployeeY(studentCode, qCode);

            System.out.println("Danh sách nhận được từ server:");
            for (EmployeeY e : employees) {
                System.out.println(" - " + e.getName() + " | " + e.getStartDate());
            }

            // ✅ Sắp xếp theo startDate tăng dần (người vào sớm đứng trước)
            employees.sort(Comparator.comparing(
                    e -> e.getStartDate().toGregorianCalendar().getTimeInMillis()));

            System.out.println("\nDanh sách sau khi sắp xếp:");
            for (EmployeeY e : employees) {
                System.out.println(" - " + e.getName() + " | " + e.getStartDate());
            }

            port.submitListEmployeeY(studentCode, qCode, employees);

            System.out.println("\nĐã gửi danh sách nhân viên đã sắp xếp về server thành công!");
            System.out.println("Kết thúc chương trình.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
