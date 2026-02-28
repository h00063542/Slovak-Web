package com.spionsvet.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 异步任务生命周期管理
 * 确保异步任务在应用关闭前完成
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Component
public class AsyncTaskLifecycle implements SmartLifecycle {

    private static final Logger logger = LoggerFactory.getLogger(AsyncTaskLifecycle.class);

    private final AtomicBoolean isRunning = new AtomicBoolean(false);
    private final AtomicBoolean asyncTaskInProgress = new AtomicBoolean(false);

    /**
     * 标记异步任务开始
     */
    public void markTaskStart() {
        asyncTaskInProgress.set(true);
        logger.info("异步任务已开始，禁止应用关闭");
    }

    /**
     * 标记异步任务结束
     */
    public void markTaskEnd() {
        asyncTaskInProgress.set(false);
        logger.info("异步任务已完成，允许应用关闭");
    }

    /**
     * 检查是否有异步任务正在进行
     */
    public boolean isTaskInProgress() {
        return asyncTaskInProgress.get();
    }

    @Override
    public void start() {
        isRunning.set(true);
        logger.info("异步任务生命周期管理器已启动");
    }

    @Override
    public void stop() {
        isRunning.set(false);
        logger.info("异步任务生命周期管理器已停止");
    }

    @Override
    public boolean isRunning() {
        return isRunning.get();
    }

    @Override
    public int getPhase() {
        // 确保在其他组件之前停止
        return Integer.MAX_VALUE;
    }

    @Override
    public void stop(Runnable callback) {
        logger.info("应用关闭中，检查异步任务状态...");

        // 如果有异步任务正在进行，等待完成
        if (asyncTaskInProgress.get()) {
            logger.warn("等待异步任务完成，当前状态: 进行中");
            int waitSeconds = 0;
            int maxWaitSeconds = 1800; // 最多等待30分钟

            try {
                while (asyncTaskInProgress.get() && waitSeconds < maxWaitSeconds) {
                    Thread.sleep(1000);
                    waitSeconds++;

                    if (waitSeconds % 60 == 0) {
                        logger.info("已等待 {} 分钟，异步任务仍在进行中...", waitSeconds / 60);
                    }
                }

                if (asyncTaskInProgress.get()) {
                    logger.error("等待超时，强制关闭应用");
                } else {
                    logger.info("异步任务已完成，可以安全关闭应用");
                }
            } catch (InterruptedException e) {
                logger.error("等待异步任务时被中断", e);
                Thread.currentThread().interrupt();
            }
        } else {
            logger.info("没有正在进行的异步任务，可以立即关闭应用");
        }

        isRunning.set(false);
        callback.run();
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }
}
