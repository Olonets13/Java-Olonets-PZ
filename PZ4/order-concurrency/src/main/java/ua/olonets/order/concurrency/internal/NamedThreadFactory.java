package ua.olonets.order.concurrency.internal;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ВНУТРІШНІЙ клас модуля order.concurrency (пакет не експортується).
 * Дає потокам зрозумілі імена: worker-1, worker-2, ... — так у виводі видно, хто що обробив.
 */
public final class NamedThreadFactory implements ThreadFactory {

    private final String prefix;
    private final AtomicInteger counter = new AtomicInteger(1);

    public NamedThreadFactory(String prefix) {
        this.prefix = prefix;
    }

    @Override
    public Thread newThread(Runnable task) {
        Thread thread = new Thread(task, prefix + "-" + counter.getAndIncrement());
        thread.setDaemon(false);
        return thread;
    }
}
