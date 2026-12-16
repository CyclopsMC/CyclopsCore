package org.cyclops.cyclopscore.gametest;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Makes the game test server fail if a {@link GameTestHolder} class references a mod that is not a required dependency.
 * NeoForge loads all such classes in every dev environment, so they crash dev environments without that mod.
 * Such classes should instead be registered via {@link RegisterGameTestsEvent} from a mod compat initializer.
 * This only checks holders of CyclopsMC mods (in the org.cyclops package) whose game test namespace is explicitly enabled.
 * @author rubensworks
 */
public class GameTestHolderDependencyChecker {

    private static final Set<String> ALWAYS_ALLOWED_MODS = Set.of("minecraft", "neoforge");

    public static void onRegisterGameTests(RegisterGameTestsEvent event) {
        if (!GameTestHooks.isGametestServer()) {
            return;
        }
        List<String> violations = Lists.newArrayList();
        Function<String, Collection<String>> classOwners = getClassOwners();
        for (String modId : getEnabledNamespaces()) {
            if (ModList.get().isLoaded(modId)) {
                violations.addAll(findViolations(modId, getHolderReferences(modId), classOwners, getRequiredModsClosure(modId)));
            }
        }
        if (!violations.isEmpty()) {
            throw new IllegalStateException("Game test holders reference mods that are not required dependencies. "
                    + "NeoForge loads all @GameTestHolder classes in every dev environment, so these crash when those mods are absent. "
                    + "Register these classes via RegisterGameTestsEvent from a mod compat initializer instead:\n"
                    + String.join("\n", violations));
        }
    }

    protected static Set<String> getEnabledNamespaces() {
        String namespaces = System.getProperty("neoforge.enabledGameTestNamespaces", "");
        return Arrays.stream(namespaces.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(TreeSet::new));
    }

    protected static Set<String> getRequiredModsClosure(String modId) {
        Set<String> mods = collectRequiredMods(modId, id -> ModList.get().getModContainerById(id)
                .map(ModContainer::getModInfo)
                .map(GameTestHolderDependencyChecker::getRequiredDependencies)
                .orElse(List.of()));
        mods.addAll(ALWAYS_ALLOWED_MODS);
        return mods;
    }

    protected static List<String> getRequiredDependencies(IModInfo modInfo) {
        return modInfo.getDependencies().stream()
                .filter(dependency -> dependency.getType() == IModInfo.DependencyType.REQUIRED)
                .map(IModInfo.ModVersion::getModId)
                .toList();
    }

    protected static Map<String, Set<String>> getHolderReferences(String modId) {
        IModFileInfo modFileInfo = ModList.get().getModFileById(modId);
        Type holderType = Type.getType(GameTestHolder.class);
        Map<String, Set<String>> holderReferences = new TreeMap<>();
        for (ModFileScanData.AnnotationData annotation : modFileInfo.getFile().getScanResult().getAnnotations()) {
            String holder = annotation.clazz().getInternalName();
            if (annotation.annotationType().equals(holderType) && isCyclopsClass(holder)) {
                try {
                    byte[] bytes = Files.readAllBytes(modFileInfo.getFile().findResource(holder + ".class"));
                    holderReferences.put(holder, collectReferencedClasses(bytes));
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
        }
        return holderReferences;
    }

    protected static Function<String, Collection<String>> getClassOwners() {
        Map<String, Collection<String>> owners = Maps.newHashMap();
        for (ModFileScanData scanData : ModList.get().getAllScanData()) {
            List<String> modIds = scanData.getIModInfoData().stream()
                    .flatMap(modFileInfo -> modFileInfo.getMods().stream())
                    .map(IModInfo::getModId)
                    .toList();
            for (ModFileScanData.ClassData classData : scanData.getClasses()) {
                owners.put(classData.clazz().getInternalName(), modIds);
            }
        }
        return className -> owners.getOrDefault(className, List.of());
    }

    /**
     * @param internalName The internal name of a class.
     * @return If the class belongs to a CyclopsMC mod.
     */
    public static boolean isCyclopsClass(String internalName) {
        return internalName.startsWith("org/cyclops/");
    }

    /**
     * @param classBytes The bytes of a class file.
     * @return The internal names of all classes the given class references, including those only used in descriptors.
     */
    public static Set<String> collectReferencedClasses(byte[] classBytes) {
        Set<String> references = Sets.newHashSet();
        Remapper collector = new Remapper() {
            @Override
            public String map(String internalName) {
                references.add(internalName);
                return internalName;
            }
        };
        new ClassReader(classBytes).accept(new ClassRemapper(new ClassWriter(0), collector), 0);
        return references;
    }

    /**
     * @param modId A mod id.
     * @param requiredDependencies Maps a mod id to its required dependencies.
     * @return The given mod and all of its transitive required dependencies.
     */
    public static Set<String> collectRequiredMods(String modId, Function<String, Collection<String>> requiredDependencies) {
        Set<String> mods = Sets.newHashSet();
        Deque<String> queue = new ArrayDeque<>(List.of(modId));
        while (!queue.isEmpty()) {
            String id = queue.pop();
            if (mods.add(id)) {
                queue.addAll(requiredDependencies.apply(id));
            }
        }
        return mods;
    }

    /**
     * @param modId The mod that owns the given holders.
     * @param holderReferences Holder classes mapped to the classes they reference.
     * @param classOwners Maps a class to the ids of the mods in the mod file that contains it, or nothing if it is not in a mod file.
     * @param allowedMods Mods that holders may reference.
     * @return A description per holder and mod that it may not reference.
     */
    public static List<String> findViolations(String modId, Map<String, Set<String>> holderReferences,
                                              Function<String, Collection<String>> classOwners, Set<String> allowedMods) {
        List<String> violations = Lists.newArrayList();
        holderReferences.forEach((holder, references) -> {
            Map<String, String> exampleClassPerMod = new TreeMap<>();
            for (String reference : new TreeSet<>(references)) {
                Collection<String> owners = classOwners.apply(reference);
                if (!owners.isEmpty() && owners.stream().noneMatch(allowedMods::contains)) {
                    exampleClassPerMod.putIfAbsent(String.join("/", owners), reference);
                }
            }
            exampleClassPerMod.forEach((mods, exampleClass) -> violations.add(String.format(
                    "  %s references %s (e.g. %s), which is not a required dependency of %s",
                    holder.replace('/', '.'), mods, exampleClass.replace('/', '.'), modId)));
        });
        return violations;
    }

}
