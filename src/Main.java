import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Locale local=new Locale("uz");
        ResourceBundle bundle=ResourceBundle.getBundle("messages",local);
        System.out.println("=== Uzbekcha - Inglizcha lug'at (i18n) ===");
//        for (String key : bundle.keySet()) {
//            System.out.println(key + " = " + bundle.getString(key));
//        }
        Scanner scanner = new Scanner(System.in);
        System.out.print("Qaysi tildan qidiryapsiz? (uz/en): ");
        String lang = scanner.nextLine().trim().toLowerCase();

        System.out.print("So'zni kiriting: ");
        String word = scanner.nextLine().trim();


        if (lang.equals("uz")) {
            if (bundle.containsKey(word)) {
                System.out.println(word + " = " + bundle.getString(word));
            } else {
                System.out.println("Bunday so'z lug'atda topilmadi!");
            }
        } else if (lang.equals("en")) {
            boolean found = false;
            for (String key : bundle.keySet()) {
                if (bundle.getString(key).equalsIgnoreCase(word)) {
                    System.out.println(word + " = " + key);
                    found = true;
                    break;
                }
            }
            if (!found) {
                System.out.println("Bunday so'z lug'atda topilmadi!");
            }
        } else {
            System.out.println("Noto'g'ri til kiritildi!");
        }


//        Map<String,String> uzEngMap=new LinkedHashMap<>();
//        uzEngMap.put("salom", "hello");
//        uzEngMap.put("dunyo", "world");
//        uzEngMap.put("kitob", "book");
//        uzEngMap.put("uy", "house");
//        uzEngMap.put("suv", "water");
//        uzEngMap.put("non", "bread");
//        uzEngMap.put("do'st", "friend");
//        uzEngMap.put("maktab", "school");
//        Properties prp=new Properties();
//
//        for (Map.Entry<String,String> entry: uzEngMap.entrySet()){
//            prp.setProperty(entry.getKey(), entry.getValue());
//        }
//
//        System.out.println("=== Uzbekcha - Inglizcha lug'at ===");
//        for (String key : prp.stringPropertyNames()) {
//            System.out.println(key + " = " + prp.getProperty(key));
//        }
//        try (FileOutputStream fos = new FileOutputStream("messages_uz.properties")) {
//            prp.store(fos, "Uzbekcha-Inglizcha i18n lug'at");
//        } catch (IOException e) {
//            e.printStackTrace();
//        }

    }
}