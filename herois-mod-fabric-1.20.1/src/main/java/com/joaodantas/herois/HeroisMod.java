package com.joaodantas.herois;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class HeroisMod implements ModInitializer {
    public static final String ID = "herois";

    @Override
    public void onInitialize() {
        Item aneis = register("aneis_dragao", new AneisItem(settings()));
        Item nucleo = register("nucleo_voltaico", new NucleoItem(settings()));
        Item mascara = register("mascara_runica", new MascaraItem(settings()));
        Registry.register(Registries.ITEM_GROUP, new Identifier(ID, "poderes"), FabricItemGroup.builder()
                .icon(() -> new ItemStack(aneis))
                .displayName(Text.translatable("itemGroup.herois.poderes"))
                .entries((context, entries) -> {
                    entries.add(aneis);
                    entries.add(nucleo);
                    entries.add(mascara);
                })
                .build());
    }

    private static Item.Settings settings() {
        return new Item.Settings().maxCount(1).fireproof();
    }

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(ID, name), item);
    }
}
