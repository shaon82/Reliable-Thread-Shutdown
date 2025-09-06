import java.io.OutputStreamWriter;

public class Main {
    public static void main(String[] args) throws Exception{


        LogWriter logWriter = new LogWriter(new OutputStreamWriter(System.out));

        logWriter.start();


        for (int i = 1; i <= 10; i++){
            logWriter.log("Log message " + i);
            Thread.sleep(200);
        }

        Thread.sleep(1000);
        logWriter.stop();

        System.out.println("Logger stopped.");


    }
}