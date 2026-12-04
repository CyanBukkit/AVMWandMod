package net.lanternmc.avmwandmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.lanternmc.avmwandmod.item.CommandStaffItem;
import net.lanternmc.avmwandmod.item.EmptyStaffItem;
import net.lanternmc.avmwandmod.item.KingStaffItem;
import net.lanternmc.avmwandmod.network.StaffNetworking;
import net.lanternmc.avmwandmod.staff.StaffComponents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AVMWandMod implements ModInitializer {
    public static final String MOD_ID = "avmwandmod";
    public static final Logger LOGGER = LoggerFactory.getLogger("AVMWandMod");

    public static final RegistryKey<ItemGroup> STAFF_GROUP_KEY = RegistryKey.of(RegistryKeys.ITEM_GROUP, id("staffs"));

    public static Item emptyStaff;
    public static Item kingStaff;
    public static Item commandStaff;
    public static Item lapisStaff;

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        StaffComponents.register();

        emptyStaff = register("red", new EmptyStaffItem(staffSettings(Rarity.COMMON)));
        kingStaff = register("creative", new KingStaffItem(staffSettings(Rarity.EPIC)));
        commandStaff = register("commandblock", new CommandStaffItem(staffSettings(Rarity.RARE), false));
        lapisStaff = register("lapiswand", new CommandStaffItem(staffSettings(Rarity.UNCOMMON), true));

        Registry.register(Registries.ITEM_GROUP, STAFF_GROUP_KEY, FabricItemGroup.builder()
                .icon(() -> new ItemStack(kingStaff))
                .displayName(Text.translatable("itemGroup.avmwandmod.staffs"))
                .entries((context, entries) -> {
                    entries.add(emptyStaff);
                    entries.add(kingStaff);
                    entries.add(commandStaff);
                    entries.add(lapisStaff);
                })
                .build());

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(emptyStaff);
            entries.add(kingStaff);
            entries.add(commandStaff);
            entries.add(lapisStaff);
        });

        StaffNetworking.register();
        LOGGER.info("AVMWandMod ready. Back up your world before using the create-block staff.");
    }

    private static Item.Settings staffSettings(Rarity rarity) {
        return new Item.Settings()
                .maxCount(1)
                .component(DataComponentTypes.RARITY, rarity);
    }

    private static Item register(String path, Item item) {
        return Registry.register(Registries.ITEM, id(path), item);
    }
}
