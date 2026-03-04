package ui;

import model.impl.*;
import model.impl.Character;
import service.CharacterList;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;

//CharacterCreationPanel.java - 캐릭터 생성 화면 UI, Character 생성 후 CharacterList에 저장

public class CharacterCreationPanel extends JPanel {
    private static final int ICON_HEIGHT = 100;
    private static final int ICON_WIDTH  = (int) (ICON_HEIGHT * 0.75);

    private final JTextField nameField = new JTextField(10);
    private final JRadioButton maleRadio = new JRadioButton("남자");
    private final JRadioButton femaleRadio = new JRadioButton("여자");
    private final ButtonGroup genderGroup = new ButtonGroup();
    private final JButton confirmButton  = new JButton("확인");

    // 선택된 형질과 박스 (초기화시 하이라이트 제거용)
    private final Trait[] selectedTraits = new Trait[TraitList.CATEGORIES.length];
    private final JPanel[] selectedBoxes  = new JPanel[TraitList.CATEGORIES.length];

    // 카테고리별 Trait 풀 (index = CATEGORIES 순서와 동일)
    private final List<List<Trait>> traitOptions = List.of(
            TraitList.createBodySkinTraits(),
            TraitList.createEyeTraits(),
            TraitList.createMouthTraits(),
            TraitList.createHatTraits()
    );

    private final JLayeredPane previewPane = new JLayeredPane();

    public CharacterCreationPanel() {
        setLayout(new BorderLayout());
        add(createLeftPane(), BorderLayout.WEST);
        add(createRightPane(), BorderLayout.CENTER);
    }

    // 왼쪽 패널 - 캐릭터 프리뷰
    private JPanel createLeftPane() {
        JPanel left = new JPanel(new BorderLayout());
        left.setPreferredSize(new Dimension(450, 600));

        previewPane.setPreferredSize(new Dimension(450, 600));
        left.add(previewPane, BorderLayout.CENTER);

        // 이름·성별 입력 패널
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        inputPanel.add(new JLabel("이름:"));
        inputPanel.add(nameField);

        JPanel genderPanel = new JPanel();
        genderPanel.setLayout(new BoxLayout(genderPanel, BoxLayout.X_AXIS));
        genderPanel.add(new JLabel("성별:"));
        genderPanel.add(Box.createHorizontalStrut(10));
        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);
        genderPanel.add(maleRadio);
        genderPanel.add(Box.createHorizontalStrut(10));
        genderPanel.add(femaleRadio);
        inputPanel.add(genderPanel);

        bottom.add(inputPanel, BorderLayout.NORTH);

        // 확인 버튼
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        confirmButton.setEnabled(false);
        confirmButton.addActionListener(e -> onCreate());
        btnPanel.add(confirmButton);
        bottom.add(btnPanel, BorderLayout.SOUTH);

        left.add(bottom, BorderLayout.SOUTH);

        // 버튼 활성화 체크
        maleRadio.addActionListener(e -> updateConfirmState());
        femaleRadio.addActionListener(e -> updateConfirmState());

        return left;
    }

    //오른쪽 패널 - 형질 선택 영역
    private JScrollPane createRightPane() {
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        for (int i = 0; i < TraitList.CATEGORIES.length; i++) {
            String cat = TraitList.CATEGORIES[i];
            List<Trait> pool = traitOptions.get(i);

            JPanel group = new JPanel(new BorderLayout());
            group.setBorder(BorderFactory.createTitledBorder(cat));

            JPanel row = new JPanel();
            row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
            for (Trait trait : pool) {
                row.add(createTraitBox(i, trait));
            }

            JScrollPane rowScroll = new JScrollPane(row, JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
            rowScroll.setPreferredSize(new Dimension(0, ICON_HEIGHT + 40));
            rowScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, ICON_HEIGHT + 40));

            group.add(rowScroll, BorderLayout.CENTER);
            right.add(group);
            right.add(Box.createVerticalStrut(10));
        }
        return new JScrollPane(right);
    }

    // TraitBox - 각 형질 들어가는 부분
    private JPanel createTraitBox(int catIdx, Trait trait) {
        JPanel box = new JPanel(new BorderLayout());

        JLabel imgLabel = new JLabel();
        ImageIcon icon = trait.getIcon();
        if (icon != null) {
            Image scaled = icon.getImage().getScaledInstance(ICON_WIDTH, ICON_HEIGHT, Image.SCALE_SMOOTH);
            imgLabel.setIcon(new ImageIcon(scaled));
        } else {
            imgLabel.setText(trait.getName());
            imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imgLabel.setPreferredSize(new Dimension(ICON_WIDTH, ICON_HEIGHT));
        }
        box.add(imgLabel, BorderLayout.CENTER);

        // 클릭 시 선택 처리 (형질 하이라이트)
        MouseAdapter adapter = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                selectTrait(catIdx, trait, box);
            }
        };
        box.addMouseListener(adapter);
        imgLabel.addMouseListener(adapter);
        return box;
    }

    // 형질 선택 처리 + 하이라이트
    private void selectTrait(int idx, Trait trait, JPanel box) {
        // 이전 선택 테두리 제거
        if (selectedBoxes[idx] != null) {
            selectedBoxes[idx].setBorder(BorderFactory.createEmptyBorder());
        }
        selectedBoxes[idx]  = box;
        selectedTraits[idx] = trait;
        box.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));

        updatePreview();
        updateConfirmState();
    }

    // 캐릭터 프리뷰 업데이트
    private void updatePreview() {
        previewPane.removeAll();

        int paneW = previewPane.getWidth();
        int paneH = previewPane.getHeight();
        double ratio = (double) ICON_WIDTH / ICON_HEIGHT;

        int drawW, drawH;
        if (paneW > paneH * ratio) {
            drawH = paneH;
            drawW = (int) (paneH * ratio);
        } else {
            drawW = paneW;
            drawH = (int) (paneW / ratio);
        }
        int x = (paneW - drawW) / 2;
        int y = (paneH - drawH) / 2;

        int layer = 0;
        for (Trait t : selectedTraits) {
            if (t != null && t.getIcon() != null) {
                Image scaled = t.getIcon().getImage().getScaledInstance(drawW, drawH, Image.SCALE_SMOOTH);
                JLabel lbl = new JLabel(new ImageIcon(scaled));
                lbl.setBounds(x, y, drawW, drawH);
                previewPane.add(lbl, Integer.valueOf(layer++));
            }
        }
        previewPane.revalidate();
        previewPane.repaint();
    }

    // 확인 버튼 활성화 상태 업데이트
    private void updateConfirmState() {
        boolean genderOk = maleRadio.isSelected() || femaleRadio.isSelected();
        boolean traitsOk = true;
        for (Trait t : selectedTraits) {
            if (t == null) { traitsOk = false; break; }
        }
        confirmButton.setEnabled(genderOk && traitsOk);
    }

    // 캐릭터 생성
    private void onCreate() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "이름을 입력하세요", "오류", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Gender g = maleRadio.isSelected() ? Gender.MALE : Gender.FEMALE;

        // 결혼을 통해 생성된 캐릭터는 traits1, traits2을 각각 부모에게서 물려받지만
        // 생성을 통해 생성된 캐릭터는 traits1은 선택형질, traits2는 열성형질중 무작위로 선택
        List<Trait> traits1 = new ArrayList<>();
        for (Trait t : selectedTraits) traits1.add(t);

        List<Trait> traits2 = new ArrayList<>();
        Random rand = new Random();
        for (int idx = 0; idx < TraitList.CATEGORIES.length; idx++) {
            Trait dominant = selectedTraits[idx];
            List<Trait> pool = traitOptions.get(idx);

            List<Trait> recessiveCandidates = new ArrayList<>();
            for (Trait t : pool) {
                if (t.getPriority() > dominant.getPriority()) recessiveCandidates.add(t);
            }
            Trait recessive = recessiveCandidates.isEmpty() ? dominant : recessiveCandidates.get(rand.nextInt(recessiveCandidates.size()));
            traits2.add(recessive);
        }

        Character c = new Character(name, traits1, traits2, 0, 0, g);
        CharacterList.addCharacter(c);
        JOptionPane.showMessageDialog(this, name + " 생성됨");
        resetForm();
    }

    // 캐릭터 생성후 선택된 항목 초기화
    private void resetForm() {
        nameField.setText("");
        genderGroup.clearSelection();
        Arrays.fill(selectedTraits, null);
        for (JPanel p : selectedBoxes) {
            if (p != null) p.setBorder(BorderFactory.createEmptyBorder());
        }
        Arrays.fill(selectedBoxes, null);

        previewPane.removeAll();
        previewPane.revalidate();
        previewPane.repaint();
        confirmButton.setEnabled(false);
    }
}
