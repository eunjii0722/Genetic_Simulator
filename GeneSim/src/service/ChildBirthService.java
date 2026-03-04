package service;

import model.impl.Character;
import model.impl.Gender;
import model.impl.Trait;
import java.util.List;

//ChildBirthService.java - 결혼으로 태어난 자식 캐릭터 생성 및 CharacterList 등록

public class ChildBirthService {

    public static Character newChild(Character parent1, Character parent2) {
    	
    	//실제 유전 매커니즘과 동일하게 부모의 대립형질중 하나만 랜덤으로 선택하여 자식에게 물려줌
        List<Trait> repTraits1 = parent1.reproduce();
        List<Trait> repTraits2 = parent2.reproduce();
        
        Gender gender = Gender.random();

        //이름 결정 전 임시 이름 "자식" 사용
        Character child = new Character(
                "자식",
                repTraits1,
                repTraits2,
                parent1.getId(),
                parent2.getId(),
                gender
        );

        // CharacterList에 자식 캐릭터 등록하고 부모와 연결
        CharacterList.addCharacter(child);
        parent1.addChild(child);
        parent2.addChild(child);

        return child;
    }
}