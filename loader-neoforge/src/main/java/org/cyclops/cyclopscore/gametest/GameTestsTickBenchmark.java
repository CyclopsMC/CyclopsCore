package org.cyclops.cyclopscore.gametest;

import com.google.common.collect.Lists;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.cyclops.cyclopscore.Reference;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * @author rubensworks
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public class GameTestsTickBenchmark {

    private static final long WORK_NANOS = 2_000_000L;
    private static final double WORK_MILLIS = WORK_NANOS / 1_000_000D;

    // A benchmark of another test in the same batch would abandon this one
    @GameTest(template = "empty", batch = "tick_benchmark")
    public void testTickBenchmark(GameTestHelper helper) {
        List<String> calls = Lists.newArrayList();
        AtomicBoolean postTickWork = new AtomicBoolean();
        Consumer<ServerTickEvent.Post> postTickListener = event -> {
            if (postTickWork.get()) {
                work();
            }
        };
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, postTickListener);
        TickBenchmark benchmark = TickBenchmark.start(List.of(
                TickBenchmark.Phase.unmeasured(2),
                new TickBenchmark.Phase(3, true, () -> calls.add("start"), tick -> {
                    calls.add("tick" + tick);
                    work();
                }, () -> calls.add("end")),
                new TickBenchmark.Phase(3, true, () -> postTickWork.set(true), tick -> {}, () -> postTickWork.set(false))
        ));

        helper.succeedWhen(() -> {
            helper.assertTrue(benchmark.isDone(), "The benchmark is not done");
            NeoForge.EVENT_BUS.unregister(postTickListener);
            helper.assertValueEqual(calls, List.of("start", "tick0", "tick1", "tick2", "end"), "phase calls");
            helper.assertValueEqual(benchmark.getRounds().size(), 2, "rounds");

            TickBenchmark.Round preTickWorkRound = benchmark.getRounds().get(0);
            helper.assertTrue(preTickWorkRound.serverTickTime() - preTickWorkRound.postTickTime() >= WORK_MILLIS,
                    "Work at the start of the tick was not measured outside of the post-tick time: " + preTickWorkRound);
            TickBenchmark.Round postTickWorkRound = benchmark.getRounds().get(1);
            helper.assertTrue(postTickWorkRound.postTickTime() >= WORK_MILLIS,
                    "Work in the post-tick event was not measured: " + postTickWorkRound);
            helper.assertTrue(postTickWorkRound.serverTickTime() >= postTickWorkRound.postTickTime(),
                    "The post-tick time exceeds the server tick time: " + postTickWorkRound);

            String results = benchmark.formatResults("test", 1);
            helper.assertTrue(results.matches("preset=test size=1 avgPostTickTime=\\S+ minPostTickTime=\\S+ maxPostTickTime=\\S+"
                    + " avgServerTickTime=\\S+ minServerTickTime=\\S+ maxServerTickTime=\\S+"
                    + " avgServerAllocation=\\d+ minServerAllocation=\\d+ maxServerAllocation=\\d+"), "Unexpected results: " + results);
        });
    }

    private static void work() {
        long end = System.nanoTime() + WORK_NANOS;
        while (System.nanoTime() < end) {
            Thread.onSpinWait();
        }
    }

}
