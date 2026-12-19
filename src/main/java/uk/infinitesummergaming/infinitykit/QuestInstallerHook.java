package uk.infinitesummergaming.infinitykit;
import uk.infinitesummergaming.infinitykit.config.InfinityKitConfig;

import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

/**
 * Minecraft glue for QuestInstaller.
 *
 * Timing: runs on FMLCommonSetupEvent. That is after mod construction and
 * after COMMON configs are loaded (so the install_quests / update_quests
 * toggles read their real values), and long before FTB Quests reads
 * config/ftbquests/quests/ - FTB Quests loads quest definitions when a
 * server/world starts, not during mod loading. So an install or update
 * written here is what FTB Quests sees on that same launch, no restart
 * needed.
 *
 * Bundled files live in the jar under data/infinitykit/ftbquests/ and are
 * read as plain resources. There is no dependency on FTB Quests classes:
 * presence is checked by mod id only, so the mod loads fine without it.
 */
public final class QuestInstallerHook {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String RESOURCE_ROOT = "/data/infinitykit/ftbquests/";

   private QuestInstallerHook() {
   }

   public static void onCommonSetup(FMLCommonSetupEvent event) {
      try {
         boolean install = configOrDefault(() -> InfinityKitConfig.INSTALL_QUESTS.get());
         boolean update = configOrDefault(() -> InfinityKitConfig.UPDATE_QUESTS.get());
         boolean ftbPresent = ModList.get() != null && ModList.get().isLoaded("ftbquests");
         if (!install || !ftbPresent) {
            // Still run through the installer so the log line explains itself.
            QuestInstaller.Outcome outcome = QuestInstaller.run(
               FMLPaths.CONFIGDIR.get(), ftbPresent, install, update, 0, Map.of(), Instant.now());
            LOGGER.info("Infinity Kit quests: {}", outcome.message());
            return;
         }

         int bundledVersion = readBundledVersion();
         Map<String, byte[]> files = new LinkedHashMap<>();
         for (String rel : QuestInstaller.FILES) {
            files.put(rel, readResource(rel));
         }
         QuestInstaller.Outcome outcome = QuestInstaller.run(
            FMLPaths.CONFIGDIR.get(), true, true, update, bundledVersion, files, Instant.now());
         if (outcome.result() == QuestInstaller.Result.FAILED) {
            LOGGER.warn("Infinity Kit quests: {}", outcome.message());
         } else {
            LOGGER.info("Infinity Kit quests: {}", outcome.message());
         }
      } catch (Exception e) {
         // A quest chapter problem must never stop the game loading.
         LOGGER.warn("Infinity Kit quests: install/update skipped, quest book left as found", e);
      }
   }

   private interface BooleanSupplier {
      boolean get();
   }

   private static boolean configOrDefault(BooleanSupplier supplier) {
      try {
         return supplier.get();
      } catch (RuntimeException e) {
         return true;
      }
   }

   private static int readBundledVersion() throws Exception {
      String text = new String(readResource("quest_version.txt"), StandardCharsets.UTF_8).trim();
      return Integer.parseInt(text.split("\\s+")[0]);
   }

   private static byte[] readResource(String rel) throws Exception {
      try (InputStream in = QuestInstallerHook.class.getResourceAsStream(RESOURCE_ROOT + rel)) {
         if (in == null) {
            throw new IllegalStateException("bundled quest resource missing: " + RESOURCE_ROOT + rel);
         }
         return in.readAllBytes();
      }
   }
}
