package ui;

import model.impl.Character;
import model.impl.Trait;
import model.impl.Gender;
import service.ChildBirthService;

import javax.swing.*;

import java.awt.*;

//ChildBirthDialog.java - 결혼 후 자식을 생성하여 이름 입력까지 처리하는 모달 다이얼로그

public class ChildBirthDialog extends JDialog {
    private static final int BOX_W = 120;
    private static final int BOX_H = 150;

    private final JTextField nameField = new JTextField(10);
    private final JButton completeBtn = new JButton("완료");

    private final Character child; 

    public ChildBirthDialog(JFrame owner, Character parent1, Character parent2) {
        super(owner, "자식 탄생", true);

        //새로운 자식 생성
        child = ChildBirthService.newChild(parent1, parent2);

        // 자식 탄생 다이얼로그
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
        add(Box.createVerticalStrut(10));

        JLabel title = new JLabel("자식 탄생", SwingConstants.CENTER);
        title.setFont(new Font("함초롬돋음", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(10));

        JLabel genderLbl = new JLabel(
            "성별: " + (child.getGender()==Gender.MALE ? "남자" : "여자"),
            SwingConstants.CENTER
        );
        genderLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(genderLbl);
        add(Box.createVerticalStrut(10));

        //캐릭터 이미지 표시
        JLayeredPane imgPane = new JLayeredPane();
        imgPane.setPreferredSize(new Dimension(BOX_W, BOX_H));
        imgPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        imgPane.setMaximumSize(new Dimension(BOX_W, BOX_H));

        for (int i = 0; i < child.getExpressTraits().size(); i++) {
            Trait t = child.getExpressTraits().get(i);
            Image img = t.getIcon().getImage().getScaledInstance(BOX_W, BOX_H, Image.SCALE_SMOOTH);
            JLabel lbl = new JLabel(new ImageIcon(img));
            lbl.setBounds(0, 0, BOX_W, BOX_H);
            imgPane.add(lbl, Integer.valueOf(i));
        }
        add(imgPane);
        add(Box.createVerticalStrut(10));

        //이름 입력
        JPanel np = new JPanel(new FlowLayout(FlowLayout.CENTER));
        np.add(new JLabel("이름:"));
        np.add(nameField);
        add(np);
        add(Box.createVerticalStrut(10));

        completeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        completeBtn.addActionListener(e -> {
            if (nameField.getText().trim().isEmpty()) {
                // 이름이 비어 있다면 에러 메시지
                JOptionPane.showMessageDialog(
                    this,
                    "이름을 입력해 주세요.",
                    "입력 오류",
                    JOptionPane.ERROR_MESSAGE
                );
            } else {
            	String newName = nameField.getText().trim();
                child.setName(newName);
                JOptionPane.showMessageDialog(this, newName + " 생성 완료!");
                dispose();
            }
        });
        add(completeBtn);
        
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        pack();
        setLocationRelativeTo(owner);
        setVisible(true);
    }
}