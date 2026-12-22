package org.phobos.core.inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.component.type.ToolComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.equipment.ArmorMaterials;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.slot.Slot;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableInt;
import org.jetbrains.annotations.Nullable;
import org.phobos.module.combat.AutoArmorModule;
import org.phobos.module.combat.AutoArmorModule.ArmorPriority;
import org.phobos.core.block.BlockUtils;

public final class ItemUtils {
   public static boolean testItemSwitcher(ItemSwitcher itemSwitcher, ItemStack itemStack, Slot slot) {
      return itemSwitcher.resolveObject(slot2 -> !slot2.equals(slot) && testItemStack2(slot2.getStack(), itemStack) ? slot2 : null) != null;
   }

   public static boolean testItemStack(ItemStack itemStack, ItemStack itemStack2) {
      return EnchantmentUtils.resolveMap(itemStack).equals(EnchantmentUtils.resolveMap(itemStack2));
   }

   public static Item resolveToolItem(Item toolItem, Item toolItem2, ItemStack itemStack, ItemStack itemStack2) {
      float f = computeToolItem(toolItem, itemStack);
      float f2 = computeToolItem(toolItem2, itemStack2);
      if (f > f2) {
         return toolItem;
      } else if (f < f2) {
         return toolItem2;
      } else {
         return itemStack.getMaxDamage() >= itemStack2.getMaxDamage() ? toolItem : toolItem2;
      }
   }

   public static boolean testItemSwitcher2(ItemSwitcher itemSwitcher, ItemStack itemStack, Slot slot) {
      return itemSwitcher.resolveObject(
            slot2 -> !slot2.equals(slot) && testItemStack3(itemStack, slot2.getStack()) && testItemStack2(itemStack, slot2.getStack()) ? slot2 : null
         )
         != null;
   }

   public static boolean testItemSwitcher3(ItemSwitcher itemSwitcher, Slot slot, Supplier<Set<Item>> supplier) {
      Set<Item> set = supplier.get();
      ItemStack itemStack = slot.getStack();
      if (itemStack.isEmpty()) {
         return false;
      }

      Item item = itemStack.getItem();
      if (item == null) {
         return false;
      }

      if (item instanceof BlockItem && !set.contains(item)) {
         return !BlockUtils.testItem(item);
      }

      if (testItem(item)) {
         if (testItemSwitcher(itemSwitcher, itemStack, slot)) {
            return true;
         }

         if (testItemSwitcher5(itemSwitcher, item, itemStack)) {
            return true;
         }
      }

      return set.contains(item) ? false : testItemSwitcher5(itemSwitcher, item, itemStack);
   }

   public static boolean testItemStack2(ItemStack itemStack, ItemStack itemStack2) {
      return itemStack.getItem().equals(itemStack2.getItem()) && testItemStack5(itemStack, itemStack2);
   }

   public static boolean testItem(Item item) {
      return isTool(item) || isArmor(item.getDefaultStack()) || item instanceof BowItem || item instanceof FishingRodItem;
   }

   public static boolean testItemSwitcher4(ItemSwitcher itemSwitcher, Item item, ItemStack itemStack, Slot slot) {
      if (itemSwitcher != null && item != null && itemStack != null) {
         switch (item) {
            case Item swordItem when isSword(swordItem):
               float f = computeSwordItem(swordItem, itemStack);
               Slot slot2 = itemSwitcher.resolveObject(
                  slot2x -> !Objects.equals(slot2x, slot)
                        && isSword(slot2x.getStack().getItem())
                        && testToolItem(swordItem, slot2x.getStack().getItem())
                        && computeSwordItem(slot2x.getStack().getItem(), slot2x.getStack()) > f
                     ? slot2x
                     : null
               );
               return slot2 != null;
            case Item toolItem when isTool(toolItem):
               float f2 = computeToolItem(toolItem, itemStack);
               Slot slot3 = itemSwitcher.resolveObject(
                  slot2Arg -> !Objects.equals(slot2Arg, slot)
                        && isTool(slot2Arg.getStack().getItem())
                        && testToolItem(toolItem, slot2Arg.getStack().getItem())
                        && computeToolItem(slot2Arg.getStack().getItem(), slot2Arg.getStack()) > f2
                     ? slot2Arg
                     : null
               );
               return slot3 != null;
            case Item armorItem when isArmor(armorItem.getDefaultStack()):
               float f3 = ItemUtils.Armor.computeItemStack(itemStack);
               Slot slot4 = itemSwitcher.resolveObject(
                  slot2Arg -> !Objects.equals(slot2Arg, slot)
                        && isArmor(slot2Arg.getStack())
                        && Objects.equals(getEquipmentSlot(slot2Arg.getStack()), getEquipmentSlot(itemStack))
                        && computeItemStack3(slot2Arg.getStack()) > f3
                     ? slot2Arg
                     : null
               );
               return slot4 != null;
            case BowItem bowItem:
               float f4 = computeItemStack2(itemStack);
               Slot slot5 = itemSwitcher.resolveObject(
                  slot2Arg -> !Objects.equals(slot2Arg, slot) && slot2Arg.getStack().getItem() instanceof BowItem && computeItemStack2(slot2Arg.getStack()) > f4
                     ? slot2Arg
                     : null
               );
               return slot5 != null;
            case FishingRodItem fishingRodItem:
               float f5 = computeItemStack2(itemStack);
               Slot slot6 = itemSwitcher.resolveObject(
                  slot2Arg -> !Objects.equals(slot2Arg, slot) && slot2Arg.getStack().getItem() instanceof FishingRodItem && computeItemStack2(slot2Arg.getStack()) > f5
                     ? slot2Arg
                     : null
               );
               return slot6 != null;
            default:
               return false;
         }
      } else {
         return false;
      }
   }

   public static float computeItemStack(ItemStack itemStack, Item item) {
      return switch (item) {
         case Item swordItem when isSword(swordItem) -> computeSwordItem(swordItem, itemStack);
         case Item toolItem when isTool(toolItem) -> computeToolItem(toolItem, itemStack);
         case Item armorItem when isArmor(armorItem.getDefaultStack()) -> ItemUtils.Armor.computeItemStack(itemStack);
         case BowItem bowItem -> computeItemStack2(itemStack);
         case FishingRodItem fishingRodItem -> computeItemStack2(itemStack);
         default -> 0.0F;
      };
   }

   public static boolean testToolItem(Item toolItem, Item toolItem2) {
      return isSword(toolItem) && isSword(toolItem2)
         || isPickaxe(toolItem) && isPickaxe(toolItem2)
         || isAxe(toolItem) && isAxe(toolItem2)
         || isShovel(toolItem) && isShovel(toolItem2)
         || isHoe(toolItem) && isHoe(toolItem2);
   }

   public static boolean testItem2(Item item, Item item2) {
      return item.getClass() == item2.getClass();
   }

   public static float computeToolItem(Item toolItem, ItemStack itemStack) {
      float f = InventoryUtils.computeItemStack(itemStack);
      ToolComponent toolComponent = itemStack.get(DataComponentTypes.TOOL);
      float f2 = toolComponent == null
         ? 1.0F
         : toolComponent.rules()
            .stream()
            .map(ToolComponent.Rule::speed)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .max(Float::compare)
            .orElse(toolComponent.defaultMiningSpeed());
      float f3 = f / 100.0F;
      float f4 = f2 * f3;
      if (!EnchantmentUtils.testItemStack(itemStack, Enchantments.EFFICIENCY)) {
         return f4;
      }

      int i = EnchantmentUtils.computeItemStack3(itemStack, Enchantments.EFFICIENCY);
      return f4 * i;
   }

   public static boolean testList(List<Slot> list, Item item, ItemStack itemStack, Slot slot) {
      if (item != null && itemStack != null) {
         switch (item) {
            case Item swordItem when isSword(swordItem):
               float f = computeSwordItem(swordItem, itemStack);
               Slot slot2 = resolveSlot(
                  list,
                  slot2x -> !Objects.equals(slot2x, slot)
                        && isSword(slot2x.getStack().getItem())
                        && testToolItem(swordItem, slot2x.getStack().getItem())
                        && computeSwordItem(slot2x.getStack().getItem(), slot2x.getStack()) > f
                     ? slot2x
                     : null
               );
               return slot2 != null;
            case Item toolItem when isTool(toolItem):
               float f2 = computeToolItem(toolItem, itemStack);
               Slot slot3 = resolveSlot(
                  list,
                  slot2Arg -> !Objects.equals(slot2Arg, slot)
                        && isTool(slot2Arg.getStack().getItem())
                        && testToolItem(toolItem, slot2Arg.getStack().getItem())
                        && computeToolItem(slot2Arg.getStack().getItem(), slot2Arg.getStack()) > f2
                     ? slot2Arg
                     : null
               );
               return slot3 != null;
            case Item armorItem when isArmor(armorItem.getDefaultStack()):
               float f3 = ItemUtils.Armor.computeItemStack(itemStack);
               Slot slot4 = resolveSlot(
                  list,
                  slot2Arg -> !Objects.equals(slot2Arg, slot)
                        && isArmor(slot2Arg.getStack())
                        && Objects.equals(getEquipmentSlot(slot2Arg.getStack()), getEquipmentSlot(itemStack))
                        && ItemUtils.Armor.computeItemStack(slot2Arg.getStack()) > f3
                     ? slot2Arg
                     : null
               );
               return slot4 != null;
            case BowItem bowItem:
               float f4 = computeItemStack2(itemStack);
               Slot slot5 = resolveSlot(
                  list,
                  slot2Arg -> !Objects.equals(slot2Arg, slot) && slot2Arg.getStack().getItem() instanceof BowItem && computeItemStack2(slot2Arg.getStack()) > f4
                     ? slot2Arg
                     : null
               );
               return slot5 != null;
            case FishingRodItem fishingRodItem:
               float f5 = computeItemStack2(itemStack);
               Slot slot6 = resolveSlot(
                  list,
                  slot2Arg -> !Objects.equals(slot2Arg, slot) && slot2Arg.getStack().getItem() instanceof FishingRodItem && computeItemStack2(slot2Arg.getStack()) > f5
                     ? slot2Arg
                     : null
               );
               return slot6 != null;
            default:
               return false;
         }
      } else {
         return false;
      }
   }

   public static boolean testList2(List<Slot> list, ItemStack itemStack, Slot slot) {
      return resolveSlot(
            list, slot2 -> !slot2.equals(slot) && testItemStack3(itemStack, slot2.getStack()) && testItemStack2(itemStack, slot2.getStack()) ? slot2 : null
         )
         != null;
   }

   public static boolean testItemStack3(ItemStack itemStack, ItemStack itemStack2) {
      return !itemStack2.isOf(itemStack.getItem()) ? false : itemStack.getMaxCount() == 1 && itemStack2.getMaxCount() == 1;
   }

   public static ItemStack resolveItemStack(ItemStack itemStack, ItemStack itemStack2) {
      return computeItemStack2(itemStack) > computeItemStack2(itemStack2) ? itemStack : itemStack2;
   }

   public static boolean testItemSwitcher5(ItemSwitcher itemSwitcher, Item item, ItemStack itemStack) {
      if (itemSwitcher != null && item != null && itemStack != null) {
         switch (item) {
            case Item toolItem when isTool(toolItem):
               Slot slot = itemSwitcher.resolveObject(
                  slotx -> isTool(slotx.getStack().getItem())
                        && !Objects.equals(toolItem, slotx.getStack().getItem())
                        && testToolItem(toolItem, slotx.getStack().getItem())
                        && resolveToolItem(toolItem, slotx.getStack().getItem(), itemStack, slotx.getStack()) == slotx.getStack().getItem()
                     ? slotx
                     : null
               );
               return slot != null;
            case Item armorItem when isArmor(armorItem.getDefaultStack()):
               Slot slot2 = itemSwitcher.resolveObject(
                  slotArg -> isArmor(slotArg.getStack())
                        && !Objects.equals(armorItem, slotArg.getStack().getItem())
                        && Objects.equals(getEquipmentSlot(slotArg.getStack()), getEquipmentSlot(itemStack))
                        && resolveArmorItem(armorItem, slotArg.getStack().getItem(), itemStack, slotArg.getStack()) == slotArg.getStack().getItem()
                     ? slotArg
                     : null
               );
               return slot2 != null;
            case BowItem bowItem:
               Slot slot3 = itemSwitcher.resolveObject(
                  slotArg -> slotArg.getStack().getItem() instanceof BowItem bowItem2
                        && !Objects.equals(bowItem, bowItem2)
                        && resolveItemStack(itemStack, slotArg.getStack()) == slotArg.getStack()
                     ? slotArg
                     : null
               );
               return slot3 != null;
            case FishingRodItem fishingRodItem:
               Slot slot4 = itemSwitcher.resolveObject(
                  slotArg -> slotArg.getStack().getItem() instanceof FishingRodItem fishingRodItem2
                        && !Objects.equals(fishingRodItem, fishingRodItem2)
                        && resolveItemStack(itemStack, slotArg.getStack()) == slotArg.getStack()
                     ? slotArg
                     : null
               );
               return slot4 != null;
            default:
               return false;
         }
      } else {
         return false;
      }
   }

   public static int computeItemStack2(ItemStack itemStack) {
      MutableInt mutableInt = new MutableInt(0);

      for (int i : EnchantmentUtils.resolveMap(itemStack).values()) {
         mutableInt.add(i);
      }

      return mutableInt.getValue();
   }

   public static Item resolveSwordItem(Item swordItem, Item swordItem2, ItemStack itemStack, ItemStack itemStack2) {
      float f = computeSwordItem(swordItem, itemStack);
      float f2 = computeSwordItem(swordItem2, itemStack2);
      if (f > f2) {
         return swordItem;
      } else if (f < f2) {
         return swordItem2;
      } else {
         return itemStack.getMaxDamage() >= itemStack2.getMaxDamage() ? swordItem : swordItem2;
      }
   }

   public static float computeSwordItem(Item swordItem, ItemStack itemStack) {
      float f = InventoryUtils.computeItemStack(itemStack);
      float f2 = computeAttackDamage(itemStack);
      float f3 = f / 100.0F;
      float f4 = f2 * f3;
      if (!EnchantmentUtils.testItemStack(itemStack, Enchantments.SHARPNESS)) {
         return f4;
      }

      int i = EnchantmentUtils.computeItemStack3(itemStack, Enchantments.SHARPNESS);
      return f4 * i;
   }

   @Nullable
   public static Slot resolveSlot(List<Slot> list, Function<Slot, Slot> function) {
      for (Slot slot2 : list) {
         Slot slot = function.apply(slot2);
         if (slot != null) {
            return slot;
         }
      }

      return null;
   }

   public static int computeItemStack3(ItemStack itemStack) {
      return ItemUtils.Armor.computeItemStack(itemStack);
   }

   public static Item resolveArmorItem(Item armorItem, Item armorItem2, ItemStack itemStack, ItemStack itemStack2) {
      float f = computeItemStack3(itemStack);
      float f2 = computeItemStack3(itemStack2);
      if (f > f2) {
         return armorItem;
      } else if (f < f2) {
         return armorItem2;
      } else {
         return InventoryUtils.computeItemStack(itemStack) >= InventoryUtils.computeItemStack(itemStack2) ? armorItem : armorItem2;
      }
   }

   public ItemUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static boolean testItemStack4(ItemStack itemStack) {
      return EnchantmentUtils.resolveMap(itemStack).isEmpty();
   }

   public static int computeArmorItem(Item armorItem) {
      EquippableComponent equippableComponent = armorItem.getDefaultStack().get(DataComponentTypes.EQUIPPABLE);
      if (equippableComponent == null || equippableComponent.assetId().isEmpty()) {
         return 0;
      }

      RegistryKey<EquipmentAsset> registryKey = equippableComponent.assetId().get();
      if (registryKey.equals(ArmorMaterials.LEATHER.assetId())) {
         return 0;
      } else if (registryKey.equals(ArmorMaterials.CHAIN.assetId())) {
         return 1;
      } else if (registryKey.equals(ArmorMaterials.IRON.assetId()) || registryKey.equals(ArmorMaterials.GOLD.assetId())) {
         return 2;
      } else if (registryKey.equals(ArmorMaterials.DIAMOND.assetId())) {
         return 3;
      } else {
         return registryKey.equals(ArmorMaterials.NETHERITE.assetId()) ? 4 : 0;
      }
   }

   public static boolean testItemSwitcher6(ItemSwitcher itemSwitcher, ItemStack itemStack) {
      if (!isArmor(itemStack)) {
         return false;
      }

      EquipmentSlot equipmentSlot = getEquipmentSlot(itemStack);
      return itemSwitcher.resolveObject(
            slot -> isArmor(slot.getStack()) && Objects.equals(getEquipmentSlot(slot.getStack()), equipmentSlot) && testItemStack5(slot.getStack(), itemStack)
               ? slot
               : null
         )
         != null;
   }

   public static boolean testItemStack5(ItemStack itemStack, ItemStack itemStack2) {
      return testItemStack(itemStack, itemStack2) || testItemStack4(itemStack) && testItemStack4(itemStack2);
   }

   public static boolean isSword(Item item) {
      return item.getDefaultStack().isIn(ItemTags.SWORDS);
   }

   public static boolean isPickaxe(Item item) {
      return item.getDefaultStack().isIn(ItemTags.PICKAXES);
   }

   public static boolean isAxe(Item item) {
      return item.getDefaultStack().isIn(ItemTags.AXES);
   }

   public static boolean isShovel(Item item) {
      return item.getDefaultStack().isIn(ItemTags.SHOVELS);
   }

   public static boolean isHoe(Item item) {
      return item.getDefaultStack().isIn(ItemTags.HOES);
   }

   public static boolean isTool(Item item) {
      return isSword(item) || isPickaxe(item) || isAxe(item) || isShovel(item) || isHoe(item);
   }

   public static boolean isArmor(ItemStack itemStack) {
      EquippableComponent equippableComponent = itemStack.get(DataComponentTypes.EQUIPPABLE);
      return equippableComponent != null
         && equippableComponent.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR
         && computeAttribute(itemStack, equippableComponent.slot(), EntityAttributes.ARMOR) > 0.0F;
   }

   @Nullable
   public static EquipmentSlot getEquipmentSlot(ItemStack itemStack) {
      EquippableComponent equippableComponent = itemStack.get(DataComponentTypes.EQUIPPABLE);
      return equippableComponent == null ? null : equippableComponent.slot();
   }

   public static float computeAttribute(ItemStack itemStack, EquipmentSlot equipmentSlot, RegistryEntry<EntityAttribute> registryEntry) {
      AttributeModifiersComponent attributeModifiersComponent = itemStack.getOrDefault(
         DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT
      );
      MutableFloat mutableFloat = new MutableFloat(0.0F);
      attributeModifiersComponent.applyModifiers(
         equipmentSlot, (attribute, modifier) -> {
            if (attribute.matches(registryEntry)) {
               mutableFloat.add(modifier.value());
            }
         }
      );
      return mutableFloat.getValue();
   }

   public static float computeAttackDamage(ItemStack itemStack) {
      return computeAttribute(itemStack, EquipmentSlot.MAINHAND, EntityAttributes.ATTACK_DAMAGE);
   }

   public interface Armor {
      static int computeItemStack(ItemStack itemStack) {
         ArmorPriority armorPriority = AutoArmorModule.getArmorPriority();
         if (isArmor(itemStack)) {
            int var4 = 0;
            if (EnchantmentUtils.testItemStack(itemStack, Enchantments.PROTECTION)) {
               var4 += EnchantmentUtils.computeItemStack3(itemStack, Enchantments.PROTECTION) * (armorPriority.equals(ArmorPriority.Protection) ? 2 : 1) * 10;
            }

            if (EnchantmentUtils.testItemStack(itemStack, Enchantments.BLAST_PROTECTION)) {
               var4 += EnchantmentUtils.computeItemStack3(itemStack, Enchantments.BLAST_PROTECTION) * (armorPriority.equals(ArmorPriority.Blast) ? 2 : 1) * 10;
            }

            if (EnchantmentUtils.testItemStack(itemStack, Enchantments.UNBREAKING)) {
               var4 += EnchantmentUtils.computeItemStack3(itemStack, Enchantments.UNBREAKING);
            }

            if (EnchantmentUtils.testItemStack(itemStack, Enchantments.MENDING)) {
               var4 *= 2;
            }

            EquipmentSlot equipmentSlot = getEquipmentSlot(itemStack);
            int var5 = (int)computeAttribute(itemStack, equipmentSlot, EntityAttributes.ARMOR);
            float var6 = computeAttribute(itemStack, equipmentSlot, EntityAttributes.ARMOR_TOUGHNESS);
            return var5 + (int)Math.ceil(var6) * 100 + var4;
         } else {
            return 0;
         }
      }
   }

   private static class ComparisonResult {
      public final ItemStack itemStack;
      public final ItemUtils.ComparisonResult.Result result;

      public ComparisonResult(ItemStack itemStack, ItemUtils.ComparisonResult.Result result) {
         this.itemStack = itemStack;
         this.result = result;
      }

      public ItemUtils.ComparisonResult.Result getResult() {
         return this.result;
      }

      public ItemStack getItemStack() {
         return this.itemStack;
      }

      public static ItemUtils.ComparisonResult createComparisonResult(
         ItemStack itemStack, ItemStack itemStack2, BiFunction<ItemStack, ItemStack, @Nullable ItemStack> biFunction, ItemStack... itemStacks
      ) {
         ItemStack itemStack3 = biFunction.apply(itemStack, itemStack2);
         if (itemStack3 == null) {
            return new ItemUtils.ComparisonResult(itemStacks.length == 0 ? null : itemStacks[0], ItemUtils.ComparisonResult.Result.TIE);
         } else {
            return itemStack3.equals(itemStack)
               ? new ItemUtils.ComparisonResult(itemStack3, ItemUtils.ComparisonResult.Result.ORIGIN)
               : new ItemUtils.ComparisonResult(itemStack3, ItemUtils.ComparisonResult.Result.OTHER);
         }
      }

      private enum Result {
         ORIGIN,
         OTHER,
         TIE;
      }
   }

   public interface Conversion {
      static Item resolveArmorItem(Item armorItem, Item armorItem2, ItemStack itemStack, ItemStack itemStack2) {
         return ItemUtils.computeItemStack3(itemStack) >= ItemUtils.computeItemStack3(itemStack2) ? armorItem : armorItem2;
      }
   }
}
