/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.core;

import jakarta.inject.Singleton;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;

@Singleton
public class ThreadPoolToolImpl implements ThreadPoolTool {
    private static final int CORE_POOL_SIZE = 3;

    private final ScheduledExecutorService threadPool = Executors.newScheduledThreadPool(CORE_POOL_SIZE, daemonThreadFactory());

    @Override
    public ScheduledExecutorService guiThreadPool() {
        return threadPool;
    }

    private static ThreadFactory daemonThreadFactory() {
        return Thread.ofPlatform()
            .daemon()
            .name("gui-background-worker-", 1)
            .factory();
    }

    @Override
    public void forceShutdown() {
        threadPool.shutdownNow();
    }
}
