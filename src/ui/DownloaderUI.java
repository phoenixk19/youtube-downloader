package ui;

import tasks.DownloaderTask;
import util.Utils;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class DownloaderUI {

    private JFrame frame;
    private JTextField urlField;
    private JTextField locationField;
    private JRadioButton mp3Button;
    private JRadioButton mp4Button;
    private JTextArea consoleArea;
    private JButton downloadButton;

    public void createAndShowGUI() {
        frame = new JFrame("YouTube Downloader");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 500);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(new Color(35, 35, 35));

        frame.add(createTitlePanel(), BorderLayout.NORTH);
        frame.add(createMainPanel(), BorderLayout.CENTER);
        frame.add(createConsolePanel(), BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    private JPanel createTitlePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(25, 25, 25));
        JLabel title = new JLabel("YouTube Downloader");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        panel.add(title);
        return panel;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        mainPanel.setBackground(new Color(35, 35, 35));

        // URL Panel
        JPanel urlPanel = new JPanel(new BorderLayout(10, 10));
        urlPanel.setBackground(new Color(35, 35, 35));
        JLabel urlLabel = createLabel("YouTube URL:");
        urlField = createTextField();
        urlPanel.add(urlLabel, BorderLayout.WEST);
        urlPanel.add(urlField, BorderLayout.CENTER);

        // Format Panel
        JPanel formatPanel = new JPanel();
        formatPanel.setBackground(new Color(35, 35, 35));
        mp3Button = new JRadioButton("MP3");
        mp4Button = new JRadioButton("MP4");
        ButtonGroup formatGroup = new ButtonGroup();
        formatGroup.add(mp3Button);
        formatGroup.add(mp4Button);
        mp3Button.setSelected(true);

        styleRadioButton(mp3Button);
        styleRadioButton(mp4Button);

        formatPanel.add(createLabel("Format:"));
        formatPanel.add(mp3Button);
        formatPanel.add(mp4Button);

        // Location Panel
        JPanel locationPanel = new JPanel(new BorderLayout(10, 10));
        locationPanel.setBackground(new Color(35, 35, 35));
        JLabel locationLabel = createLabel("Save Location:");
        locationField = createTextField();
        JButton browseBtn = createButton("Browse");
        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                File selected = chooser.getSelectedFile();
                locationField.setText(selected.getAbsolutePath());
            }
        });

        locationPanel.add(locationLabel, BorderLayout.WEST);
        locationPanel.add(locationField, BorderLayout.CENTER);
        locationPanel.add(browseBtn, BorderLayout.EAST);

        // Download Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(35, 35, 35));
        downloadButton = createButton("Download");
        downloadButton.setPreferredSize(new Dimension(150, 40));
        downloadButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        downloadButton.addActionListener(e -> startDownload());
        buttonPanel.add(downloadButton);

        mainPanel.add(urlPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(formatPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(locationPanel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(buttonPanel);

        return mainPanel;
    }

    private JPanel createConsolePanel() {
        consoleArea = new JTextArea(10, 60);
        consoleArea.setEditable(false);
        consoleArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        consoleArea.setBackground(new Color(20, 20, 20));
        consoleArea.setForeground(new Color(0, 255, 0));
        JScrollPane scrollPane = new JScrollPane(consoleArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), "Console"));

        JPanel consolePanel = new JPanel(new BorderLayout());
        consolePanel.setBackground(new Color(35, 35, 35));
        consolePanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));
        consolePanel.add(scrollPane, BorderLayout.CENTER);
        return consolePanel;
    }

    private void startDownload() {
        String url = urlField.getText().trim();
        String savePath = locationField.getText().trim();
        String format = mp3Button.isSelected() ? "mp3" : "mp4";

        if (!Utils.isValidURL(url)) {
            Utils.showError(frame, "Invalid YouTube URL.");
            return;
        }

        if (savePath.isEmpty()) {
            Utils.showError(frame, "Please choose a save location.");
            return;
        }

        File exe = new File("yt-dlp.exe");
        if (!exe.exists()) {
            Utils.showError(frame, "yt-dlp.exe not found in project folder.");
            return;
        }

        downloadButton.setEnabled(false);
        consoleArea.setText("");

        new DownloaderTask(url, savePath, format, () -> {
            SwingUtilities.invokeLater(() -> {
                downloadButton.setEnabled(true);
                consoleArea.append("\nDownload complete.");
            });
        }, consoleArea).execute();
    }

    // UI Helper Methods
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField(30);
        field.setBackground(new Color(50, 50, 50));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        return field;
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(60, 120, 200));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    private void styleRadioButton(JRadioButton rb) {
        rb.setBackground(new Color(35, 35, 35));
        rb.setForeground(Color.WHITE);
        rb.setFocusPainted(false);
        rb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }
}
