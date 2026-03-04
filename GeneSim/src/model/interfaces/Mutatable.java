package model.interfaces;

import model.impl.Trait;

import java.util.List;
import java.util.Random;

//Mutatable.java - 돌연변이 정의 인터페이스

public interface Mutatable {
    static int generateMutationMask() {
        Random random = new Random();
        int mask = 0;

        // 4개의 형질에 대해 각 돌연변이 발생(독립시행)
        for (int i = 0; i < 4; i++) {
            if (random.nextDouble() < 0.05) {  //5%의 확률
                mask |= (1 << i);
            }
        }
        return mask;
    }

    void applyMutation(List<Trait> expressedList, int mutationMask);

}