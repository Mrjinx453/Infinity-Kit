package uk.infinitesummergaming.infinitykit;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
public final class KitRepairRecipe extends CustomRecipe {
 public static final KitRepairRecipe INSTANCE=new KitRepairRecipe();
 public static final MapCodec<KitRepairRecipe> MAP_CODEC=MapCodec.unit(INSTANCE);
 public static final StreamCodec<RegistryFriendlyByteBuf,KitRepairRecipe> STREAM_CODEC=StreamCodec.unit(INSTANCE);
 public static final RecipeSerializer<KitRepairRecipe> SERIALIZER=new RecipeSerializer<>(MAP_CODEC,STREAM_CODEC);
 private static ItemStack[] pair(CraftingInput in){
  if(in.ingredientCount()!=2)return null; ItemStack a=null;
  for(int i=0;i<in.size();i++){ItemStack s=in.getItem(i); if(!s.isEmpty()){if(a!=null)return new ItemStack[]{a,s}; a=s;}}
  return null;
 }
 private static boolean materialFor(ItemStack kit,ItemStack mat){
  Item i=kit.getItem();
  if(i==Items.IRON_SWORD||i==Items.CHAINMAIL_HELMET||i==Items.CHAINMAIL_CHESTPLATE||i==Items.CHAINMAIL_LEGGINGS)return mat.is(Items.IRON_INGOT);
  if(i==Items.STONE_AXE||i==Items.STONE_SHOVEL||i==Items.STONE_PICKAXE)return mat.is(Items.COBBLESTONE);
  if(i==Items.CHAINMAIL_BOOTS)return mat.is(Items.IRON_INGOT);
  if(i==Items.SHIELD)return mat.is(ItemTags.PLANKS)||mat.is(ItemTags.LOGS);
  return false;
 }
 private static ItemStack kitItem(CraftingInput in){
  ItemStack[] p=pair(in); if(p==null)return null;
  for(int k=0;k<2;k++){ItemStack kit=p[k],mat=p[1-k];
   if(InfinityKit.isSoulbound(kit)&&kit.isDamageableItem()&&kit.getDamageValue()>0&&materialFor(kit,mat))return kit;}
  return null;
 }
 public boolean matches(CraftingInput in,Level level){return kitItem(in)!=null;}
 public ItemStack assemble(CraftingInput in){ItemStack kit=kitItem(in); if(kit==null)return ItemStack.EMPTY; ItemStack out=kit.copy(); out.setCount(1); out.setDamageValue(0); return out;}
 public RecipeSerializer<KitRepairRecipe> getSerializer(){return SERIALIZER;}
}
