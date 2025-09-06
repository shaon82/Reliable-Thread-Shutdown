import java.io.PrintWriter;
import java.io.Writer;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;

public class LogWriter {

    private static final int CAPACITY = 100;

    private final BlockingDeque<String> queue;

    private final LoggerThread loggerThread;

    public LogWriter(Writer writer) {
        this.queue = new LinkedBlockingDeque<>(CAPACITY);
        this.loggerThread = new LoggerThread(writer);
    }


    public void start(){
        loggerThread.start();
    }


    public void stop(){
        loggerThread.interrupt();
    }


    public void log(String message) throws InterruptedException {
        queue.put(message);
    }


    private class LoggerThread extends Thread{

        private final PrintWriter printWriter;

        public LoggerThread(Writer writer) {
            this.printWriter = new PrintWriter(writer,true);
        }

        public void run(){
            try {
                while (true){
                    String sms = queue.take();
                    printWriter.println(sms);
                }
            }catch (Exception e){

            }finally {
                printWriter.close();
            }
        }
    }
}
