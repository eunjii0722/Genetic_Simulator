package model.impl;

import java.util.ArrayList;
import java.util.List;

// Trait 인스턴스를 범주별로 생성, UI에서 옵션을 표시할 때 사용

public class TraitList {
    public static final String[] CATEGORIES = {"몸", "눈", "입", "머리"};
    private static final String PREFIX = "src/resources/image/";
    private static final String EXT = ".png";

    // 숨겨진 돌연변이 이미지는 표시하지 않음!
    
    //몸통+피부색 3×3 세트 (총 9개)
    public static List<Trait> createBodySkinTraits() {
        List<Trait> list = new ArrayList<>();
        for (int body = 1; body <= 3; body++) {
            for (int skin = 1; skin <= 3; skin++) {
                int id = 100 + body * 10 + skin;
                String name = "Body" + body + "Skin" + skin;
                String path = PREFIX + "1" + body + skin + EXT;
                int priority = body * 3 + skin;
                list.add(new Trait(name, id, CATEGORIES[0], priority, path));
            }
        }
        return list;
    }

    //눈 5개
    public static List<Trait> createEyeTraits() {
        List<Trait> list = new ArrayList<>();
        for (int eye = 1; eye <= 5; eye++) {
            int id = 20 + eye;
            String name = "눈" + eye;
            String path = PREFIX + "2" + eye + EXT;
            int priority = eye;
            list.add(new Trait(name, id, CATEGORIES[1], priority, path));
        }
        return list;
    }

    //입 5개
    public static List<Trait> createMouthTraits() {
        List<Trait> list = new ArrayList<>();
        for (int mouth = 1; mouth <= 5; mouth++) {
            int id = 30 + mouth;
            String name = "입" + mouth;
            String path = PREFIX + "3" + mouth + EXT;
            int priority = mouth;
            list.add(new Trait(name, id, CATEGORIES[2], priority, path));
        }
        return list;
    }

    //머리 4개
    public static List<Trait> createHatTraits() {
        List<Trait> list = new ArrayList<>();
        for (int hat = 1; hat <= 4; hat++) {
            int id = 40 + hat;
            String name = "머리" + hat;
            String path = PREFIX + "4" + hat + EXT;
            int priority = hat;
            list.add(new Trait(name, id, CATEGORIES[3], priority, path));
        }
        return list;
    }
}
