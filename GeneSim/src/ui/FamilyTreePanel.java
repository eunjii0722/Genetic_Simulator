package ui;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import model.impl.Character;
import model.impl.Gender;
import model.impl.Trait;
import service.CharacterList;

public class FamilyTreePanel {
	//cp : familyTree판넬을 추가할 container
	public FamilyTreePanel(MainFrame m, Container cp, JDialog dlg) {
	     // --- 1) 안내문 ---
	     JLabel info = new JLabel("가계도를 확인할 캐릭터를 선택하세요.", SwingConstants.CENTER);
	     info.setFont(new Font("함초롬돋음", Font.BOLD, 24));
	     info.setAlignmentX(Component.CENTER_ALIGNMENT);  //해당 컴포넌트를 부모 컨테이너의 중앙에 배치
	     
		 //cp에 위아래 여백준 후 info추가
		 cp.add(Box.createVerticalStrut(10));
	     cp.add(info);
	     cp.add(Box.createVerticalStrut(15));

	     // --- 2) 캐릭터 박스 행(Row) ---
	     JPanel row = new JPanel();  //캐릭터 박스들을 배치할 행 판넬
	     row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
	     row.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

	     List<Character> all = CharacterList.getCharacters();

		 //람다(evt -> { ... } 형태) 내부에서 변수 사용 시 final이어야 하는데 AtomicReference으로 선언하면 변수 자체는 final이며, 재할당이 가능함
	     AtomicReference<Character> selected = new AtomicReference<>();

	     // “가계도 확인” 버튼 (캐릭터 선택 후에 활성화)
	     JButton confirmBtn = new JButton("가계도 확인");
	     confirmBtn.setEnabled(false);

	     // --- 3) 각 캐릭터 박스 생성 ---
	     final int THUMB_WIDTH  = 160;
	     final int THUMB_HEIGHT = 200;

	     for (Character c : all) {  //모든 캐릭터에 대한 개별 박스 판넬 생성
	         JPanel box = new JPanel();
	         box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
	         box.setMaximumSize(new Dimension(THUMB_WIDTH, THUMB_HEIGHT + 60));
	         box.setAlignmentY(Component.TOP_ALIGNMENT);

	         // 3-1) 썸네일: JLayeredPane 에 Trait 아이콘 겹치기
	         JLayeredPane layered = new JLayeredPane();
	         layered.setPreferredSize(new Dimension(THUMB_WIDTH, THUMB_HEIGHT));
	         layered.setMaximumSize(new Dimension(THUMB_WIDTH, THUMB_HEIGHT));

	         // 표현된 형질 목록, 순서를 “몸→눈→입→머리”로 정렬
	         List<Trait> traits = c.getExpressTraits();
			 List<Trait> sortedTraits = new ArrayList<>();
			 String[] order = { "몸", "눈", "입", "머리" };
			 for(String categoryName : order){
				 for(Trait t : traits){
					 if(t.getCategory().equals(categoryName))
						 sortedTraits.add(t);
				 }
			 }
			 traits.clear();
             traits.addAll(sortedTraits);


	         for (int layer = 0; layer < traits.size(); layer++) {
	             Trait t = traits.get(layer);
	             ImageIcon icon = t.getIcon();
	             if (icon != null) {
	                 Image img = icon.getImage().getScaledInstance(THUMB_WIDTH, THUMB_HEIGHT, Image.SCALE_SMOOTH);
	                 JLabel lbl = new JLabel(new ImageIcon(img));
	                 lbl.setBounds(0, 0, THUMB_WIDTH, THUMB_HEIGHT);
	                 layered.add(lbl, Integer.valueOf(layer));
	             }
	         }
	         box.add(layered);

	         // 3-2) 이름(성별)
	         box.add(Box.createVerticalStrut(5));
	         String gender = c.getGender() == Gender.MALE ? "남자" : "여자";
	         JLabel nameLbl = new JLabel(c.getName() + " (" + gender + ")", SwingConstants.CENTER);
	         nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
	         box.add(nameLbl);

	         // 3-3) 선택 버튼
	         box.add(Box.createVerticalStrut(5));
	         JButton sel = new JButton("선택");
	         sel.setAlignmentX(Component.CENTER_ALIGNMENT);
	         sel.addActionListener(e -> {
	             // 기존 선택 박스 테두리 초기화
	             for (Component comp : row.getComponents()) {
					 //row 안의 comp가 JPanel인지 확인, 맞으면 초기화
					 //(row에는 캐릭터 박스(판넬)와 간격조절을 위한 빈 컴포넌트가 존재하기 때문에 이를 구분하기 위함)
	                 if (comp instanceof JPanel panel) {
                         panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
					 }
	             }
	             // 현재 박스 강조
	             box.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
	             selected.set(c);
	             confirmBtn.setEnabled(true);
	         });
	         box.add(sel);

	         row.add(box);
	         row.add(Box.createHorizontalStrut(10));
	     }

	     // 스크롤 패널
	     JScrollPane scroll = new JScrollPane(
	         row,
	         JScrollPane.VERTICAL_SCROLLBAR_NEVER,  //세로 스크롤 사용 안 함
	         JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
	     );
	     scroll.setPreferredSize(new Dimension(0, THUMB_HEIGHT + 20));
	     cp.add(scroll);
	     cp.add(Box.createVerticalStrut(15));

	     // 가계도 확인 버튼
	     confirmBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
	     confirmBtn.addActionListener(e -> {
	         Character root = selected.get();
	         if (root != null) {
	        	 m.showPedigree(root);
	         }
	     });
	     cp.add(confirmBtn);
	     cp.add(Box.createVerticalStrut(10));
	}
}