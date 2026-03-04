package ui;

import model.impl.Character;
import model.impl.Trait;
import model.impl.TraitList;
import service.CharacterList;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.awt.event.*;

import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

//CharacterDetailPanel.java - 생성된 캐릭터들을 썸네일로 보여줌. 썸네일 클릭 시 상세 정보를 표시하며 가계도로 이동 가능

public class CharacterDetailPanel extends JPanel {
    private static final int LABEL_H = 40;
    private static final int COLUMNS = 4;
    private static final int GAP = 10;
    private static final int CELL_WIDTH = 180;
    private static final int CELL_HEIGHT = 280;

    private final MainFrame owner;

    public CharacterDetailPanel(MainFrame owner) {
        this.owner = owner;
        setLayout(new BorderLayout());
        initUI();
    }

    // UI 초기화 + 캐릭터 목록 갱신
    private void initUI() {
        removeAll();

        List<Character> chars = CharacterList.getCharacters();
        int rows = Math.max(2, (chars.size() + COLUMNS - 1) / COLUMNS);

        /* ───── grid ───── */
        JPanel grid = new JPanel(new GridLayout(rows, COLUMNS, GAP, GAP));
        grid.setBorder(new EmptyBorder(GAP, GAP, GAP, GAP));

        for (Character ch : chars) {
            JPanel cell = createCell(ch);
            cell.setPreferredSize(new Dimension(CELL_WIDTH, CELL_HEIGHT + LABEL_H));
            grid.add(cell);
        }

        /* 빈 칸 채우기 */
        int totalCells = rows * COLUMNS;
        while (grid.getComponentCount() < totalCells) {
            JPanel empty = new JPanel();
            empty.setPreferredSize(new Dimension(CELL_WIDTH, CELL_HEIGHT + LABEL_H));
            grid.add(empty);
        }

        // 그리드 크기 설정
        int gridW = COLUMNS * CELL_WIDTH + (COLUMNS - 1) * GAP + 2 * GAP;
        int gridH = rows    * (CELL_HEIGHT + LABEL_H)
                  + (rows - 1) * GAP + 2 * GAP;
        grid.setPreferredSize(new Dimension(gridW, gridH));

        // 스크롤바 설정: 캐릭터가 8명 초과일 때 세로 스크롤
        if (chars.size() > COLUMNS * 2) {
            JScrollPane scroll = new JScrollPane(
                    grid,
                    JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                    JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

            int viewW = COLUMNS * CELL_WIDTH
                      + (COLUMNS - 1) * GAP + 2 * GAP;

            int viewH = 2 * (CELL_HEIGHT + LABEL_H)
                      + (2 - 1) * GAP + 2 * GAP;

            int sb = UIManager.getInt("ScrollBar.width");
            if (sb <= 0) sb = 18;

            scroll.setPreferredSize(new Dimension(viewW + sb, viewH));
            add(scroll, BorderLayout.CENTER);
        } else {
            add(grid, BorderLayout.CENTER);
        }

        revalidate();
        repaint();
    }

    // 캐릭터 셀 설정
    private JPanel createCell(Character c) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JPanel thumb = createThumbnailPane(c);
        cell.add(thumb, BorderLayout.CENTER);

        JLabel name = new JLabel("Name: " + c.getName(), SwingConstants.CENTER);
        name.setPreferredSize(new Dimension(CELL_WIDTH, LABEL_H));
        cell.add(name, BorderLayout.SOUTH);

        cell.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showDetailFrame(c); }
        });
        return cell;
    }

    private JPanel createThumbnailPane(Character c) {
        List<Trait> traits = new ArrayList<>(c.getExpressTraits());
        List<String> order = Arrays.asList(TraitList.CATEGORIES);
        traits.sort(Comparator.comparingInt(t -> order.indexOf(t.getCategory())));

        return new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int w = getWidth(), h = getHeight();
                for (Trait t : traits) {
                    ImageIcon icon = t.getIcon();
                    if (icon == null) continue;
                    Image img = icon.getImage();
                    int iw = icon.getIconWidth(), ih = icon.getIconHeight();
                    double s = Math.max((double) w / iw, (double) h / ih);
                    int nw = (int) (iw * s), nh = (int) (ih * s);
                    int x = (w - nw) / 2, y = (h - nh) / 2;
                    g.drawImage(img, x, y, nw, nh, this);
                }
            }
        };
    }

    // 캐릭터 상세보기 창
    private void showDetailFrame(Character c) {
        JFrame f = new JFrame("Character ID: " + c.getId());
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setLayout(new BorderLayout());

        JPanel preview = createThumbnailPane(c);
        preview.setPreferredSize(new Dimension(300, 400));
        f.add(preview, BorderLayout.CENTER);

        JPanel info = new JPanel();
        info.setLayout(new BorderLayout());
        info.setBorder(new EmptyBorder(10, 10, 10, 10));

        //캐릭터 세부정보창 표시할 정보
        JPanel data = new JPanel();
        data.setLayout(new BoxLayout(data, BoxLayout.Y_AXIS));
        data.add(new JLabel("ID: " + c.getId()));
        data.add(new JLabel("이름: " + c.getName()));
        data.add(new JLabel("부모1: " + parentDesc(c.getParent1Id())));
        data.add(new JLabel("부모2: " + parentDesc(c.getParent2Id())));
        data.add(new JLabel("─ 유전자 ─"));
        data.add(new JLabel("유전자1: " + geneDesc(c.getTraits1())));
        data.add(new JLabel("유전자2: " + geneDesc(c.getTraits2())));
        data.add(new JLabel("돌연변이: " + c.getMutation()));

        info.add(data, BorderLayout.CENTER);

        JButton pedigreeBtn = new JButton("가계도 보기");
        pedigreeBtn.addActionListener(e -> owner.showPedigree(c));

        JButton renameBtn = new JButton("이름 바꾸기");
        renameBtn.addActionListener(e -> {
            String newName = JOptionPane.showInputDialog(f, "새 이름을 입력하세요:", c.getName());
            if (newName != null) {
                newName = newName.trim();
                if (!newName.isEmpty() && !newName.equals(c.getName())) {
                    c.setName(newName);
                    JOptionPane.showMessageDialog(f, "변경 완료!");
                    initUI();
                    f.dispose();
                    showDetailFrame(c);
                }
                else if(newName.isEmpty()){
                    JOptionPane.showMessageDialog(f, "이름을 비워둘 수 없습니다.");
                }
            }
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.add(pedigreeBtn);
        btns.add(renameBtn);
        info.add(btns, BorderLayout.SOUTH);

        f.add(info, BorderLayout.SOUTH);
        f.pack();
        f.setLocationRelativeTo(this);
        f.setVisible(true);
    }

    //상세보기창 부모ID, 유전자 문자열 처리
    private String parentDesc(Integer id) {
        if (id == null) return "없음";
        return CharacterList.getCharacters().stream()
                .filter(ch -> ch.getId() == id)
                .map(ch -> ch.getName() + " (" + id + ")")
                .findFirst().orElse("ID " + id);
    }
    
    //상세보기창 유전자 문자열 처리
    private String geneDesc(List<Trait> list) {
        return list.stream()
                   .map(t -> t.getCategory() + ":" + t.getId())
                   .collect(Collectors.joining(", "));
    }
}