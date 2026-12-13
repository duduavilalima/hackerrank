package com.example.threadspratica.basico;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
public class HelloWorldThreads extends Thread {
  
    @Override
    public void run() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
        System.out.println("Started thread: " + formatter.format(java.time.LocalDateTime.now()) + " - " + Thread.currentThread().getName());
        ThreadLocalRandom random = ThreadLocalRandom.current();
        try {
            Thread.sleep(random.nextInt(50000) + 1); // Simulate some work being done
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Restore the interrupt flag
            System.out.println("Thread interrupted: " + Thread.currentThread().getName());
            return;
        }
        System.out.println("Hello World from thread: " + formatter.format(java.time.LocalDateTime.now()) + " - " + Thread.currentThread().getName());
    }

    public static void main(String[] args) throws InterruptedException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
        int numberOfThreads = (int) (Math.random() * 10) + 1;
        System.out.println("Creating " + numberOfThreads + " threads.");

        // Keep a reference to each thread so we can join() it later
        List<HelloWorldThreads> threads = new ArrayList<>();
        for (int i = 0; i < numberOfThreads; i++) {
            HelloWorldThreads thread = new HelloWorldThreads();
            thread.start();
            threads.add(thread);
        }

        // join(): the main thread blocks until the given thread finishes
        for (HelloWorldThreads thread : threads) {
            System.out.println("main waiting for: " + thread.getName());
            thread.join();
            System.out.println("main joined: " + formatter.format(LocalDateTime.now()) + " - " + thread.getName());
        }

        System.out.println("All threads finished. main ends: " + formatter.format(LocalDateTime.now()));
    }
}
