package dev.tr7zw.itemtransformer;

import dev.tr7zw.itemtransformer.config.ItemTransformerConfig;
import dev.tr7zw.itemtransformer.util.ItemFamilyUtil;
import dev.tr7zw.trender.gui.client.AbstractConfigScreen;
import dev.tr7zw.trender.gui.client.BackgroundPainter;
import dev.tr7zw.trender.gui.widget.WButton;
import dev.tr7zw.trender.gui.widget.WGridPanel;
import dev.tr7zw.trender.gui.widget.WListPanel;
import dev.tr7zw.trender.gui.widget.data.Insets;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@Environment(EnvType.CLIENT)
public class ItemTransformerConfigScreen {

    public static Screen createConfigScreen(Screen parent) {
        return new ConfigScreen(parent).createScreen();
    }

    private static class ConfigScreen extends AbstractConfigScreen {

        public ConfigScreen(Screen previous) {
            super(Component.literal("ItemTransformer Config"), previous);

            WGridPanel root = new WGridPanel(8);
            root.setInsets(Insets.ROOT_PANEL);
            setRootPanel(root);

            // createOptionList renders each entry; the list scrolls inside a fixed-size WListPanel.
            List<OptionInstance> options = new ArrayList<>();

            options.add(getSplitLine("itemtransformer.config.general"));
            options.add(getOnOffOption("itemtransformer.config.feedback",
                    () -> ItemTransformerConfig.get().showTransformFeedback,
                    b -> ItemTransformerConfig.get().showTransformFeedback = b));
            options.add(getOnOffOption("itemtransformer.config.copper_oxidation",
                    () -> ItemTransformerConfig.get().allowCopperOxidation,
                    b -> ItemTransformerConfig.get().allowCopperOxidation = b));
            options.add(getSplitLine("itemtransformer.config.copper_oxidation.description"));

            // family toggle key == config group key
            options.add(getSplitLine("itemtransformer.config.families"));
            options.add(getSplitLine("itemtransformer.config.families.description"));
            Set<String> groups = new TreeSet<>(ItemFamilyUtil.getFamilyGroups());
            for (String group : groups) {
                options.add(getOnOffOption(group,
                        () -> ItemTransformerConfig.get().familyOverrides.getOrDefault(group, true),
                        b -> {
                            Map<String, Boolean> overrides = ItemTransformerConfig.get().familyOverrides;
                            if (b) {
                                overrides.remove(group); // default is enabled, drop the override
                            } else {
                                overrides.put(group, false);
                            }
                        }));
            }

            WListPanel optionList = createOptionList(options);
            optionList.setGap(-1);
            // WGridPanel.add() force-resizes a resizable child to its cell span, so a 2-arg add collapses it.
            root.add(optionList, 0, 1, 35, 24);

            WButton doneButton = new WButton(CommonComponents.GUI_DONE);
            doneButton.setOnClick(() -> {
                save();
                Minecraft.getInstance().setScreenAndShow(previous);
            });
            root.add(doneButton, 0, 26, 6, 2);

            WButton resetButton = new WButton(Component.literal("Reset"));
            resetButton.setOnClick(() -> {
                // layout() cascades refresh() so each toggle re-reads its new value.
                reset();
                root.layout();
            });
            root.add(resetButton, 29, 26, 6, 2);

            root.setBackgroundPainter(BackgroundPainter.VANILLA);

            // set last so the cascade reaches every child widget.
            root.validate(this);
            root.setHost(this);
        }

        @Override
        public void save() {
            ItemTransformerConfig.save();
        }

        @Override
        public void reset() {
            ItemTransformerConfig.get().showTransformFeedback = false;
            ItemTransformerConfig.get().allowCopperOxidation = true;
            ItemTransformerConfig.get().familyOverrides.clear();
            ItemTransformerConfig.save();
        }
    }
}