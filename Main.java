import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
public class Main {
    public static void main(String[] args) throws Exception {
        Threads.createTestFile();
        long syncTime = Threads.syncCopy();
        long parallelTime = Threads.parallelCopy();
        System.out.println("\nРезультаты:");
        System.out.println("Синхронное: " + syncTime / 1000 + " мкс");
        System.out.println("Параллельное: " + parallelTime / 1000 + " мкс");
        if(syncTime >= parallelTime){
            System.out.println("Параллельное быстрее");
        } else {
            System.out.println("Синхронное быстрее");
        }
        System.out.println("Разница: " + (syncTime - parallelTime) / 1000 + " мкс");
    }
}
class Threads {
    private static final int BUFFER = 4096;
    // Синхронное копирование
    public static long syncCopy() throws IOException {
        long start = System.nanoTime();
        Path src = Paths.get("testiki.txt");
        Path dst1 = Paths.get("testtt1.txt");
        Path dst2 = Paths.get("testtt2.txt");
        copyFile(src, dst1);
        copyFile(src, dst2);
        long time = System.nanoTime() - start;
        System.out.println("Синхронное копирование завершено");
        return time;
    }
    // Параллельное копирование
    public static long parallelCopy() throws InterruptedException {
        long start = System.nanoTime();
        Thread t1 = new Thread(() -> {
            try {
                copyFile(Paths.get("testiki.txt"), Paths.get("testtt3.txt"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        Thread t2 = new Thread(() -> {
            try {
                copyFile(Paths.get("testiki.txt"), Paths.get("testtt4.txt"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        long time = System.nanoTime() - start;
        System.out.println("Параллельное копирование завершено");
        return time;
    }
    private static void copyFile(Path source, Path target) throws IOException {
        try (FileChannel in = FileChannel.open(source, StandardOpenOption.READ);
             FileChannel out = FileChannel.open(target, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
            ByteBuffer buf = ByteBuffer.allocateDirect(BUFFER);
            while (in.read(buf) != -1) {
                buf.flip();
                out.write(buf);
                buf.clear();
            }
        }
    }
    public static void createTestFile() throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            sb.append("Строка ").append(i).append(": текст\n");
        }
        Files.writeString(Paths.get("testiki.txt"), sb.toString());
        System.out.println("Тестовый файл создан");
    }
}