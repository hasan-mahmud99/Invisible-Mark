import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;

public class StegoController {
    private BufferedImage currentImage;

    public void showEmbedDialog(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Embed Image Message", true);
        dialog.setSize(650, 450);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.decode("#F5F5F5"));

        JLabel header = dialogHeader("Embed Image Message");
        dialog.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.decode("#F5F5F5"));

        JTextArea msgArea = new JTextArea(5, 40);
        JScrollPane msgScroll = new JScrollPane(msgArea);
        msgScroll.setBorder(BorderFactory.createTitledBorder("Message"));

        JPasswordField passwordField = new JPasswordField(20);
        JPanel passPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        passPanel.setBackground(Color.decode("#F5F5F5"));
        passPanel.add(new JLabel("Password:"));
        passPanel.add(passwordField);

        JLabel preview = new JLabel("Drag image here or click to select", JLabel.CENTER);
        preview.setPreferredSize(new Dimension(300, 200));
        preview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        preview.setTransferHandler(new ImageDropHandler(dialog, preview));
        preview.setOpaque(true);
        preview.setBackground(Color.WHITE);

        JButton selectImageBtn = styledButton("Select Image");
        selectImageBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                try {
                    File selectedFile = chooser.getSelectedFile();
                    setCurrentImage(selectedFile, preview);
                } catch (IOException ex) {
                    showError(dialog, "Failed to load image.");
                }
            }
        });

        JPanel westPanel = new JPanel(new BorderLayout());
        westPanel.setBackground(Color.decode("#F5F5F5"));
        westPanel.add(preview, BorderLayout.CENTER);
        westPanel.add(selectImageBtn, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(Color.decode("#F5F5F5"));
        JButton embedNow = styledButton("Embed & Save");
        JButton exit = styledButton("Exit");

        embedNow.addActionListener(ev -> {
            String message = msgArea.getText().trim();
            String password = new String(passwordField.getPassword());

            if (currentImage == null) {
                showError(dialog, "Select or drop an image.");
                return;
            }
            if (message.isEmpty() || password.isEmpty()) {
                showError(dialog, "Enter both message and password.");
                return;
            }

            try {
                BufferedImage stego = embedMessage(password, message);
                File out = getNextOutputFile("output_", ".png");
                ImageIO.write(stego, "png", out);
                JOptionPane.showMessageDialog(dialog, "Message embedded into " + out.getName());
                dialog.dispose();
            } catch (IOException ex) {
                showError(dialog, "Error saving image.");
            }
        });

        exit.addActionListener(e -> dialog.dispose());

        bottomPanel.add(embedNow);
        bottomPanel.add(exit);

        content.add(westPanel, BorderLayout.WEST);
        content.add(msgScroll, BorderLayout.CENTER);
        content.add(passPanel, BorderLayout.SOUTH);

        dialog.add(content, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    public void showExtractDialog(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Check Image Copyright", true);
        dialog.setSize(650, 400);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.decode("#F5F5F5"));

        JLabel header = dialogHeader("Check Image Copyright");
        dialog.add(header, BorderLayout.NORTH);

        JTextArea outputArea = new JTextArea(5, 40);
        outputArea.setEditable(false);
        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setBorder(BorderFactory.createTitledBorder("Extracted Message"));

        JPasswordField passwordField = new JPasswordField(20);
        JPanel passPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        passPanel.setBackground(Color.decode("#F5F5F5"));
        passPanel.add(new JLabel("Password:"));
        passPanel.add(passwordField);

        JLabel preview = new JLabel("Drag image here or click to select", JLabel.CENTER);
        preview.setPreferredSize(new Dimension(300, 200));
        preview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        preview.setOpaque(true);
        preview.setBackground(Color.WHITE);
        preview.setTransferHandler(new ImageDropHandler(dialog, preview));

        JButton selectImageBtn = styledButton("Select Image");
        selectImageBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                try {
                    File selectedFile = chooser.getSelectedFile();
                    setCurrentImage(selectedFile, preview);
                } catch (IOException ex) {
                    showError(dialog, "Failed to load image.");
                }
            }
        });

        JButton extractBtn = styledButton("Check Copyright");
        JButton exit = styledButton("Exit");

        extractBtn.addActionListener(e -> {
            String password = new String(passwordField.getPassword());
            if (currentImage == null) {
                showError(dialog, "No image loaded.");
                return;
            }
            if (password.isEmpty()) {
                showError(dialog, "Enter a password.");
                return;
            }

            try {
                String message = extractMessage(password);
                outputArea.setText(message);
                JOptionPane.showMessageDialog(dialog,
                        "✔ Verified: This image contains a valid copyright watermark.",
                        "Verified", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                outputArea.setText("");
                JOptionPane.showMessageDialog(dialog,
                        "❌ Not Verified: " + ex.getMessage(),
                        "Not Verified", JOptionPane.ERROR_MESSAGE);
            }
        });

        exit.addActionListener(e -> dialog.dispose());

        JPanel controlPanel = new JPanel();
        controlPanel.setBackground(Color.decode("#F5F5F5"));
        controlPanel.add(extractBtn);
        controlPanel.add(exit);

        JPanel westPanel = new JPanel(new BorderLayout());
        westPanel.setBackground(Color.decode("#F5F5F5"));
        westPanel.add(preview, BorderLayout.CENTER);
        westPanel.add(selectImageBtn, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.decode("#F5F5F5"));
        centerPanel.add(passPanel, BorderLayout.NORTH);
        centerPanel.add(outputScroll, BorderLayout.CENTER);
        centerPanel.add(controlPanel, BorderLayout.SOUTH);

        dialog.add(westPanel, BorderLayout.WEST);
        dialog.add(centerPanel, BorderLayout.CENTER);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    public void showEmbedAudioDialog(JFrame parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Audio File (WAV)");
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File inputFile = chooser.getSelectedFile();

        String message = JOptionPane.showInputDialog(parent, "Enter message to embed:", "Embed Audio Message", JOptionPane.PLAIN_MESSAGE);
        if (message == null || message.trim().isEmpty()) return;

        JPasswordField passwordField = new JPasswordField();
        int result = JOptionPane.showConfirmDialog(parent, passwordField, "Enter password:", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        String password = new String(passwordField.getPassword());

        try {
            File out = getNextOutputFile("audio_output_", ".wav");
            AudioStegoUtil.embedMessage(inputFile, out, message, password);
            JOptionPane.showMessageDialog(parent, "✔ Audio message embedded into " + out.getName());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, "❌ Failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void showExtractAudioDialog(JFrame parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Audio File to Verify (WAV)");
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File inputFile = chooser.getSelectedFile();

        JPasswordField passwordField = new JPasswordField();
        int result = JOptionPane.showConfirmDialog(parent, passwordField, "Enter password:", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        String password = new String(passwordField.getPassword());

        try {
            String message = AudioStegoUtil.extractMessage(inputFile, password);
            JOptionPane.showMessageDialog(parent, "✔ Verified: " + message, "Verified", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, "❌ Not Verified: " + e.getMessage(), "Verification Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public BufferedImage getCurrentImage() {
        return currentImage;
    }

    public void setCurrentImage(File file, JLabel previewLabel) throws IOException {
        currentImage = ImageIO.read(file);
        previewLabel.setIcon(new ImageIcon(currentImage.getScaledInstance(300, -1, Image.SCALE_SMOOTH)));
    }

    public BufferedImage embedMessage(String password, String message) {
        String hash = SHA512.hash(password);
        byte[] finalBytes = (hash + message).getBytes();

        BufferedImage copy = new BufferedImage(currentImage.getWidth(), currentImage.getHeight(), BufferedImage.TYPE_INT_RGB);
        copy.getGraphics().drawImage(currentImage, 0, 0, null);

        byte[] fullMessage = new byte[finalBytes.length + 2];
        fullMessage[0] = (byte) (finalBytes.length >> 8);
        fullMessage[1] = (byte) (finalBytes.length & 0xFF);
        System.arraycopy(finalBytes, 0, fullMessage, 2, finalBytes.length);

        int byteIndex = 0, bitIndex = 0;
        outer:
        for (int y = 0; y < copy.getHeight(); y++) {
            for (int x = 0; x < copy.getWidth(); x++) {
                if (byteIndex >= fullMessage.length) break outer;
                int rgb = copy.getRGB(x, y);
                int blue = rgb & 0xFF;
                int bit = (fullMessage[byteIndex] >> (7 - bitIndex)) & 1;
                blue = (blue & 0xFE) | bit;
                int newRGB = (rgb & 0xFFFFFF00) | blue;
                copy.setRGB(x, y, newRGB);
                bitIndex++;
                if (bitIndex == 8) {
                    bitIndex = 0;
                    byteIndex++;
                }
            }
        }
        return copy;
    }

    public String extractMessage(String password) throws Exception {
        int x = 0, y = 0;
        int width = currentImage.getWidth();
        byte[] lenBytes = new byte[2];

        for (int i = 0; i < 16; i++) {
            int bit = currentImage.getRGB(x, y) & 1;
            lenBytes[i / 8] = (byte) ((lenBytes[i / 8] << 1) | bit);
            x++;
            if (x == width) { x = 0; y++; }
        }

        int len = ((lenBytes[0] & 0xFF) << 8) | (lenBytes[1] & 0xFF);
        byte[] message = new byte[len];
        int byteIndex = 0, bitIndex = 0;

        for (int i = 0; i < len * 8; i++) {
            int bit = currentImage.getRGB(x, y) & 1;
            message[byteIndex] = (byte) ((message[byteIndex] << 1) | bit);
            bitIndex++;
            if (bitIndex == 8) {
                bitIndex = 0;
                byteIndex++;
            }
            x++;
            if (x == width) { x = 0; y++; }
        }

        String fullMessage = new String(message);
        if (fullMessage.length() < 128) throw new Exception("Invalid or corrupted data.");

        String expectedHash = SHA512.hash(password);
        String actualHash = fullMessage.substring(0, 128);
        if (!expectedHash.equals(actualHash)) throw new Exception("Invalid password or watermark not found.");

        return fullMessage.substring(128);
    }

    public File getNextOutputFile(String prefix, String extension) {
        int index = 1;
        File file;
        do {
            file = new File(prefix + index + extension);
            index++;
        } while (file.exists());
        return file;
    }

    private JLabel dialogHeader(String text) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        label.setOpaque(true);
        label.setBackground(Color.decode("#00796B"));
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        return label;
    }

    private JButton styledButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(Color.decode("#00796B"));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        return btn;
    }

    private void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private class ImageDropHandler extends TransferHandler {
        private final JDialog dialog;
        private final JLabel preview;

        public ImageDropHandler(JDialog dialog, JLabel preview) {
            this.dialog = dialog;
            this.preview = preview;
        }

        @Override
        public boolean canImport(TransferSupport support) {
            return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
        }

        @Override
        public boolean importData(TransferSupport support) {
            try {
                Transferable t = support.getTransferable();
                List<File> files = (List<File>) t.getTransferData(DataFlavor.javaFileListFlavor);
                if (!files.isEmpty()) {
                    File file = files.get(0);
                    setCurrentImage(file, preview);
                    return true;
                }
            } catch (Exception e) {
                showError(dialog, "Drag-drop failed.");
            }
            return false;
        }
    }
}
