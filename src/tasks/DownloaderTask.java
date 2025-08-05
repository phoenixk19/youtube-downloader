package tasks;

import javax.swing.*;
import java.io.*;

public class DownloaderTask extends SwingWorker<Void, Void> {

    private final String url;
    private final String savePath;
    private final String format;
    private final Runnable onFinish;
    private final JTextArea consoleOutput;

    public DownloaderTask(String url, String savePath, String format, Runnable onFinish, JTextArea consoleOutput) {
        this.url = url;
        this.savePath = savePath;
        this.format = format;
        this.onFinish = onFinish;
        this.consoleOutput = consoleOutput;
    }

    @Override
    protected Void doInBackground() {
        try {
            String outputTemplate = new File(savePath, "%(title)s.%(ext)s").getAbsolutePath();

            ProcessBuilder builder = format.equals("mp3")
                    ? new ProcessBuilder("yt-dlp.exe", "-x", "--audio-format", "mp3", "-o", outputTemplate, url)
                    : new ProcessBuilder("yt-dlp.exe", "-f", "bestvideo+bestaudio", "-o", outputTemplate, url);

            builder.redirectErrorStream(true);
            Process process = builder.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                final String log = line;
                SwingUtilities.invokeLater(() -> consoleOutput.append(log + "\n"));
            }

            process.waitFor();

        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, "Download failed:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
        }
        return null;
    }

    @Override
    protected void done() {
        onFinish.run();
    }
}
