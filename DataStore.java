
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;

public class DataStore {

    private static final String FILE_NAME = "worldbuilding-data.dat";

    private static HashMap<String, ArrayList<ArrayList<String>>> data =
            new HashMap<>();

    static {
        load();
    }

    @SuppressWarnings("unchecked")
    private static void load() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream input =
                new ObjectInputStream(new FileInputStream(file))) {

            Object object = input.readObject();

            data = (HashMap<String, ArrayList<ArrayList<String>>>) object;

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Gagal membaca data: " + e.getMessage());
        }
    }

    public static ArrayList<ArrayList<String>> getRows(String key) {
        return data.computeIfAbsent(
                key, k -> new ArrayList<>()
        );
    }

    public static void save() {
        try (ObjectOutputStream output =
                new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {

            output.writeObject(data);

        } catch (IOException e) {
            System.out.println("Gagal menyimpan data: " + e.getMessage());
        }
    }
}
