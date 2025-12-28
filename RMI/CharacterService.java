package RMI;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface CharacterService extends Remote {
    // Nhận chuỗi đầu vào từ server
    String requestCharacter(String studentCode, String qCode) throws RemoteException;

    // Gửi chuỗi kết quả trở lại server
    void submitCharacter(String studentCode, String qCode, String strSubmit) throws RemoteException;
}
