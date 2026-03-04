package ui;

import model.impl.Character;
import model.impl.Gender;
import model.impl.Trait;
import model.impl.TraitList;
import service.CharacterList;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

//PedigreePanel.java - 선택한 캐릭터의 가계도(조부모~자식관계)를 트리 구조로 시각화하여 보여줌

public class PedigreePanel extends JPanel {

    private final Character root;
    private final Character parent1, parent2, spouse;
    private final Character grand1a, grand1b, grand2a, grand2b;
    private final List<Character> children = new ArrayList<>();;

    private static final int BOX_W = 120;
    private static final int BOX_H = 150;
    private static final int NAME_H = 20;
    private static final int H_SPACE = 100;
    private static final int V_SPACE = 20;
    private static final int HL_BORDER = 3;
    
    public PedigreePanel(Character root) {
        this.root = root;

        /* 부모 · 조부모 · 배우자 · 자식 찾기 */
        parent1 = findById(root.getParent1Id());
        parent2 = findById(root.getParent2Id());

        grand1a = parent1 != null ? findById(parent1.getParent1Id()) : null;
        grand1b = parent1 != null ? findById(parent1.getParent2Id()) : null;
        grand2a = parent2 != null ? findById(parent2.getParent1Id()) : null;
        grand2b = parent2 != null ? findById(parent2.getParent2Id()) : null;

        spouse  = findSpouse(root);

        for (Character c : CharacterList.getCharacters()) {
            if (c.getParent1Id() == root.getId() || c.getParent2Id() == root.getId()) {
                children.add(c);
            }
        }

        buildUI(); // 실제 패널 구성
    }

    /* ── UI 구성 ─────────────────────────────────────── */
    private void buildUI() {
        setLayout(new BorderLayout());

        /* 전체 가계도 캔버스(좌표계) */
        final int paneW = 800;
        final int paneH = BOX_H * 3 + NAME_H * 3 + V_SPACE;
        JLayeredPane canvas = new JLayeredPane();
        canvas.setPreferredSize(new Dimension(paneW, paneH));
        add(new JScrollPane(canvas, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED), BorderLayout.CENTER);

        /* ─ 좌표 계산 ─ */
        int grandY  = 10;
        int parentY = grandY + BOX_H + NAME_H + V_SPACE;
        int rootY   = parentY + BOX_H + V_SPACE - 10;

        int cols = 4;
        int gap  = (paneW - cols * BOX_W) / (cols + 1);
        int[] gx = new int[cols];
        for (int i = 0; i < cols; i++) gx[i] = gap + i * (BOX_W + gap);

        /* ─ 조부모 박스 ─ */
        Character[] grands = { grand1a, grand1b, grand2a, grand2b };
        for (int i = 0; i < cols; i++) {
            if (grands[i] != null) {
                JPanel box = boxedPerson(grands[i], false);
                box.setBounds(gx[i], grandY, BOX_W, BOX_H + NAME_H);
                canvas.add(box, JLayeredPane.PALETTE_LAYER);
            }
        }

        /* ─ 부모 박스 ─ */
        int p1X = (gx[0] + gx[1]) / 2;
        int p2X = (gx[2] + gx[3]) / 2;

        if (parent1 != null) {
            JPanel pBox = boxedPerson(parent1, false);
            pBox.setBounds(p1X, parentY, BOX_W, BOX_H + NAME_H);
            canvas.add(pBox, JLayeredPane.PALETTE_LAYER);
            drawThickLine(canvas, getLineXs(grand1a, grand1b, gx, 0), grandY + BOX_H / 2, parentY, paneW, paneH);
        }
        if (parent2 != null) {
            JPanel pBox = boxedPerson(parent2, false);
            pBox.setBounds(p2X, parentY, BOX_W, BOX_H + NAME_H);
            canvas.add(pBox, JLayeredPane.PALETTE_LAYER);
            drawThickLine(canvas, getLineXs(grand2a, grand2b, gx, 2), grandY + BOX_H / 2, parentY, paneW, paneH);
        }

        /* ─ 루트(하이라이트) ─ */
        int rootBoxW   = BOX_W + HL_BORDER * 2;      // 좌우 여백 고려
        int parentsMid = (p1X + BOX_W / 2 + p2X + BOX_W / 2) / 2;
        int rootX = parentsMid - rootBoxW / 2;

        JPanel rootBox = boxedPerson(root, true);
        rootBox.setBounds(rootX, rootY, rootBoxW, BOX_H + NAME_H);
        canvas.add(rootBox, JLayeredPane.PALETTE_LAYER);

        /* ─ (부모 ↔ 루트) 연결선 ─ */
        if (parent1 != null && parent2 != null) {
            drawThickLine(canvas, new int[]{ p1X + BOX_W / 2, p2X + BOX_W / 2 }, parentY + BOX_H / 2, rootY, paneW, paneH);
        } else if (parent1 != null) {
            drawSingleThickLine(canvas, p1X + BOX_W / 2, parentY + BOX_H, rootX + rootBoxW / 2, rootY, paneW, paneH);
        } else if (parent2 != null) {
            drawSingleThickLine(canvas, p2X + BOX_W / 2, parentY + BOX_H, rootX + rootBoxW / 2, rootY, paneW, paneH);
        }

        /* ─ 배우자 박스 ─ */
        if (spouse != null) {
			int sX = rootX + BOX_W + H_SPACE;
			JPanel sBox = boxedPerson(spouse, false);
			sBox.setBounds(sX, rootY, BOX_W, BOX_H + NAME_H);
			canvas.add(sBox, JLayeredPane.PALETTE_LAYER);

			// 하트 이미지 삽입
			try {
				// 하트 아이콘 불러오기
				ImageIcon heartIcon = new ImageIcon("src/resources/image/heart.png");
				int heartW = 80;
				int heartH = 80;
				Image heartImg = heartIcon.getImage().getScaledInstance(heartW, heartH, Image.SCALE_SMOOTH);
				JLabel heartLabel = new JLabel(new ImageIcon(heartImg));

				// 루트 캐릭터와 배우자 중간 지점 좌표 계산
				int centerX = rootX + BOX_W + (sX - (rootX + BOX_W)) / 2 - heartW / 2;
				int centerY = rootY + BOX_H / 2 - heartH / 2;
				heartLabel.setBounds(centerX, centerY, heartW, heartH);

				canvas.add(heartLabel, JLayeredPane.MODAL_LAYER);
			} catch (Exception e) { //하트 사진이 안 불러지면 선으로
				drawSingleThickLine(canvas, rootX + BOX_W, rootY + BOX_H / 2, sX, rootY + BOX_H / 2, paneW, paneH);
			}
		}

        /* ─ 자식 리스트 (수평 스크롤) ─ */
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        row.add(new JLabel("자식"));
        row.add(Box.createHorizontalStrut(10));

        for (Character c : children) {
            row.add(boxedPerson(c, false));      // 바로 추가!
            row.add(Box.createHorizontalStrut(10));
        }

        JScrollPane childScroll = new JScrollPane(
                row,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        childScroll.setPreferredSize(new Dimension(0, BOX_H + NAME_H + 30));

        add(childScroll, BorderLayout.SOUTH);
    }

    /* ────────────────── Helper : 캐릭터 패널 ────────────────── */
    private JPanel boxedPerson(Character c, boolean highlight) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setBorder(highlight ? BorderFactory.createLineBorder(Color.YELLOW, HL_BORDER) : BorderFactory.createEmptyBorder());

        /* 이미지 레이어 (Trait 아이콘들을 순서대로 겹침) */
        JLayeredPane lp = new JLayeredPane();
        lp.setPreferredSize(new Dimension(BOX_W, BOX_H));

        // 표현된 형질 목록, 순서를 “몸→눈→입→머리”로 정렬
        List<Trait> layers = c.getExpressTraits();
        List<Trait> sortedTraits = new ArrayList<>();
        for(String categoryName : TraitList.CATEGORIES){
            for(Trait t : layers){
                if(t.getCategory().equals(categoryName))
                    sortedTraits.add(t);
            }
        }
        layers.clear();
        layers.addAll(sortedTraits);

        for (int i = 0; i < layers.size(); i++) {
            ImageIcon ico = layers.get(i).getIcon();
            if (ico == null) continue;

            Image img = ico.getImage().getScaledInstance(BOX_W, BOX_H, Image.SCALE_SMOOTH);
            JLabel lbl = new JLabel(new ImageIcon(img));
            lbl.setBounds(0, 0, BOX_W, BOX_H);
            lp.add(lbl, Integer.valueOf(i)); // 앞일수록 위로
        }
        lp.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(lp);

        /* 이름 라벨 */
        JLabel nameLbl = new JLabel(c.getName() + " (" + (c.getGender() == Gender.MALE ? "남" : "여") + ")", SwingConstants.CENTER);
        nameLbl.setPreferredSize(new Dimension(BOX_W, NAME_H));
        nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(nameLbl);

        return box;
    }

    /* ────────────────── Helper : 선 그리기 ────────────────── */
    private void drawThickLine(JLayeredPane pane,
                               int[] xs, int yMid, int parentY,
                               int w, int h) {
        if (xs.length == 0) return;
        int xMin = Arrays.stream(xs).min().orElse(xs[0]);
        int xMax = Arrays.stream(xs).max().orElse(xs[0]);
        int xm   = (xMin + xMax) / 2;

        drawLine(pane, xMin, yMid, xMax, yMid, w, h);  // 수평
        drawLine(pane,  xm, yMid,  xm, parentY, w, h); // 수직
    }

    private void drawSingleThickLine(JLayeredPane pane,
                                     int x1,int y1,int x2,int y2,
                                     int w,int h) {
        drawLine(pane, x1, y1, x2, y2, w, h);
    }

    private void drawLine(JLayeredPane pane,
                          int x1,int y1,int x2,int y2,
                          int w,int h) {
        JComponent line = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(3));
                g2.drawLine(x1, y1, x2, y2);
            }
        };
        line.setBounds(0, 0, w, h);
        pane.add(line, JLayeredPane.DEFAULT_LAYER);
    }

    /* ────────────────── Helper : X 좌표 모음 ────────────────── */
    private int[] getLineXs(Character a, Character b, int[] gx, int offset) {
        List<Integer> xs = new ArrayList<>();
        if (a != null) xs.add(gx[offset]     + BOX_W / 2);
        if (b != null) xs.add(gx[offset + 1] + BOX_W / 2);
        return xs.stream().mapToInt(Integer::intValue).toArray();
    }

    /* ────────────────── Helper : 데이터 탐색 ────────────────── */
    private Character findById(int id) {
        for (Character ch : CharacterList.getCharacters())
            if (ch.getId() == id) return ch;
        return null;
    }

    private Character findSpouse(Character c) {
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
}