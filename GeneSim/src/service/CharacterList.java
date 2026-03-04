package service;

import model.impl.Character;
import model.impl.Gender;
import model.impl.Trait;
import model.impl.TraitList;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//CharacterList.java - 만들어진 캐릭터 저장소 + 세이브/로드 기능

public class CharacterList {
    private static final List<Character> characters = new ArrayList<>();

    private CharacterList() {}

    public static void addCharacter(Character character) {
        if (character != null) {
            characters.add(character);
        }
    }

    public static List<Character> getCharacters() {
        return Collections.unmodifiableList(characters);
    }

    public static void clear() {
        characters.clear();
    }

    //전체 캐릭터 세이브
    public static void fileSave(String filePath) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Character c : characters) {
                StringBuilder sb = new StringBuilder();
                // 캐릭터 id
                sb.append(c.getId()).append(',');
                // 캐릭터 이름
                sb.append(c.getName()).append(',');
                // 캐릭터 성별
                sb.append(c.getGender().name()).append(',');
                // 부모 id (없으면 빈 문자열)
                sb.append(c.getParent1Id() != null ? c.getParent1Id() : "").append(',');  
                sb.append(c.getParent2Id() != null ? c.getParent2Id() : "");

                // 첫 번째 유전자 풀
               for (Trait t : c.getTraits1()) {
					sb.append(',').append(t.getId());
               }
                // 두 번째 유전자 풀
               for (Trait t : c.getTraits1()) {
					sb.append(',').append(t.getId());
				}
                
               // 돌연변이
                sb.append(',').append(c.getMutation());

                bw.write(sb.toString());
                bw.newLine();
            }
        }
    }

    //세이브파일 불러오기
    public static void fileLoad(String filePath) throws IOException {

    	// 캐릭터를 불러오며 maxId를 갱신하고, 캐릭터를 모두 복원한 뒤 organism의 nextId로 넘겨줌
    	int maxId = 0;
    	
        // 1. 카테고리별 Trait 리스트
        List<List<Trait>> cats = List.of(
            TraitList.createBodySkinTraits(),
            TraitList.createEyeTraits(),
            TraitList.createMouthTraits(),
            TraitList.createHatTraits()
        );

        // 2. 카테고리별 [id → Trait] 맵
        List<Map<Integer, Trait>> catMaps = new ArrayList<>();
        for (List<Trait> cat : cats) {
            Map<Integer, Trait> m = new HashMap<>();
            for (Trait t : cat) m.put(t.getId(), t);
            catMaps.add(m);
        }

        List<Character> loaded = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");

                int id      = Integer.parseInt(p[0]);
                String name = p[1];
                Gender gender = Gender.valueOf(p[2]);
                Integer p1 = p[3].isEmpty() ? null : Integer.parseInt(p[3]);
                Integer p2 = p[4].isEmpty() ? null : Integer.parseInt(p[4]);

                // 3. 첫 번째·두 번째 유전자풀을 차례로 해석
                List<Trait> g1 = new ArrayList<>();
                List<Trait> g2 = new ArrayList<>();
                for (int i = 0; i < 4; i++) {
                    int id1 = Integer.parseInt(p[5  + i]);
                    g1.add(catMaps.get(i).get(id1));
                    int id2 = Integer.parseInt(p[9  + i]);
                    g2.add(catMaps.get(i).get(id2));
                }

                Character ch = new Character(name, g1, g2, p1, p2, gender);
                ch.setId(id);
                if (id > maxId) maxId = id;
                loaded.add(ch);
                ch.setMutation(Integer.parseInt(p[13]));
            }
        }

        characters.clear();
        characters.addAll(loaded);
		Character.setNextId(maxId + 1);
    }
}