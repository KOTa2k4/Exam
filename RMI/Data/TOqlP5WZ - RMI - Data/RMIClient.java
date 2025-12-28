package RMI;

import java.rmi.Naming;
import java.util.Arrays;

public class RMIClient {
    public static void main(String[] args) {
        String studentCode = "B15DCCN001";
        String qCode = "TOqlP5WZ";

        try {
            // 1. Kết nối tới service RMI đã đăng ký
            DataService service = (DataService) Naming.lookup("rmi://localhost/RMIDataService");

            // 2. Gọi requestData để nhận dữ liệu (chuỗi số nguyên)
            Object response = service.requestData(studentCode, qCode);
            if (!(response instanceof String)) {
                System.out.println("Dữ liệu nhận không phải là chuỗi hợp lệ!");
                return;
            }

            String input = (String) response;
            System.out.println("Dữ liệu nhận được từ server: " + input);

            // 3. Chuyển chuỗi thành mảng số nguyên
            String[] parts = input.split(",");
            int[] nums = new int[parts.length];
            for (int i = 0; i < parts.length; i++) {
                nums[i] = Integer.parseInt(parts[i].trim());
            }

            // 4. Tìm tổ hợp kế tiếp (next permutation)
            nextPermutation(nums);

            // 5. Chuyển lại thành chuỗi kết quả
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < nums.length; i++) {
                result.append(nums[i]);
                if (i < nums.length - 1)
                    result.append(",");
            }

            System.out.println("Tổ hợp kế tiếp: " + result);

            // 6. Gửi kết quả lại cho server
            service.submitData(studentCode, qCode, result.toString());

            System.out.println("Đã gửi dữ liệu kết quả về server!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ⚙️ Hàm tìm tổ hợp kế tiếp (thuật toán next_permutation)
    private static void nextPermutation(int[] nums) {
        int n = nums.length;
        int i = n - 2;

        // B1: Tìm phần tử đầu tiên giảm dần từ cuối
        while (i >= 0 && nums[i] >= nums[i + 1])
            i--;

        if (i >= 0) {
            // B2: Tìm phần tử nhỏ nhất lớn hơn nums[i] ở bên phải
            int j = n - 1;
            while (nums[j] <= nums[i])
                j--;
            swap(nums, i, j);
        }

        // B3: Đảo ngược phần còn lại bên phải i
        reverse(nums, i + 1, n - 1);
    }

    private static void swap(int[] a, int i, int j) {
        int tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }

    private static void reverse(int[] a, int l, int r) {
        while (l < r)
            swap(a, l++, r--);
    }
}
