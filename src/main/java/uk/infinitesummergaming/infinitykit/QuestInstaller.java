package uk.infinitesummergaming.infinitykit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Installs / updates the Infinity Kit FTB Quests chapter.
 *
 * Pure file logic, no Minecraft types, so it can be headless-tested
 * against temp folders. The Minecraft glue lives in QuestInstallerHook.
 *
 * Rules (Dark's ask, 0.4.8-beta):
 * - Only ever touches our own three files under config/ftbquests/quests/:
 *   chapters/infinity_kit.json5,
 *   lang/en_us/chapters/infinity_kit.json5,
 *   reward_tables/infinity_kit.json5
 *   plus our version marker infinitykit_quest_version.txt in the same folder.
 *   Every other chapter, lang file and reward table is left exactly as found.
 * - Fresh install: chapter files missing -> write them, write marker.
 * - Update: marker older than the bundled quest version (or marker missing
 *   while chapter files already exist, e.g. a hand-copied older chapter)
 *   -> back the existing files up into a timestamped folder first, then
 *   overwrite only our three files and bump the marker. If the backup
 *   fails, nothing is overwritten.
 * - Marker current or newer: do nothing. Deleting the chapter after install
 *   stays deleted; edits to a current chapter are never overwritten.
 * - install_quests off, or FTB Quests absent: do nothing at all.
 * - update_quests off: fresh install still happens, updates do not, and the
 *   marker is left old so turning updates back on later still updates.
 * - Never throws: any failure is reported in the outcome and logged by the
 *   caller. A quest problem must never stop the game loading.
 */
public final class QuestInstaller {
   public static final String CHAPTER = "chapters/infinity_kit.json5";
   public static final String LANG = "lang/en_us/chapters/infinity_kit.json5";
   public static final String REWARD_TABLE = "reward_tables/infinity_kit.json5";
   public static final List<String> FILES = List.of(CHAPTER, LANG, REWARD_TABLE);
   public static final String MARKER = "infinitykit_quest_version.txt";

   private static final DateTimeFormatter STAMP =
      DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").withZone(ZoneOffset.UTC);

   public enum Result {
      DISABLED, NO_FTBQUESTS, INSTALLED, UPDATED, UP_TO_DATE, UPDATE_DISABLED, FAILED
   }

   public record Outcome(Result result, String message, Path backupDir) {
   }

   private QuestInstaller() {
   }

   /**
    * @param configDir      the game config folder (FMLPaths.CONFIGDIR)
    * @param ftbPresent     whether the ftbquests mod is loaded
    * @param installEnabled config toggle install_quests
    * @param updateEnabled  config toggle update_quests
    * @param bundledVersion quest version bundled in this jar
    * @param bundledFiles   our three files, keyed by path relative to
    *                       config/ftbquests/quests/
    * @param now            clock, passed in so tests are deterministic
    */
   public static Outcome run(Path configDir, boolean ftbPresent, boolean installEnabled,
                             boolean updateEnabled, int bundledVersion,
                             Map<String, byte[]> bundledFiles, Instant now) {
      try {
         if (!installEnabled) {
            return new Outcome(Result.DISABLED, "install_quests is off, leaving quest book alone", null);
         }
         if (!ftbPresent) {
            return new Outcome(Result.NO_FTBQUESTS, "FTB Quests not installed, no chapter to install", null);
         }
         for (String rel : FILES) {
            if (!bundledFiles.containsKey(rel)) {
               return new Outcome(Result.FAILED, "bundled quest file missing from jar: " + rel, null);
            }
         }

         Path questsDir = configDir.resolve("ftbquests").resolve("quests");
         Path marker = questsDir.resolve(MARKER);
         int installedVersion = readMarker(marker);
         List<String> existing = new ArrayList<>();
         for (String rel : FILES) {
            if (Files.isRegularFile(questsDir.resolve(rel))) {
               existing.add(rel);
            }
         }

         if (installedVersion >= bundledVersion && installedVersion > 0) {
            return new Outcome(Result.UP_TO_DATE,
               "Infinity Kit quests already at version " + installedVersion, null);
         }

         boolean fresh = existing.isEmpty();
         if (!fresh && !updateEnabled) {
            return new Outcome(Result.UPDATE_DISABLED,
               "Infinity Kit quests version " + installedVersion + " found, bundled is "
                  + bundledVersion + " but update_quests is off, leaving files as they are", null);
         }

         Path backupDir = null;
         if (!fresh) {
            backupDir = backup(questsDir, existing, now);
         }
         for (String rel : FILES) {
            Path target = questsDir.resolve(rel);
            Files.createDirectories(target.getParent());
            Files.write(target, bundledFiles.get(rel));
         }
         Files.createDirectories(questsDir);
         Files.writeString(marker,
            bundledVersion + "\n"
               + "# Infinity Kit quest version installed by the mod. Do not edit.\n"
               + "# When the mod updates and this number is older than the bundled\n"
               + "# quests, the chapter is backed up then updated to match the mod.\n",
            StandardCharsets.UTF_8);

         if (fresh) {
            return new Outcome(Result.INSTALLED,
               "installed Infinity Kit quest chapter version " + bundledVersion, null);
         }
         return new Outcome(Result.UPDATED,
            "updated Infinity Kit quest chapter from version " + installedVersion
               + " to " + bundledVersion + ", old files backed up to " + backupDir,
            backupDir);
      } catch (Exception e) {
         return new Outcome(Result.FAILED,
            "quest install/update failed, quest book left as found: " + e, null);
      }
   }

   /** Marker holds the installed quest version as its first number. Missing/corrupt = 0. */
   static int readMarker(Path marker) {
      try {
         if (!Files.isRegularFile(marker)) {
            return 0;
         }
         String text = Files.readString(marker, StandardCharsets.UTF_8).trim();
         if (text.isEmpty()) {
            return 0;
         }
         return Integer.parseInt(text.split("\\s+")[0]);
      } catch (Exception e) {
         return 0;
      }
   }

   /** Copy existing files into quests/infinitykit-backup-<timestamp>/, keeping subpaths. */
   private static Path backup(Path questsDir, List<String> existing, Instant now) throws IOException {
      Path dir = questsDir.resolve("infinitykit-backup-" + STAMP.format(now));
      int suffix = 2;
      while (Files.exists(dir)) {
         dir = questsDir.resolve("infinitykit-backup-" + STAMP.format(now) + "-" + suffix++);
      }
      for (String rel : existing) {
         Path target = dir.resolve(rel);
         Files.createDirectories(target.getParent());
         Files.copy(questsDir.resolve(rel), target);
      }
      return dir;
   }
}
