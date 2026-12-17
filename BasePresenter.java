package com.attendrix.app.core;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public abstract class BasePresenter<V> {
    private V view;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private volatile boolean detached;

    public void attach(V view) {
        this.view = view;
        this.detached = false;
    }

    public void detach() {
        detached = true;
        view = null;
        io.shutdown();
    }

    protected boolean attached() {
        return !detached && view != null;
    }

    protected V view() {
        return view;
    }

    protected void io(Runnable work) {
        if (io.isShutdown()) {
            return;
        }
        io.execute(work);
    }

    protected void ui(Runnable work) {
        main.post(() -> {
            if (attached()) {
                work.run();
            }
        });
    }
}
