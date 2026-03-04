package model.impl;

import java.io.File;

import javax.swing.ImageIcon;

//Trait.java - 유전형질 이름, 이미지 리소스 경로 관리

public class Trait {
    // 형질 이름
    private final String name;
    // 형질 id
    private final int id;
    // 형질 카테고리
    public final String category;
    // 우선순위 (값이 낮을수록 우성)
    private final int priority;
    // 이미지 리소스 경로
    private final String imagePath;

    public Trait(String name, int id, String category, int priority, String imagePath) {
        this.name = name;
        this.id = id;
        this.category = category;
        this.priority = priority;
        this.imagePath = imagePath;
    }

    // 형질 이름 반환
    public String getName() {
        return name;
    }
    
    // 형질 ID 반환
    public int getId() {
		return id;
	}
    
    // 형질 카테고리 반환
    public String getCategory() {
		return category;
	}

    // 형질 우선순위 반환
    public int getPriority() {
        return priority;
    }

    // 이미지 경로 반환
    public String getImagePath() {
        return imagePath;
    }
    
    // 이미지 아이콘 반환
    public ImageIcon getIcon() {
        File file = new File(imagePath);
        if (file.exists()) {
            return new ImageIcon(imagePath);
        }
        //에러로그
        System.err.println("이미지 없음 : " + imagePath);
        return null;
    }
}
