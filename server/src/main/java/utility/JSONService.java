package utility;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import model.Gear;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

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

}
