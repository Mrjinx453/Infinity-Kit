package uk.infinitesummergaming.infinitykit.items;
import uk.infinitesummergaming.infinitykit.config.InfinityKitConfig;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

/**
 * Infinity Hoe-Can (0.5.6): one item, no tiers. Hoe blade on the back of
 * a watering can. Sneak + right-click air toggles HOE / WATER mode.
 * Numpad 6 (rebindable) cycles area 1x1 / 3x3 / 5x5 / 7x7 / 9x9 while held.
 * Holds 8 buckets (8000 mB). Water mode: right-click water to refill,
 * right-click crops/farmland to water the area (growth help + spout particles).
 * Hoe mode: right-click dirt/grass to till the area.
 */
public final class HoeCanItem extends Item {
   public static final int CAPACITY_MB = 8000;
   public static final int[] AREAS = {1, 3, 5, 7, 9};

   public HoeCanItem(Item.Properties properties) {
      super(properties);
   }

   public static int water(ItemStack stack) {
      return Math.max(0, Math.min(CAPACITY_MB,
         stack.getOrDefault(InfinityKit.HOE_CAN_WATER.get(), 0)));
   }

   public static int area(ItemStack stack) {
      int area = stack.getOrDefault(InfinityKit.HOE_CAN_AREA.get(), 3);
      for (int allowed : AREAS) {
         if (allowed == area) {
            return area;
         }
      }
      return 3;
   }

   public static boolean waterMode(ItemStack stack) {
      return stack.getOrDefault(InfinityKit.HOE_CAN_WATER_MODE.get(), true);
   }

   /** Server side of the area keybind. */
   public static void cycleArea(ServerPlayer player) {
      ItemStack stack = player.getMainHandItem();
      if (!(stack.getItem() instanceof HoeCanItem)) {
         return;
      }
      int current = area(stack);
      int next = AREAS[0];
      for (int i = 0; i < AREAS.length; i++) {
         if (AREAS[i] == current) {
            next = AREAS[(i + 1) % AREAS.length];
            break;
         }
      }
      stack.set(InfinityKit.HOE_CAN_AREA.get(), next);
      player.sendSystemMessage(
         Component.translatable("infinitykit.hoe_can.area", next, next), true);
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (player.isShiftKeyDown()) {
         if (!level.isClientSide()) {
            boolean water = !waterMode(stack);
            stack.set(InfinityKit.HOE_CAN_WATER_MODE.get(), water);
            overlay(player, Component.translatable(
               water ? "infinitykit.hoe_can.mode_water" : "infinitykit.hoe_can.mode_hoe"));
         }
         return InteractionResult.SUCCESS;
      }
      return InteractionResult.PASS;
   }

   @Override
   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      Player player = context.getPlayer();
      ItemStack stack = context.getItemInHand();
      BlockPos pos = context.getClickedPos();
      if (player == null) {
         return InteractionResult.PASS;
      }
      // Refill from any water source/flowing water clicked.
      if (level.getFluidState(pos).getType() == Fluids.WATER
            || level.getFluidState(pos).getType() == Fluids.FLOWING_WATER) {
         if (!level.isClientSide() && level instanceof ServerLevel server) {
            stack.set(InfinityKit.HOE_CAN_WATER.get(), CAPACITY_MB);
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.7F, 1.0F);
            server.sendParticles(ParticleTypes.SPLASH,
               pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5,
               12, 0.3, 0.2, 0.3, 0.05);
            overlay(player, Component.translatable("infinitykit.hoe_can.full"));
         }
         return InteractionResult.SUCCESS;
      }
      if (level.isClientSide()) {
         return InteractionResult.SUCCESS;
      }
      if (!(level instanceof ServerLevel server)) {
         return InteractionResult.PASS;
      }
      int area = area(stack);
      int radius = area / 2;
      if (waterMode(stack)) {
         return waterArea(server, player, stack, pos, area, radius);
      }
      return tillArea(server, player, context, stack, pos, radius);
   }

   private InteractionResult waterArea(ServerLevel level, Player player, ItemStack stack,
         BlockPos centre, int area, int radius) {
      int cost = waterCost(area);
      int stored = water(stack);
      if (stored < cost && !player.isCreative()) {
         overlay(player, Component.translatable("infinitykit.hoe_can.empty"));
         return InteractionResult.SUCCESS;
      }
      double chance = growthChance();
      int helped = 0;
      for (int dx = -radius; dx <= radius; dx++) {
         for (int dz = -radius; dz <= radius; dz++) {
            BlockPos target = centre.offset(dx, 0, dz);
            // Clicked block may be farmland (crop above) or the crop itself.
            for (BlockPos cropPos : new BlockPos[]{target, target.above()}) {
               BlockState state = level.getBlockState(cropPos);
               if (state.isRandomlyTicking() && !state.is(Blocks.FARMLAND)
                     && level.getRandom().nextDouble() < chance) {
                  state.randomTick(level, cropPos, level.getRandom());
                  helped++;
                  level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                     cropPos.getX() + 0.5, cropPos.getY() + 0.6, cropPos.getZ() + 0.5,
                     2, 0.25, 0.2, 0.25, 0.0);
                  break;
               }
            }
            // Hydrate farmland in the area.
            BlockState ground = level.getBlockState(target);
            if (ground.is(Blocks.FARMLAND)) {
               level.setBlock(target,
                  ground.setValue(net.minecraft.world.level.block.FarmlandBlock.MOISTURE, 7), 2);
            }
         }
      }
      if (!player.isCreative()) {
         stack.set(InfinityKit.HOE_CAN_WATER.get(), stored - cost);
      }
      // Spout particles: stream from just in front of the player's hand
      // toward the centre of the watered area.
      Vec3 look = player.getLookAngle();
      Vec3 spout = player.getEyePosition().add(look.scale(0.7)).add(0, -0.35, 0);
      Vec3 end = Vec3.atCenterOf(centre).add(0, 0.4, 0);
      for (int i = 0; i <= 10; i++) {
         Vec3 point = spout.lerp(end, i / 10.0);
         level.sendParticles(ParticleTypes.FALLING_WATER,
            point.x, point.y, point.z, 2, 0.08, 0.05, 0.08, 0.0);
      }
      level.sendParticles(ParticleTypes.SPLASH,
         centre.getX() + 0.5, centre.getY() + 0.6, centre.getZ() + 0.5,
         Math.min(40, area * 3), radius * 0.6, 0.15, radius * 0.6, 0.03);
      level.playSound(null, centre, SoundEvents.WATER_AMBIENT, SoundSource.PLAYERS, 0.35F, 1.3F);
      if (helped > 0) {
         overlay(player, Component.translatable(
            "infinitykit.hoe_can.watered", helped, water(stack) / 1000.0));
      }
      return InteractionResult.SUCCESS;
   }

   private InteractionResult tillArea(ServerLevel level, Player player, UseOnContext context,
         ItemStack stack, BlockPos centre, int radius) {
      int tilled = 0;
      for (int dx = -radius; dx <= radius; dx++) {
         for (int dz = -radius; dz <= radius; dz++) {
            BlockPos target = centre.offset(dx, 0, dz);
            BlockState state = level.getBlockState(target);
            boolean tillable = state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT)
               || state.is(Blocks.DIRT_PATH);
            if (tillable && level.getBlockState(target.above()).isAir()) {
               level.setBlock(target, Blocks.FARMLAND.defaultBlockState(), 11);
               tilled++;
            } else if (state.is(Blocks.COARSE_DIRT)) {
               level.setBlock(target, Blocks.DIRT.defaultBlockState(), 11);
               tilled++;
            }
         }
      }
      if (tilled == 0) {
         return InteractionResult.PASS;
      }
      level.playSound(null, centre, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
      if (!player.isCreative()) {
         stack.hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
      }
      return InteractionResult.SUCCESS;
   }

   static void overlay(Player player, Component message) {
      if (player instanceof ServerPlayer serverPlayer) {
         serverPlayer.sendSystemMessage(message, true);
      }
   }

   static int waterCost(int area) {
      try {
         int perBlock = InfinityKitConfig.HOE_CAN_WATER_PER_BLOCK.get();
         return Math.max(1, area * area * perBlock);
      } catch (RuntimeException e) {
         return area * area * 2;
      }
   }

   static double growthChance() {
      try {
         return InfinityKitConfig.HOE_CAN_GROWTH_CHANCE.get();
      } catch (RuntimeException e) {
         return 0.25;
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
         Consumer<Component> tooltip, TooltipFlag flag) {
      tooltip.accept(Component.translatable("item.infinitykit.infinity_hoe_can.use"));
      tooltip.accept(Component.translatable("item.infinitykit.infinity_hoe_can.state",
         waterMode(stack) ? "WATER" : "HOE", area(stack), area(stack),
         water(stack) / 1000.0));
      tooltip.accept(Component.translatable("item.infinitykit.infinity_hoe_can.keys"));
   }
}
