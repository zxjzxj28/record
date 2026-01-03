package edu.zju.record.util;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadUtil {
    private static final int runTime = Runtime.getRuntime().availableProcessors();
    private static final int KEEP_ALIVE_TIME = 1000;
    public static ThreadPoolExecutor taskExecutor = new ThreadPoolExecutor(runTime, runTime * 2,
            KEEP_ALIVE_TIME,
            TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<Runnable>(1024));

    public static void execute(Runnable runnable) {
        taskExecutor.execute(runnable);
    }
}
