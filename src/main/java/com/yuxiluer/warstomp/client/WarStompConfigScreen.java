package com.yuxiluer.warstomp.client;

import com.yuxiluer.warstomp.WarStompConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.gui.ClothConfigScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class WarStompConfigScreen extends ClothConfigScreen {
    private static final Identifier BACKGROUND =
            Identifier.of("minecraft", "textures/block/stone.png");

    private final Screen parent;
    private final ConfigHolder<WarStompConfig> holder;
    private final WarStompConfig draft;
    private WarStompConfig baseline;

    public WarStompConfigScreen(Screen parent) {
        this(parent, copy(WarStompConfig.get()));
    }

    public WarStompConfigScreen(Screen parent, WarStompConfig draft) {
        super(
                parent,
                Text.translatable("text.autoconfig.warstomp.title"),
                createCategories(draft),
                BACKGROUND
        );

        this.parent = parent;
        this.holder = AutoConfig.getConfigHolder(WarStompConfig.class);
        this.draft = draft;
        this.baseline = copy(holder.getConfig());
    }

    @Override
    protected void init() {
        super.init();

        // 移除 Cloth Config 自带的 Cancel / Save 按钮，只留下底部按钮
        List<Element> toRemove = new ArrayList<>();
        for (Element element : this.children()) {
            if (element instanceof ButtonWidget button
                    && button.getY() >= this.height - 30) {
                toRemove.add(element);
            }
        }
        for (Element element : toRemove) {
            this.remove(element);
        }

        int buttonWidth = 70;
        int gap = 4;
        int totalWidth = buttonWidth * 4 + gap * 3;
        int x = this.width / 2 - totalWidth / 2;
        int y = this.height - 26;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("取消"),
                button -> cancel()
        ).dimensions(x, y, buttonWidth, 20).build());

        x += buttonWidth + gap;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("应用"),
                button -> applyConfig()
        ).dimensions(x, y, buttonWidth, 20).build());

        x += buttonWidth + gap;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("退出"),
                button -> exit()
        ).dimensions(x, y, buttonWidth, 20).build());

        x += buttonWidth + gap;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("默认"),
                button -> defaults()
        ).dimensions(x, y, buttonWidth, 20).build());
    }

    @Override
    public void close() {
        exit();
    }

    private void cancel() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    private void applyConfig() {
        syncDraft();

        WarStompConfig applied = copy(draft);
        holder.setConfig(applied);
        holder.save();
        baseline = copy(applied);
    }

    private void exit() {
        if (!isDirty()) {
            MinecraftClient.getInstance().setScreen(parent);
            return;
        }

        MinecraftClient.getInstance().setScreen(new ConfirmScreen(
                this::onExitChoice,
                Text.literal("未保存的修改"),
                Text.literal("有配置被修改，是否保存并退出？"),
                Text.literal("是"),
                Text.literal("否")
        ));
    }

    private void onExitChoice(boolean save) {
        if (save) {
            applyConfig();
        }
        MinecraftClient.getInstance().setScreen(parent);
    }

    private void defaults() {
        MinecraftClient.getInstance().setScreen(
                new WarStompConfigScreen(parent, new WarStompConfig())
        );
    }

    private boolean isDirty() {
        syncDraft();
        return !sameAs(draft, baseline);
    }

    private void syncDraft() {
        // Cloth Config 的输入框是在 save() 时才写回 saveConsumer
        this.save();
    }

    private static Map<String, ConfigCategory> createCategories(WarStompConfig config) {
        ConfigBuilder builder = ConfigBuilder.create();
        ConfigCategory category = builder.getOrCreateCategory(Text.literal("General"));
        ConfigEntryBuilder entry = builder.entryBuilder();

        category.addEntry(entry.startTextDescription(
                Text.literal("性能警告：最大爆炸半径没有硬性上限。超过 12 可能导致严重卡顿、游戏崩溃、存档损坏或电脑损坏。")
                        .formatted(Formatting.RED)
        ).build());

        category.addEntry(entry.startTextDescription(
                Text.literal("免责声明：如果因此对您造成损失（包括但不限于游戏存档损坏、电脑损坏等），作者不承担任何责任。")
                        .formatted(Formatting.GOLD)
        ).build());

        addDouble(entry, category, "minFall", config.minFall, 1.0, 0.0, 100.0,
                value -> config.minFall = value);

        addDoubleUnbounded(entry, category, "maxRadius", config.maxRadius, 10.0, 1.0,
                value -> config.maxRadius = value,
                Text.literal("不限制最大值；超过 12 可能卡死或崩溃，作者不承担任何责任。"));
        addDouble(entry, category, "baseRadius", config.baseRadius, 2.5, 0.1, 20.0,
                value -> config.baseRadius = value);
        addDouble(entry, category, "radiusPerBlock", config.radiusPerBlock, 0.5, 0.0, 5.0,
                value -> config.radiusPerBlock = value);

        addDouble(entry, category, "baseDamage", config.baseDamage, 8.0, 0.0, 1000.0,
                value -> config.baseDamage = value);
        addDouble(entry, category, "damagePerBlock", config.damagePerBlock, 2.5, 0.0, 100.0,
                value -> config.damagePerBlock = value);
        addDouble(entry, category, "maxDamage", config.maxDamage, 200.0, 1.0, 10000.0,
                value -> config.maxDamage = value);

        addDouble(entry, category, "baseKnockback", config.baseKnockback, 1.0, 0.0, 20.0,
                value -> config.baseKnockback = value);
        addDouble(entry, category, "knockbackPerBlock", config.knockbackPerBlock, 0.15, 0.0, 5.0,
                value -> config.knockbackPerBlock = value);
        addDouble(entry, category, "maxKnockback", config.maxKnockback, 5.0, 0.0, 50.0,
                value -> config.maxKnockback = value);

        addInt(entry, category, "chargeBarTicks", config.chargeBarTicks, 40, 1, 2000,
                value -> config.chargeBarTicks = value);
        addInt(entry, category, "maxChargeTicks", config.maxChargeTicks, 200, 1, 20000,
                value -> config.maxChargeTicks = value);
        addInt(entry, category, "minChargeTicks", config.minChargeTicks, 10, 0, 2000,
                value -> config.minChargeTicks = value);

        addDouble(entry, category, "jumpBase", config.jumpBase, 0.42, 0.0, 10.0,
                value -> config.jumpBase = value);
        addDouble(entry, category, "jumpPerCharge", config.jumpPerCharge, 1.4, 0.0, 10.0,
                value -> config.jumpPerCharge = value);

        addDouble(entry, category, "takeoffRadius", config.takeoffRadius, 2.0, 0.1, 6.0,
                value -> config.takeoffRadius = value);
        addDouble(entry, category, "takeoffDamage", config.takeoffDamage, 8.0, 0.0, 1000.0,
                value -> config.takeoffDamage = value);
        addDouble(entry, category, "takeoffKnockback", config.takeoffKnockback, 1.0, 0.0, 20.0,
                value -> config.takeoffKnockback = value);

        Map<String, ConfigCategory> categories = new LinkedHashMap<>();
        categories.put("general", category);
        return categories;
    }

    private static void addDouble(
            ConfigEntryBuilder entry,
            ConfigCategory category,
            String key,
            double value,
            double defaultValue,
            double min,
            double max,
            Consumer<Double> save
    ) {
        addDouble(entry, category, key, value, defaultValue, min, max, save, null);
    }

    private static void addDouble(
            ConfigEntryBuilder entry,
            ConfigCategory category,
            String key,
            double value,
            double defaultValue,
            double min,
            double max,
            Consumer<Double> save,
            Text tooltip
    ) {
        var field = entry.startDoubleField(
                        Text.translatable("text.autoconfig.warstomp.option." + key),
                        value
                )
                .setDefaultValue(defaultValue)
                .setMin(min)
                .setSaveConsumer(save);

        if (tooltip != null) {
            field.setTooltip(tooltip);
        }

        category.addEntry(field.build());
    }

    private static void addDoubleUnbounded(
            ConfigEntryBuilder entry,
            ConfigCategory category,
            String key,
            double value,
            double defaultValue,
            double min,
            Consumer<Double> save,
            Text tooltip
    ) {
        var field = entry.startDoubleField(
                        Text.translatable("text.autoconfig.warstomp.option." + key),
                        value
                )
                .setDefaultValue(defaultValue)
                .setMin(min)
                .setSaveConsumer(save);

        if (tooltip != null) {
            field.setTooltip(tooltip);
        }

        category.addEntry(field.build());
    }

    private static void addInt(
            ConfigEntryBuilder entry,
            ConfigCategory category,
            String key,
            int value,
            int defaultValue,
            int min,
            int max,
            Consumer<Integer> save
    ) {
        category.addEntry(entry.startIntField(
                        Text.translatable("text.autoconfig.warstomp.option." + key),
                        value
                )
                .setDefaultValue(defaultValue)
                .setMin(min)
                .setSaveConsumer(save)
                .build());
    }

    private static boolean sameAs(WarStompConfig a, WarStompConfig b) {
        return Double.compare(a.minFall, b.minFall) == 0
                && Double.compare(a.maxRadius, b.maxRadius) == 0
                && Double.compare(a.baseRadius, b.baseRadius) == 0
                && Double.compare(a.radiusPerBlock, b.radiusPerBlock) == 0
                && Double.compare(a.baseDamage, b.baseDamage) == 0
                && Double.compare(a.damagePerBlock, b.damagePerBlock) == 0
                && Double.compare(a.maxDamage, b.maxDamage) == 0
                && Double.compare(a.baseKnockback, b.baseKnockback) == 0
                && Double.compare(a.knockbackPerBlock, b.knockbackPerBlock) == 0
                && Double.compare(a.maxKnockback, b.maxKnockback) == 0
                && a.chargeBarTicks == b.chargeBarTicks
                && a.maxChargeTicks == b.maxChargeTicks
                && a.minChargeTicks == b.minChargeTicks
                && Double.compare(a.jumpBase, b.jumpBase) == 0
                && Double.compare(a.jumpPerCharge, b.jumpPerCharge) == 0
                && Double.compare(a.takeoffRadius, b.takeoffRadius) == 0
                && Double.compare(a.takeoffDamage, b.takeoffDamage) == 0
                && Double.compare(a.takeoffKnockback, b.takeoffKnockback) == 0;
    }

    private static WarStompConfig copy(WarStompConfig source) {
        WarStompConfig result = new WarStompConfig();
        result.minFall = source.minFall;
        result.maxRadius = source.maxRadius;
        result.baseRadius = source.baseRadius;
        result.radiusPerBlock = source.radiusPerBlock;
        result.baseDamage = source.baseDamage;
        result.damagePerBlock = source.damagePerBlock;
        result.maxDamage = source.maxDamage;
        result.baseKnockback = source.baseKnockback;
        result.knockbackPerBlock = source.knockbackPerBlock;
        result.maxKnockback = source.maxKnockback;
        result.chargeBarTicks = source.chargeBarTicks;
        result.maxChargeTicks = source.maxChargeTicks;
        result.minChargeTicks = source.minChargeTicks;
        result.jumpBase = source.jumpBase;
        result.jumpPerCharge = source.jumpPerCharge;
        result.takeoffRadius = source.takeoffRadius;
        result.takeoffDamage = source.takeoffDamage;
        result.takeoffKnockback = source.takeoffKnockback;
        return result;
    }
}
