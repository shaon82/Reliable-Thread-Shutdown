import java.io.PrintWriter;
import java.io.Writer;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;

public class ReliableShutdown {

    private static final int CAPACITY = 100;

    private final BlockingDeque<String> queue;

    private final PrintWriter printWriter;

    private final LoggerThread loggerThread;

    private boolean isShutdown = false;

    private int reservations = 0;


    public ReliableShutdown(Writer writer) {
        this.queue = new LinkedBlockingDeque<>(CAPACITY);
        this.printWriter = new PrintWriter(writer,true);
        this.loggerThread = new LoggerThread();
    }


    public void start(){
        loggerThread.start();
    }

    public void stop(){

        synchronized (this){
            isShutdown = true;
        }
        loggerThread.interrupt();
    }


    public void log(String msg) throws InterruptedException {
        synchronized (this){
            if (isShutdown){
                throw new IllegalStateException("Logger is shutdown");
            }
            ++reservations;
        }
        queue.put(msg);
    }

    private class LoggerThread extends Thread{

        public void run(){
            try {
                while (true){
                    try {
                        synchronized (ReliableShutdown.this){

                            if (isShutdown && reservations <= 0){
                                break;
                            }
                        }
                        String msg = queue.take();
                        synchronized (ReliableShutdown.this){
                            --reservations;
                        }
                        printWriter.println(msg);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }catch (Exception e){

            }
        }
    }
}
