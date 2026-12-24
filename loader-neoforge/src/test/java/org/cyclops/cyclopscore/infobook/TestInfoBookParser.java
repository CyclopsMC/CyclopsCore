package org.cyclops.cyclopscore.infobook;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * @author rubensworks
 */
public class TestInfoBookParser {

    @BeforeAll
    public static void init() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    public void testRegisterAppendixFactoryConcurrently() throws Exception {
        // Mods register factories from parallel setup threads
        int threads = 8;
        int perThread = 5000;
        CountDownLatch start = new CountDownLatch(1);
        List<Thread> workers = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            int threadId = t;
            Thread worker = new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                for (int i = 0; i < perThread; i++) {
                    InfoBookParser.registerAppendixFactory("test:concurrent_" + threadId + "_" + i, (infoBook, node) -> null);
                }
            });
            worker.start();
            workers.add(worker);
        }
        start.countDown();
        for (Thread worker : workers) {
            worker.join();
        }

        for (int t = 0; t < threads; t++) {
            for (int i = 0; i < perThread; i++) {
                String type = "test:concurrent_" + t + "_" + i;
                try {
                    InfoBookParser.createAppendix(null, type, (Element) null);
                } catch (InfoBookParser.InfoBookException e) {
                    fail("Lost appendix factory " + type);
                }
            }
        }
    }

}
