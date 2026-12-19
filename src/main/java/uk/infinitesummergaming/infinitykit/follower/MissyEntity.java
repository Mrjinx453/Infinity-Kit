package uk.infinitesummergaming.infinitykit.follower;
import uk.infinitesummergaming.infinitykit.config.InfinityKitConfig;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

/**
 * Missy, in game at last: follower, walking quest book and general guide.
 * No AI smarts, just pre-programmed replies (see MissyLines). Right-click
 * to chat and get the next quest step, sneak + right-click to sit/stay.
 */
public final class MissyEntity extends TamableAnimal {
   private static final Logger LOGGER = LogUtils.getLogger();
   private int chatIndex;
   private int barkCooldown;
   private int bubbleTicks;

   public MissyEntity(EntityType<? extends TamableAnimal> type, Level level) {
      super(type, level);
      this.setCustomName(Component.literal("Missy"));
      this.setCustomNameVisible(true);
      this.setPersistenceRequired();
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, configuredMaxHealth())
         .add(Attributes.MOVEMENT_SPEED, 0.35)
         .add(Attributes.FOLLOW_RANGE, 48.0);
   }

   static double configuredMaxHealth() {
      try {
         return InfinityKitConfig.MISSY_MAX_HEALTH.get();
      } catch (RuntimeException ignored) {
         return 150.0;
      }
   }

   static boolean debugLog() {
      try {
         return InfinityKitConfig.DEBUG_LOG.get();
      } catch (RuntimeException ignored) {
         return false;
      }
   }

   /** Keep max health in step with config, live. Health percentage is kept. */
   public void syncMaxHealth() {
      double wanted = configuredMaxHealth();
      var attr = this.getAttribute(Attributes.MAX_HEALTH);
      if (attr == null || Math.abs(attr.getBaseValue() - wanted) < 0.001) {
         return;
      }
      float fraction = this.getMaxHealth() > 0 ? this.getHealth() / this.getMaxHealth() : 1.0F;
      attr.setBaseValue(wanted);
      this.setHealth(Math.max(1.0F, (float) wanted * fraction));
      if (debugLog()) {
         LOGGER.info("[InfinityKit debug] Missy max health set to {} (health now {})", wanted, this.getHealth());
      }
   }

   @Override
   protected void registerGoals() {
      double followStart = 3.0;
      double followStop = 1.5;
      try {
         followStart = Math.max(2.0, InfinityKitConfig.MISSY_FOLLOW_DISTANCE.get());
         followStop = Math.max(1.0, followStart - 1.5);
      } catch (RuntimeException ignored) {
         // Config not loaded yet during early registration; defaults above.
      }
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
      this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.15, (float) followStart, (float) followStop));
      this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7));
      this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
   }

   @Override
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
         EntitySpawnReason reason, @Nullable SpawnGroupData groupData) {
      SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, groupData);
      if (reason == EntitySpawnReason.SPAWN_ITEM_USE && level instanceof ServerLevel serverLevel) {
         Player nearest = serverLevel.getNearestPlayer(this, 10.0);
         if (nearest != null) {
            this.tame(nearest);
            if (nearest instanceof ServerPlayer serverPlayer) {
               this.speak(serverPlayer, "greet_1");
            }
         }
      }
      return data;
   }

   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (this.level().isClientSide()) {
         return InteractionResult.SUCCESS;
      }
      if (!(player instanceof ServerPlayer serverPlayer)) {
         return InteractionResult.PASS;
      }
      if (!this.isTame()) {
         this.tame(player);
         this.speak(serverPlayer, "greet_1");
         return InteractionResult.SUCCESS;
      }
      // Log gift: hand Missy a log, she returns 4 oak planks.
      net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
      if (!held.isEmpty() && held.is(net.minecraft.tags.ItemTags.LOGS)) {
         if (!player.getAbilities().instabuild) {
            held.shrink(1);
         }
         net.minecraft.world.item.ItemStack planks = new net.minecraft.world.item.ItemStack(
            net.minecraft.world.item.Items.OAK_PLANKS, 4);
         if (!player.getInventory().add(planks)) {
            player.drop(planks, false);
         }
         this.speak(serverPlayer, "log_gift");
         this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.6F, 1.4F);
         return InteractionResult.SUCCESS;
      }
      if (player.isSecondaryUseActive()) {
         boolean sit = !this.isOrderedToSit();
         this.setOrderedToSit(sit);
         this.setInSittingPose(sit);
         this.navigation.stop();
         this.speak(serverPlayer, sit ? "sit" : "follow");
         return InteractionResult.SUCCESS;
      }
      // Chat: greeting, next quest step, then rotating tips.
      int step = this.chatIndex++ % 4;
      String key = switch (step) {
         case 0 -> MissyLines.GREETINGS.get(this.random.nextInt(MissyLines.GREETINGS.size()));
         case 1, 2 -> MissyLines.nextStepKey(serverPlayer);
         default -> MissyLines.TIPS.get(this.random.nextInt(MissyLines.TIPS.size()));
      };
      if (this.random.nextInt(50) == 0) {
         key = MissyLines.RARE_LINE;
      }
      this.speak(serverPlayer, key);
      this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.6F, 1.2F);
      return InteractionResult.SUCCESS;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide() || !this.isTame()) {
         return;
      }
      if (this.bubbleTicks > 0 && --this.bubbleTicks == 0) {
         this.setCustomName(Component.literal("Missy"));
         this.setCustomNameVisible(true);
      }
      if (this.tickCount % 20 == 0) {
         this.syncMaxHealth();
         if (this.removeIfDuplicate()) {
            return;
         }
      }
      if (this.tickCount % 10 == 0) {
         this.catchUpTeleport();
      }
      int chattiness = 1;
      try {
         chattiness = InfinityKitConfig.MISSY_CHATTINESS.get();
      } catch (RuntimeException ignored) {
      }
      if (chattiness <= 0) {
         return;
      }
      if (this.barkCooldown > 0) {
         this.barkCooldown--;
         return;
      }
      // Idle barks: rarer when chattiness is low. 1 = about every 4 min,
      // 2 = every 2 min, 3 = every minute, checked once a second.
      if (this.tickCount % 20 == 0 && this.random.nextInt(240 / chattiness) == 0) {
         if (this.getOwner() instanceof ServerPlayer owner
               && owner.distanceToSqr(this) < 256.0) {
            String key = this.random.nextInt(50) == 0
               ? MissyLines.RARE_LINE
               : MissyLines.IDLE_BARKS.get(this.random.nextInt(MissyLines.IDLE_BARKS.size()));
            this.speak(owner, key);
            this.barkCooldown = 20 * 30;
         }
      }
   }

   /**
    * Say a line to one player only (never server chat), plus a chat
    * bubble above her head for about 10 seconds if enabled in config.
    * Bubble uses the nameplate, then restores "Missy".
    */
   private void speak(ServerPlayer player, String key) {
      player.sendSystemMessage(MissyLines.say(key));
      boolean bubbles = true;
      try {
         bubbles = InfinityKitConfig.MISSY_CHAT_BUBBLES.get();
      } catch (RuntimeException ignored) {
      }
      if (bubbles) {
         this.setCustomName(MissyLines.bubble(key));
         this.setCustomNameVisible(true);
         this.bubbleTicks = 200;
      }
   }

   /**
    * Own catch-up teleport, checked twice a second: however the owner
    * travelled (walking, flying, /tp, Waystones, portals, dimension
    * change), if she is too far away and not sitting, she comes to them.
    * Vanilla pet teleport alone missed Waystones/command teleports in
    * Dark's 0.5.0-beta test, so this does not rely on it.
    */
   private void catchUpTeleport() {
      if (this.isOrderedToSit() || !(this.getOwner() instanceof ServerPlayer owner)) {
         return;
      }
      // Boat/passenger guard (0.5.3-beta): never teleport while either of
      // us is riding something. Catch-up during a boat ride duplicated
      // her in Dark's 0.5.2-beta test.
      if (this.isPassenger() || owner.isPassenger()) {
         return;
      }
      double maxDist = 32.0;
      try {
         maxDist = InfinityKitConfig.MISSY_TELEPORT_DISTANCE.get();
      } catch (RuntimeException ignored) {
      }
      boolean otherLevel = owner.level() != this.level();
      if (!otherLevel && owner.distanceToSqr(this) <= maxDist * maxDist) {
         return;
      }
      ServerLevel target = owner.level();
      double x = owner.getX() + 1.5;
      double y = owner.getY();
      double z = owner.getZ() + 1.5;
      this.navigation.stop();
      if (otherLevel) {
         this.teleportTo(target, x, y, z, java.util.Set.of(), owner.getYRot(), 0.0F, true);
      } else {
         this.teleportTo(x, y, z);
      }
      this.setDeltaMovement(0.0, 0.0, 0.0);
      if (debugLog()) {
         LOGGER.info("[InfinityKit debug] Missy catch-up teleport to owner {} at {}, {}, {}",
            owner.getGameProfile().name(), (int) x, (int) y, (int) z);
      }
   }

   /**
    * One Missy per owner, full stop. If copies exist (boat/death
    * duplication in 0.5.2-beta), the copy with the smallest UUID stays
    * and every other copy removes itself. Checked once a second.
    * Returns true if this copy removed itself.
    */
   private boolean removeIfDuplicate() {
      if (!(this.getOwner() instanceof ServerPlayer owner) || this.level().getServer() == null) {
         return false;
      }
      java.util.UUID keep = this.getUUID();
      int copies = 0;
      for (ServerLevel level : this.level().getServer().getAllLevels()) {
         for (MissyEntity other : level.getEntities(
               net.minecraft.world.level.entity.EntityTypeTest.forClass(MissyEntity.class),
               m -> m.isOwnedBy(owner))) {
            copies++;
            if (other.getUUID().compareTo(keep) < 0) {
               keep = other.getUUID();
            }
         }
      }
      if (copies > 1 && !this.getUUID().equals(keep)) {
         if (debugLog()) {
            LOGGER.info("[InfinityKit debug] Removing duplicate Missy {} for owner {} ({} copies found)",
               this.getUUID(), owner.getGameProfile().name(), copies);
         }
         this.discard();
         return true;
      }
      return false;
   }

   @Override
   public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
      boolean invulnerable = false;
      try {
         invulnerable = InfinityKitConfig.MISSY_INVULNERABLE.get();
      } catch (RuntimeException ignored) {
      }
      if (invulnerable && !source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)
            && !source.is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD)) {
         return true;
      }
      return super.isInvulnerableTo(level, source);
   }

   @Override
   public void die(DamageSource source) {
      if (debugLog() && !this.level().isClientSide()) {
         LOGGER.info("[InfinityKit debug] Missy died ({}), owner {}",
            source.getMsgId(),
            this.getOwner() instanceof ServerPlayer o ? o.getGameProfile().name() : "none");
      }
      super.die(source);
   }

   @Override
   public boolean isFood(ItemStack stack) {
      return false;
   }

   @Nullable
   @Override
   public net.minecraft.world.entity.AgeableMob getBreedOffspring(ServerLevel level,
         net.minecraft.world.entity.AgeableMob partner) {
      return null;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.AMETHYST_BLOCK_CHIME;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.NOTE_BLOCK_BELL.value();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.AMETHYST_BLOCK_BREAK;
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }
}
