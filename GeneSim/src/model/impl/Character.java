package model.impl;

import model.base.Organism;
import model.interfaces.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

//Character.java - 캐릭터 이름, 성별, 자식/부모 관계, 유전 형질(Trait) 정의 클래스

public class Character extends Organism implements Mutatable {
	
	private String name;
	public Gender g;
	//돌연변이 여부 비트마스크
	private int mutation;
	
	//부모 정보 없는 기본 생성자
    public Character(String name, List<Trait> traits1, List<Trait> traits2, Gender g) {
        super(traits1, traits2);
        this.name = name;
        this.g = g;
        mutation = Mutatable.generateMutationMask();
    }

    //결혼을 통해 태어난 개체 생성자
    public Character(String name, List<Trait> traits1, List<Trait> traits2, Integer parent1Id, Integer parent2Id, Gender g) {
        super(traits1, traits2, parent1Id, parent2Id);
        this.name = name;
        this.g = g;
        mutation = Mutatable.generateMutationMask();
    }
    
    private final List<Character> children = new ArrayList<>();

    // 자식 추가
    public void addChild(Character c) {
        if (c != null && !children.contains(c)) {
            children.add(c);
        }
    }

    // 자식 조회
    public List<Character> getChildren() {
        return Collections.unmodifiableList(children);
    }
    
    //이름 반환
    public String getName() {
		return name;
	}
    
    //성별 반환
  	public Gender getGender() {
  		return this.g;
  	}
  	
  	//돌연변이 여부 (비트마스크) 반환
  	public int getMutation() {
		return this.mutation;
	}
    
    //이름 설정(변경)
    public void setName(String name) {
    	this.name = name;
    }
    
  	//돌연변이 여부 (비트마스크) 설정
    public void setMutation(int mutation) {
		this.mutation = mutation;
	}
	
    //부모 ID 반환
	public Integer getParent1Id() {
		return this.parent1Id;
	}
	public Integer getParent2Id() {
		return this.parent2Id;
	}

    //형질 발현 - 두 세트의 형질 중 우선순위가 높은(traitPriority가 낮은) 쪽을 출력
    @Override
    public List<Trait> getExpressTraits() {
        List<Trait> expressedList = new ArrayList<>();
        for (int i = 0; i <traits1.size(); i++) {
            Trait t1 = traits1.get(i);
            Trait t2 = traits2.get(i);
            Trait expressedTrait = (t1.getPriority() < t2.getPriority()) ? t1 : t2;
            expressedList.add(expressedTrait);
        }
        applyMutation(expressedList, this.mutation);
        return expressedList;
    }

    //자식에게 물려주는 유전자 생성 - 부모 t1 t2 중 랜덤으로 하나씩 뽑기
    @Override
    public List<Trait> reproduce() {
        Random random = new Random();
        List<Trait> repTraits = new ArrayList<>();
        for (int i = 0; i < traits1.size(); i++) {
            Trait t1 = traits1.get(i);
            Trait t2 = traits2.get(i);
            repTraits.add(random.nextBoolean() ? t1 : t2);
        }
        return repTraits;
    }

    //돌연변이 적용 - 4개의 형질에 대해 비트마스크에 따라 돌연변이 적용
    @Override
    public void applyMutation(List<Trait> expressedList, int mutationMask) {
        String[] categories = { "몸", "눈", "입", "머리" };
        for (int i = 0; i < 4; i++) {
            if ((mutationMask & (1 << i)) != 0) {  //비트마스크에서 i번째 비트가 1이면 → 해당 형질이 돌연변이 대상
                int newTraitId = (i + 1) * 10;
                if (i == 0) {
                	// 체형 선택을 Random하게 하면 매번 표현형이 달라지므로, 유전자 이용
                	newTraitId = 100 + traits1.get(0).getPriority()%3;
                }
                String category = categories[i];
                String name = "돌연변이";
                int priority = 0; 
                String imagePath = "src/resources/image/" + newTraitId + ".png";

                expressedList.set(i,
                    new Trait(name, newTraitId, category, priority, imagePath)
                );
            }
        }
    }

}
