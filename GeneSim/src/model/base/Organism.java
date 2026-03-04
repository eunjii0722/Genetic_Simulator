package model.base;

import model.impl.Trait;
import java.util.List;

//Organism.java - 캐릭터의 공통 속성을 정의하는 추상 클래스

public abstract class Organism {
    // 다음에 생성될 개체에 부여할 ID
    private static int nextId = 1;

    // 고유 식별자 - final 설정시 save/load 구현이 어려우므로 final 설정하지 않음
    protected int id;
    // 형질 컬렉션 세트
    protected final List<Trait> traits1;
    protected final List<Trait> traits2;
    // 부모 ID (없으면 null)
    protected final Integer parent1Id;
    protected final Integer parent2Id;

    //결혼을 통해 태어난 개체 생성자
    public Organism(List<Trait> traits1, List<Trait> traits2, Integer parent1Id, Integer parent2Id) {
        this.id = nextId++;
        this.traits1 = traits1;
        this.traits2 = traits2;
        this.parent1Id = parent1Id;
        this.parent2Id = parent2Id;
    }
    
    //부모 정보 없는 기본 생성자
    public Organism(List<Trait> traits1, List<Trait> traits2) {
        this(traits1, traits2, null, null);
    }
    
    public static void setNextId(int nextId) {
		Organism.nextId = nextId;
	}

    // ID 설정 (세이브파일 로드 시에만 사용)
    public void setId(int id) {
		this.id = id;
	}
    
    // 고유 식별자 반환
    public int getId() {
        return id;
    }

    // 첫번째 형질 리스트 반환
    public List<Trait> getTraits1() {
        return traits1;
    }

    // 두번째 형질 리스트 반환
    public List<Trait> getTraits2() {
        return traits2;
    }

    // 표현형 반환 (서브클래스에서 구현)
    public abstract List<Trait> getExpressTraits();

    //자식에게 물려주는 유전자 반환 (서브클래스에서 구현)
    public abstract List<Trait> reproduce();
}