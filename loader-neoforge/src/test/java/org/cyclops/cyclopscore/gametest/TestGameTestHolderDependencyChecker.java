package org.cyclops.cyclopscore.gametest;

import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.BitSet;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.zip.CRC32;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * @author rubensworks
 */
public class TestGameTestHolderDependencyChecker {

    @Test
    public void testCollectReferencedClasses() throws IOException {
        byte[] bytes;
        try (InputStream is = Sample.class.getResourceAsStream("TestGameTestHolderDependencyChecker$Sample.class")) {
            bytes = is.readAllBytes();
        }
        assertThat(GameTestHolderDependencyChecker.collectReferencedClasses(bytes), hasItems(
                "java/util/concurrent/atomic/AtomicLong", // Field type
                "java/util/BitSet", // Parameter type
                "java/util/zip/CRC32", // Only used in a method body
                "java/util/UUID" // Only used in a lambda
        ));
    }

    @Test
    public void testIsCyclopsClass() {
        assertThat(GameTestHolderDependencyChecker.isCyclopsClass("org/cyclops/integratedterminals/gametest/GameTestsX"), is(true));
        assertThat(GameTestHolderDependencyChecker.isCyclopsClass("com/example/addon/gametest/GameTestsX"), is(false));
        assertThat(GameTestHolderDependencyChecker.isCyclopsClass("org/cyclopsaddon/gametest/GameTestsX"), is(false));
    }

    @Test
    public void testCollectRequiredMods() {
        Map<String, Collection<String>> dependencies = Map.of(
                "a", List.of("b"),
                "b", List.of("c", "a"),
                "c", List.of(),
                "d", List.of("a")
        );
        assertThat(GameTestHolderDependencyChecker.collectRequiredMods("a", dependencies::get), is(Set.of("a", "b", "c")));
        assertThat(GameTestHolderDependencyChecker.collectRequiredMods("c", dependencies::get), is(Set.of("c")));
    }

    @Test
    public void testFindViolations() {
        Map<String, Set<String>> holderReferences = Map.of(
                "mod/HolderA", Set.of("mod/Own", "dep/X", "optional/Y", "optional/Z", "lib/L"),
                "mod/HolderB", Set.of("mod/Own", "dep/X")
        );
        Map<String, Collection<String>> owners = Map.of(
                "mod/Own", List.of("mod"),
                "dep/X", List.of("dep"),
                "optional/Y", List.of("optional"),
                "optional/Z", List.of("optional")
        );
        List<String> violations = GameTestHolderDependencyChecker.findViolations("mod", holderReferences,
                c -> owners.getOrDefault(c, List.of()), Set.of("mod", "dep"));
        assertThat(violations, is(List.of(
                "  mod.HolderA references optional (e.g. optional.Y), which is not a required dependency of mod"
        )));
    }

    public static class Sample {
        public AtomicLong field;

        public void method(BitSet bitSet) {
            new CRC32().update(1);
            Supplier<Object> supplier = () -> UUID.randomUUID();
        }
    }

}
