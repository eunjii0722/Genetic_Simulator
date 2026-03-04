package ui;

import model.impl.Character;
import model.impl.Gender;
import model.impl.Trait;
import service.CharacterList;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

//MarryPanel.java -  두 캐릭터를 선택하여 결혼 처리하는 모달 패널

public class MarryPanel extends JPanel {
    private static final int BOX_W = 120;
    private static final int BOX_H = 150;
    private static final int NAME_H = 20;
    private static final String[] ORDER = { "몸", "눈", "입", "머리" };

    // 해시맵으로 배우자 관계 저장 key : 해당 캐릭터, value : 배우자
    private static final Map<Character, Character> spouseMap = new HashMap<>();

    private Character first;
    private Character second;
    private final JPanel[] targetBox = new JPanel[2];
    private final JButton marryBtn;
    private final Map<Character, JPanel> personBox = new HashMap<>();

    public MarryPanel(MainFrame main) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(Box.createVerticalStrut(10));

        JLabel title = new JLabel("결혼시킬 캐릭터를 선택해주세요", SwingConstants.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("함초롬돋음", Font.BOLD, 24));
        add(title);
        add(Box.createVerticalStrut(15));

        //상단 캐릭터 리스트 패널
        JPanel listRow = new JPanel();
        listRow.setLayout(new BoxLayout(listRow, BoxLayout.X_AXIS));

        for (Character c : CharacterList.getCharacters()) {
            JPanel box = new JPanel();
            box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
            box.setPreferredSize(new Dimension(BOX_W, BOX_H + NAME_H + 40));
            box.setMaximumSize(new Dimension(BOX_W, BOX_H + NAME_H + 40));

            JPanel person = createPersonPanel(c);
            person.setAlignmentX(Component.CENTER_ALIGNMENT);
            box.add(person);

            JButton selBtn = new JButton("선택");
            selBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            selBtn.addActionListener(e -> onSelect(main, c));
            box.add(Box.createVerticalStrut(5));
            box.add(selBtn);

            listRow.add(box);
            listRow.add(Box.createHorizontalStrut(10));
            personBox.put(c, box);
        }

        JScrollPane listScroll = new JScrollPane(listRow,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        listScroll.setPreferredSize(new Dimension(0, BOX_H + NAME_H + 30));
        add(listScroll);
        add(Box.createVerticalStrut(15));

        // 결혼 대상 캐릭터 박스
        JPanel targetsRow = new JPanel();
        targetsRow.setLayout(new BoxLayout(targetsRow, BoxLayout.X_AXIS));
        targetsRow.add(Box.createHorizontalStrut(50));
        for (int i = 0; i < 2; i++) {
            JPanel tb = createEmptyBox();
            targetBox[i] = tb;
            targetsRow.add(tb);
            targetsRow.add(Box.createHorizontalStrut(50));
        }
        add(targetsRow);
        add(Box.createVerticalStrut(20));

        // 결혼 버튼
        marryBtn = new JButton("결혼하기");
        marryBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        marryBtn.setEnabled(false);
        marryBtn.addActionListener(e -> {
            Character a = first, b = second;
            if (a != null && b != null) {
                spouseMap.put(a, b);
                spouseMap.put(b, a);
                // 자식 탄생 모달 호출
                new ChildBirthDialog(main, a, b);
                Window win = SwingUtilities.getWindowAncestor(this);
                if (win instanceof JDialog) ((JDialog) win).dispose();
            }
        });
        add(marryBtn);
    }

    //결혼 캐릭터 선택 로직
    private void onSelect(MainFrame main, Character c) {
        // 1) 첫 선택
        if (first == null) {
            highlightBox(c, true);
            fillTargetBox(c);
            first = c;

            // 이미 결혼 상태라면 배우자까지 자동 선택
            Character spouse = findSpouse(c);
            if (spouse != null) {
                second = spouse;
                highlightBox(spouse, true);
                fillTargetBox(spouse);
                JOptionPane.showMessageDialog(this, c.getName() + "은 이미 " + spouse.getName() + "와 결혼 상태입니다.");
            }
        // 2) 첫 번째 다시 클릭(해제)
        } else if (first.equals(c)) {
            highlightBox(c, false);
            first = null;
            clearTargetBox(c);
            if (second != null) {
                highlightBox(second, false);
                clearTargetBox(second);
                second = null;
            }
        // 3) 두 번째 선택 시도
        } else if (first != null && second == null) {
            if (findSpouse(c) != null) {
                JOptionPane.showMessageDialog(this, c.getName() + "은 이미 결혼된 캐릭터입니다.");
            } else if (c.getGender() == first.getGender()) {
                JOptionPane.showMessageDialog(this, "서로 다른 성별만 선택 가능합니다.");
            } else if (findSibling(first, c)) {
                JOptionPane.showMessageDialog(this, "같은 부모를 가진 캐릭터는 선택이 불가능합니다.");
            } else {
                second = c;
                highlightBox(c, true);
                fillTargetBox(c);
            }
        // 4) 두 번째 선택 해제
        } else if (second != null && second.equals(c)) {
            highlightBox(c, false);
            second = null;
            clearTargetBox(c);
            if(first != null && findSpouse(c) == first){
                highlightBox(first, false);
                clearTargetBox(first);
                first = null;
            }
        }
        
        //결혼할 캐릭터를 두 명 다 골랐으면 결혼하기 버튼 활성화
        marryBtn.setEnabled(first != null && second != null);
    }

    // 항상 남자가 왼쪽, 여자가 오른쪽에 위치	
    private void fillTargetBox(Character c) {
        int idx = (c.getGender() == Gender.MALE) ? 0 : 1;
        JPanel tb = targetBox[idx];
        tb.removeAll();
        tb.add(createPersonPanel(c));
        tb.revalidate();
        tb.repaint();
    }

    // 해당 캐릭터의 결혼 박스 비움(선택 후 취소하는 상황)
    private void clearTargetBox(Character c) {
        int idx = (c.getGender() == Gender.MALE) ? 0 : 1;
        JPanel tb = targetBox[idx];
        tb.removeAll();
        tb.add(createEmptyBox());
        tb.revalidate();
        tb.repaint();
    }

    // 선택된 박스 강조 활성화 및 해제(노란색 테두리)
    private void highlightBox(Character c, boolean highlight) {
        JPanel box = personBox.get(c);
        if (box != null) {
            if (highlight) box.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
            else box.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        }
    }

    // 배우자 존재 확인 함수
    private Character findSpouse(Character c) {
        // 1) 해시맵 먼저 확인
        if (spouseMap.containsKey(c)) return spouseMap.get(c);
        // 2) 자식 정보 이용해서 찾기
        for (Character child : CharacterList.getCharacters()) {
            //child가 c의 자식인지 확인
            if (child.getParent1Id() != null && child.getParent1Id().equals(c.getId())) {
                //c가 parent1이면, parent2를 배우자로
                Integer otherId = child.getParent2Id();
                return findById(otherId);
            }
            if (child.getParent2Id() != null && child.getParent2Id().equals(c.getId())) {
                //c가 parent2이면, parent1을 배우자로 찾음
                Integer otherId = child.getParent1Id();
                return findById(otherId);
            }
        }
        return null;
    }

    // 형제자매 확인 => 같은 부모일 시 true 반환
    private boolean findSibling(Character first, Character second) {
        //부모가 없는 경우(사용자가 생성한 캐릭터일 것임)
        if (first.getParent1Id() == 0 || second.getParent1Id() == 0 || first.getParent2Id() == 0 || second.getParent2Id() == 0)
            return false; 
        return first.getParent1Id().equals(second.getParent1Id()) || first.getParent1Id().equals(second.getParent2Id()) ||
                first.getParent2Id().equals(second.getParent1Id()) || first.getParent2Id().equals(second.getParent2Id());
    }
    
    //비어있는 박스 생성
    private JPanel createEmptyBox() {
        JPanel p = new JPanel();
        p.setPreferredSize(new Dimension(BOX_W, BOX_H + NAME_H));
        p.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return p;
    }
    
    //캐릭터별 박스 생성
    private JPanel createPersonPanel(Character c) {
        JLayeredPane layered = new JLayeredPane();
        layered.setPreferredSize(new Dimension(BOX_W, BOX_H));

        // 표현된 형질 목록, 순서를 “몸→눈→입→머리”로 정렬
        List<Trait> traits = c.getExpressTraits();
        List<Trait> sortedTraits = new ArrayList<>();
        for(String categoryName : ORDER){
            for(Trait t : traits){
                if(t.getCategory().equals(categoryName))
                    sortedTraits.add(t);
            }
        }
        traits.clear();
        traits.addAll(sortedTraits);

        for (int i = 0; i < traits.size(); i++) {
            Trait t = traits.get(i);
            ImageIcon ico = t.getIcon();
            if (ico != null) {
                Image img = ico.getImage().getScaledInstance(BOX_W, BOX_H, Image.SCALE_SMOOTH);
                JLabel lbl = new JLabel(new ImageIcon(img));
                lbl.setBounds(0, 0, BOX_W, BOX_H);
                layered.add(lbl, Integer.valueOf(i));
            }
        }

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(layered, BorderLayout.CENTER);

        JLabel name = new JLabel(c.getName() + " (" + (c.getGender() == Gender.MALE ? "남" : "여") + ")", SwingConstants.CENTER);
        name.setPreferredSize(new Dimension(BOX_W, NAME_H));
        panel.add(name, BorderLayout.SOUTH);
        return panel;
    }

    private Character findById(int id) {
        for (Character ch : CharacterList.getCharacters())
            if (ch.getId() == id) return ch;
        return null;
    }
}
