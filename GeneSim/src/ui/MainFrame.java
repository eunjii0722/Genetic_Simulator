package ui;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import model.impl.Character;
import service.CharacterList;

import java.awt.*;
import java.io.File;
import java.io.IOException;

//MainFrame.java - 메인 윈도우(Frame), 메뉴바, contentPane 관리

public class MainFrame extends JFrame {
	private JPanel contentPanel;

	//세이브파일 디폴트 경로
	private static final File DEFAULT_DIR = new File("src/save");

	public MainFrame() {
		setTitle("GeneSim");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(900, 750);
		setLocationRelativeTo(null);

		initMenuBar();
		contentPanel = new JPanel(new BorderLayout());
		add(contentPanel, BorderLayout.CENTER);

		showStartScreen();
		setVisible(true);
	}

	//메뉴바 설정
	private void initMenuBar() {
		JMenuBar mb = new JMenuBar();

		//파일 탭
		JMenu file = new JMenu("파일");

		//새로 시작 메뉴 - 모든 캐릭터 초기화 후 시작화면으로
		JMenuItem newItem = new JMenuItem("새로 시작");
		newItem.addActionListener(e -> {
			CharacterList.clear();
			showStartScreen();
		});
		file.add(newItem);
		
		file.addSeparator();

		//저장 메뉴
		JMenuItem saveItem = new JMenuItem("저장");
		saveItem.addActionListener(e -> {
			FileNameExtensionFilter filter = new FileNameExtensionFilter("GeneSim Save (*.save)", "save");

			JFileChooser fc = new JFileChooser(DEFAULT_DIR);
			fc.setDialogTitle("Save As");
			fc.setFileFilter(filter);
			fc.setSelectedFile(new File(DEFAULT_DIR, "untitled.save"));

			if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
				File f = fc.getSelectedFile();
				if (!f.getName().toLowerCase().endsWith(".save")) {
					f = new File(f.getAbsolutePath() + ".save");
				}
				try {
					CharacterList.fileSave(f.getAbsolutePath());
					JOptionPane.showMessageDialog(this, "저장 완료!");
				} catch (IOException ex) {
					JOptionPane.showMessageDialog(this, "저장 실패: " + ex.getMessage(), "Error",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		});
		file.add(saveItem);

		//불러오기 메뉴
		JMenuItem loadItem = new JMenuItem("불러오기");
		loadItem.addActionListener(e -> {
			FileNameExtensionFilter filter = new FileNameExtensionFilter("GeneSim Save (*.save)", "save");

			JFileChooser fc = new JFileChooser(DEFAULT_DIR);
			fc.setDialogTitle("Open");
			fc.setFileFilter(filter);

			if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
				File f = fc.getSelectedFile();
				try {
					CharacterList.fileLoad(f.getAbsolutePath());
					JOptionPane.showMessageDialog(this, "불러오기 완료!");
					showDetailScreen();
				} catch (IOException ex) {
					JOptionPane.showMessageDialog(this, "불러오기 실패: " + ex.getMessage(), "Error",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		});
		file.add(loadItem);
		
		file.addSeparator();

		//종료 메뉴
		JMenuItem exitItem = new JMenuItem("종료");
		exitItem.addActionListener(e -> System.exit(0));
		file.add(exitItem);

		mb.add(file);

		//이동 탭
		JMenu view = new JMenu("이동");

		JMenuItem charCreationItem = new JMenuItem("캐릭터 생성하기");
		charCreationItem.addActionListener(e -> showCreationScreen());
		view.add(charCreationItem);

		JMenuItem charListItem = new JMenuItem("캐릭터 리스트");
		charListItem.addActionListener(e -> showDetailScreen());
		view.add(charListItem);

		JMenuItem familyTree = new JMenuItem("가계도");
		familyTree.addActionListener(e -> showFamilyTree());
		view.add(familyTree);

		mb.add(view);

		// 결혼 탭 - 핵심기능이기에 따로 분리
		JMenu marry = new JMenu("결혼");
		JMenuItem marryItem = new JMenuItem("결혼하기");
		marryItem.addActionListener(e -> showMarryScreen());
		marry.add(marryItem);
		mb.add(marry);

		setJMenuBar(mb);
	}

	//초기화면
	private void showStartScreen() {
	    contentPanel.removeAll();

	    JLabel title = new JLabel("GeneSim", SwingConstants.CENTER);
	    title.setFont(new Font("Arial", Font.BOLD, 32));
	    title.setAlignmentX(0.5f);
	    title.setAlignmentY(0.5f);

	    JPanel center = new JPanel();
	    center.setLayout(new OverlayLayout(center));

	    // 이미지 로딩 - 로딩 실패시 텍스트로 표시
	    JLabel imgLabel = null;
	    ImageIcon icon = new ImageIcon("src/resources/image/main.png");
	    if (icon.getIconWidth() > 0) {
	        int targetH = 700;
	        int targetW = (int)(icon.getIconWidth() * (targetH / (double)icon.getIconHeight()));
	        Image scaled = icon.getImage().getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
	        imgLabel = new JLabel(new ImageIcon(scaled));
	        imgLabel.setAlignmentX(0.5f);
	        imgLabel.setAlignmentY(0.5f);
	        center.add(imgLabel);
	    }
	    else {
		    center.add(title);
	    }
	    contentPanel.add(center, BorderLayout.CENTER);

	    JButton startBtn = new JButton("시작하기");
	    startBtn.setFont(new Font("함초롬돋음", Font.PLAIN, 18));
	    startBtn.addActionListener(e -> showCreationScreen());
	    JPanel south = new JPanel();
	    south.add(startBtn);
	    contentPanel.add(south, BorderLayout.SOUTH);

	    contentPanel.revalidate();
	    contentPanel.repaint();
	}

	private void showCreationScreen() {
		contentPanel.removeAll();
		CharacterCreationPanel creationPanel = new CharacterCreationPanel();
		contentPanel.add(creationPanel, BorderLayout.CENTER);
		contentPanel.revalidate();
		contentPanel.repaint();
	}
	
	// 캐릭터 유무 체크
	private boolean checkCharactersEmpty() {
        if (CharacterList.getCharacters().isEmpty()) {
            JOptionPane.showMessageDialog(this, "먼저 캐릭터를 생성해 주세요.");
            return true;
        }
        return false;
    }

	private void showDetailScreen() {
		if (checkCharactersEmpty()) return;
		contentPanel.removeAll();
		CharacterDetailPanel detailPanel = new CharacterDetailPanel(this);
		contentPanel.add(detailPanel, BorderLayout.CENTER);
		contentPanel.revalidate();
		contentPanel.repaint();
	}

	private void showFamilyTree() {
		if (checkCharactersEmpty()) return;
		JDialog dlg = new JDialog(this, "가계도 선택", true);
		dlg.setSize(1000, 450);
		dlg.setLocationRelativeTo(this);
		Container cp = dlg.getContentPane();
		cp.setLayout(new BoxLayout(cp, BoxLayout.Y_AXIS));

		new FamilyTreePanel(this, cp, dlg);
		dlg.setVisible(true);
	}

	private void showMarryScreen() {
		if (checkCharactersEmpty()) return;
		JDialog dlg = new JDialog(this, "결혼하기", true);
		dlg.setSize(500, 700);
		dlg.setLocationRelativeTo(this);
		dlg.getContentPane().setLayout(new BoxLayout(dlg.getContentPane(), BoxLayout.Y_AXIS));

		dlg.getContentPane().add(new MarryPanel(this));
		dlg.setVisible(true);
	}

	protected void showPedigree(Character root) {
		JDialog dlg = new JDialog(this, root.getName() + "의 가계도", true);
		dlg.getContentPane().add(new PedigreePanel(root));
		dlg.pack();
		dlg.setLocationRelativeTo(this);
		dlg.setVisible(true);
	}
}