import java.awt.*;
import javax.swing.*;

public class StegoGUI {
    private final JFrame frame;
    private final JButton embedBtn;
    private final JButton extractBtn;
    private final JButton exitBtn;
    private final JButton embedAudioBtn;
    private final JButton checkAudioBtn;
    private final JButton aboutBtn;

    public StegoGUI(StegoController controller) {
        frame = new JFrame("Invisible Mark - Steganography");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 300);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(Color.decode("#F5F5F5"));

        JLabel title = new JLabel("Invisible Mark", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setOpaque(true);
        title.setBackground(Color.decode("#00796B"));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        frame.add(title, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(Color.decode("#FAFAFA")); // or #F5F5F5
        centerPanel.setLayout(new GridLayout(2, 3, 10, 10));
        

        embedBtn = styledButton("Embed Image Message");
        extractBtn = styledButton("Check Image Copyright");
        embedAudioBtn = styledButton("Embed Audio Message");
        checkAudioBtn = styledButton("Check Audio Copyright");
        aboutBtn = styledButton("About");
        exitBtn = styledButton("Exit");
        embedBtn.setBackground(new Color(0x00796B));       // Primary
extractBtn.setBackground(new Color(0x00796B));     // Primary
embedAudioBtn.setBackground(new Color(0x00796B));  // Primary
checkAudioBtn.setBackground(new Color(0x00796B));  // Primary
aboutBtn.setBackground(new Color(0x009688));       // Accent
exitBtn.setBackground(new Color(0x004D40));        // Stronger Exit

        embedBtn.addActionListener(e -> controller.showEmbedDialog(frame));
        extractBtn.addActionListener(e -> controller.showExtractDialog(frame));
        embedAudioBtn.addActionListener(e -> controller.showEmbedAudioDialog(frame));
        checkAudioBtn.addActionListener(e -> controller.showExtractAudioDialog(frame));
        aboutBtn.addActionListener(e -> showAboutDialog());
        exitBtn.addActionListener(e -> System.exit(0));

        centerPanel.add(embedBtn);
        centerPanel.add(extractBtn);
        centerPanel.add(embedAudioBtn);
        centerPanel.add(checkAudioBtn);
        centerPanel.add(aboutBtn);
        centerPanel.add(exitBtn);

        frame.add(centerPanel, BorderLayout.CENTER);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JButton styledButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(Color.decode("#00796B"));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        return btn;
    }

    private void showAboutDialog() {
        String message = "<html><h2>Invisible Mark</h2>"
            + "<p><strong>Creators:</strong> Hasan Mahmud & Sidratur Nur</p>"
            + "<p>This application allows secure copyright watermarking on image and audio files.</p>"
            + "<p>Protecting what’s yours, silently.</p></html>";
        JOptionPane.showMessageDialog(frame, message, "About", JOptionPane.INFORMATION_MESSAGE);
    }
}
