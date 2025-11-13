import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class DownloadThread extends Thread {
    private String fileURL;
    private String partFile;
    private int start, end;

    public DownloadThread(String fileURL, String partFile, int start, int end) {
        this.fileURL = fileURL;
        this.partFile = partFile;
        this.start = start;
        this.end = end;
    }

    @Override
    public void run() {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(fileURL).openConnection();
            conn.setRequestProperty("Range", "bytes=" + start + "-" + end);

            try (InputStream in = conn.getInputStream();
                 RandomAccessFile raf = new RandomAccessFile(partFile, "rw")) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    raf.write(buffer, 0, bytesRead);
                }
            }

            conn.disconnect();
            System.out.println("Downloaded part: " + start + " - " + end);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
