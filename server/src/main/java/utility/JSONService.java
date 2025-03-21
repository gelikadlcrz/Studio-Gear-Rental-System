package utility;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.scene.image.Image;
import model.Admin;
import model.Gear;

import java.io.ByteArrayInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public class JSONService {

    Gson gson;

    public List<Gear> readGearListingsFromJSONFile(String path) throws IOException {
        gson = new Gson();

        try (FileReader fileReader = new FileReader(path)) {
            Type gearListType = new TypeToken<List<Gear>>(){}.getType();
            return gson.fromJson(fileReader, gearListType);
            // continue
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Admin createAdminFromMap(Map<String, Object> adminMap) {
        try {
            Admin admin = new Admin();
            admin.setAdminID((Integer) adminMap.get("adminID"));
            admin.setUsername((String) adminMap.get("username"));
            admin.setPassword((String) adminMap.get("password"));
            admin.setIsLoggedIn((Boolean) adminMap.get("isLoggedIn"));
            admin.setBase64ImageString((String) adminMap.get("base64ImageString"));

            String base64ImageString = admin.getBase64ImageString();

            if (base64ImageString != null && !base64ImageString.isEmpty()) {
                byte[] imageBytes = Base64.getDecoder().decode(base64ImageString);
                Image image = new Image(new ByteArrayInputStream(imageBytes));
                admin.setBase64Image(image);
            }

            return admin;
        } catch (Exception e) {
            return null;
        }
    }
}
