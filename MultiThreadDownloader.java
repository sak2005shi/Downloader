import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class MultiThreadDownloader {
    private static final int THREAD_COUNT = 4; // number of download threads
    private String fileURL;
    private String saveFile;

    public MultiThreadDownloader(String fileURL, String saveFile) {
        this.fileURL = fileURL;
        this.saveFile = saveFile;
    }

    public void download() throws Exception {
        // Step 1: Get file size
        URL url = new URL(fileURL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        int fileSize = conn.getContentLength();
        conn.disconnect();

        System.out.println("File size: " + fileSize + " bytes");

        // Step 2: Calculate part size
        int partSize = fileSize / THREAD_COUNT;
        DownloadThread[] threads = new DownloadThread[THREAD_COUNT];

        // Step 3: Start threads
        for (int i = 0; i < THREAD_COUNT; i++) {
            int start = i * partSize;
            int end = (i == THREAD_COUNT - 1) ? fileSize : (start + partSize - 1);

            threads[i] = new DownloadThread(fileURL, saveFile + ".part" + i, start, end);
            threads[i].start();
        }

        // Step 4: Wait for all threads
        for (DownloadThread t : threads) {
            t.join();
        }

        // Step 5: Merge parts
        mergeParts(THREAD_COUNT, saveFile);
        System.out.println("Download complete: " + saveFile);
    }

    private void mergeParts(int count, String saveFile) throws IOException {
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(saveFile))) {
            for (int i = 0; i < count; i++) {
                try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(saveFile + ".part" + i))) {
                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = bis.read(buffer)) != -1) {
                        bos.write(buffer, 0, bytesRead);
                    }
                }
                new File(saveFile + ".part" + i).delete(); // delete temp part
            }
        }
    }

    public static void main(String[] args) throws Exception {
        // Example file (small test first!)
        String fileURL = "http://speed.hetzner.de/100MB.bin";

        String saveFile = "downloaded_file.bin";

        MultiThreadDownloader downloader = new MultiThreadDownloader(fileURL, saveFile);
        downloader.download();
    }
}
