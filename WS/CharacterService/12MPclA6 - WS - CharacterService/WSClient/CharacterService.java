package WSClient;

import javax.jws.WebMethod;
import javax.jws.WebService;
import java.util.List;

@WebService(targetNamespace = "http://RMI/")
public interface CharacterService {
    @WebMethod
    String requestString(String studentCode, String qCode);

    @WebMethod
    void submitCharacterStringArray(String studentCode, String qCode, List<String> data);
}
