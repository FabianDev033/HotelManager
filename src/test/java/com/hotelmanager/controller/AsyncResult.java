package com.hotelmanager.controller;

import org.junit.jupiter.api.Assertions;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/** Small helper for waiting on the SwingWorker callbacks used by controllers. */
final class AsyncResult<T> {
    private final CountDownLatch completed = new CountDownLatch(1);
    private final AtomicReference<T> value = new AtomicReference<>();
    private final AtomicReference<String> error = new AtomicReference<>();

    Consumer<T> success() {
        return result -> {
            value.set(result);
            completed.countDown();
        };
    }

    Consumer<String> failure() {
        return message -> {
            error.set(message);
            completed.countDown();
        };
    }

    T awaitValue() throws InterruptedException {
        Assertions.assertTrue(completed.await(5, TimeUnit.SECONDS), "El callback no terminó");
        Assertions.assertNull(error.get(), "Error inesperado: " + error.get());
        return value.get();
    }

    String awaitError() throws InterruptedException {
        Assertions.assertTrue(completed.await(5, TimeUnit.SECONDS), "El callback no terminó");
        Assertions.assertNotNull(error.get(), "Se esperaba un error");
        return error.get();
    }
}
