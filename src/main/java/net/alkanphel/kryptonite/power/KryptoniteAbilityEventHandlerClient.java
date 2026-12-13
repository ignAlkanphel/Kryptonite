package net.alkanphel.kryptonite.power;

import net.alkanphel.kryptonite.Kryptonite;
import net.alkanphel.kryptonite.KryptoniteConfig;
import net.alkanphel.kryptonite.power.ability.IntangibilityAbility;
import net.alkanphel.kryptonite.power.ability.ModifyBlockRenderAbility;
import net.alkanphel.kryptonite.power.ability.PreventBlockSelectionAbility;
import net.alkanphel.kryptonite.power.ability.PreventItemUseAbility;
import net.alkanphel.kryptonite.power.logic.context.KryptoniteDataContext;
import net.alkanphel.kryptonite.util.AttachmentUtil;
import net.alkanphel.kryptonite.util.apoli.internal.InternalClient;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.threetag.palladium.logic.context.DataContext;
import net.threetag.palladium.logic.value.holder.TextComponentValueHolder;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.power.ability.AbilityUtil;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@EventBusSubscriber(modid = Kryptonite.MOD_ID, value = Dist.CLIENT)
public class KryptoniteAbilityEventHandlerClient {

    @SubscribeEvent // Prevent Item Use ability (tooltip)
    public static void onItemTooltip(ItemTooltipEvent e) {
        if (!KryptoniteConfig.Client.SHOW_USABILITY_HINTS.get()) return;

        Player player = e.getEntity();
        ItemStack stack = e.getItemStack();
        if (player == null || stack.isEmpty()) return;

        DataContext context = KryptoniteDataContext.forItem(player, player.level(), stack);
        List<AbilityInstance<PreventItemUseAbility>> instances = AbilityUtil.getEnabledInstances(player, KryptoniteAbilitySerializers.PREVENT_ITEM_USE.get()).stream().filter(instance -> instance.getAbility().doesPrevent(context)).toList();
        if (instances.isEmpty()) return;

        List<Component> tooltip = e.getToolTip();
        boolean single = instances.size() == 1;
        boolean detailsEnabled = KryptoniteConfig.Client.SHOW_USABILITY_HINT_DETAILS.get();
        boolean details = detailsEnabled && Minecraft.getInstance().hasControlDown();

        String translationKey = "tooltip.kryptonite.unusable." + stack.getUseAnimation().name().toLowerCase(Locale.ROOT) + (single ? ".single" : ".multiple");
        if (!I18n.exists(translationKey)) {
            translationKey = "tooltip.kryptonite.unusable.none" + (single ? ".single" : ".multiple");
        }

        if (single) {
            AbilityInstance<PreventItemUseAbility> instance = instances.getFirst();
            Component abilityName = getAbilityName(instance, player).copy().withStyle(ChatFormatting.RED);
            tooltip.add(Component.translatable(translationKey, abilityName).withStyle(ChatFormatting.GRAY));

            if (details) {
                tooltip.add(Component.literal("  ").append(getAbilityDetails(instance)));
            }
        } else if (!KryptoniteConfig.Client.COMPACT_USABILITY_HINTS.get()) {
            appendExpandedTooltip(tooltip, instances, player, translationKey, ChatFormatting.GRAY, details);
        } else if (Minecraft.getInstance().hasShiftDown() || details) {
            appendExpandedTooltip(tooltip, instances, player, translationKey, ChatFormatting.RED, details);
        } else {
            Component count = Component.translatable("tooltip.kryptonite.usability_hint.ability_count", instances.size()).withStyle(ChatFormatting.RED);
            Component key = Minecraft.getInstance().options.keyShift.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.YELLOW);

            tooltip.add(Component.translatable(translationKey, count).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.kryptonite.usability_hint.show_abilities", key).withStyle(ChatFormatting.GRAY));
        }

        if (detailsEnabled && !details) {
            Component key = Component.translatable("key.keyboard.left.control").withStyle(ChatFormatting.YELLOW);
            tooltip.add(Component.translatable("tooltip.kryptonite.usability_hint.show_details", key).withStyle(ChatFormatting.GRAY));
        }
    }

    private static void appendExpandedTooltip(List<Component> tooltip, List<AbilityInstance<PreventItemUseAbility>> instances, Player player, String translationKey, ChatFormatting baseColor, boolean details) {
        Component count = Component.translatable("tooltip.kryptonite.usability_hint.ability_count", instances.size()).withStyle(ChatFormatting.RED);
        tooltip.add(Component.translatable(translationKey, count).withStyle(baseColor));

        for (AbilityInstance<PreventItemUseAbility> instance : instances) {
            Component abilityName = getAbilityName(instance, player).copy().withStyle(ChatFormatting.RED);
            MutableComponent line = Component.literal("  - ").withStyle(baseColor).append(abilityName);

            if (details) {
                line.append(Component.literal(" ")).append(getAbilityDetails(instance));
            }

            tooltip.add(line);
        }
    }

    private static Component getAbilityDetails(AbilityInstance<?> instance) {
        return Component.translatable("tooltip.kryptonite.usability_hint.details", instance.getPowerInstance().getPowerId().toString(), instance.getAbility().getKey()).withStyle(ChatFormatting.DARK_GRAY);
    }

    private static Component getAbilityName(AbilityInstance<?> instance, Player player) {
        TextComponentValueHolder title = instance.getAbility().getProperties().getTitle();
        return title != null ? title.get(DataContext.forEntity(player)) : Component.translatable("tooltip.kryptonite.usability_hint.unnamed_ability");
    }

    @SubscribeEvent // Modify Entity Type Tag ability
    public static void onClientWorldChanged(LevelEvent.Unload event) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;

        InternalClient.onClientWorldChanged();
    }

    @SubscribeEvent // Modify Block Render
    public static void onClientTick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.player == null) {
            ModifyBlockRenderAbility.Cache.set(List.of());
            return;
        }

        List<ModifyBlockRenderAbility> abilities = AbilityUtil.getEnabledInstances(mc.player, KryptoniteAbilitySerializers.MODIFY_BLOCK_RENDER.get())
                .stream()
                .map(AbilityInstance::getAbility)
                .collect(Collectors.toList());

        ModifyBlockRenderAbility.Cache.set(abilities);
    }

    @SubscribeEvent // Intangibility ability
    static void renderFog(ViewportEvent.RenderFog e) {
        if (!(e.getCamera().entity() instanceof LivingEntity living)) return;

        for (AbilityInstance<IntangibilityAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.INTANGIBILITY.get())) {
            if (instance.getAbility().renderType == IntangibilityAbility.RenderType.BLINDNESS && IntangibilityAbility.getInWallBlockState(living) != null) {
                e.setFarPlaneDistance(5F);
                e.setNearPlaneDistance(1F);
                return;
            }
        }
    }

    @SubscribeEvent
    static void fogColor(ViewportEvent.ComputeFogColor e) {
        if (!(e.getCamera().entity() instanceof LivingEntity living)) return;

        for (AbilityInstance<IntangibilityAbility> instance : AbilityUtil.getEnabledInstances(living, KryptoniteAbilitySerializers.INTANGIBILITY.get())) {
            if (instance.getAbility().renderType == IntangibilityAbility.RenderType.BLINDNESS && IntangibilityAbility.getInWallBlockState(living) != null) {
                e.setRed(0F);
                e.setGreen(0F);
                e.setBlue(0F);
                return;
            }
        }
    }

    @SubscribeEvent // Prevent Block Selection (Visual Only) ability
    public static void onExtractBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        if (!(event.getCamera().entity() instanceof Player player)) return;

        if (PreventBlockSelectionAbility.doesPreventOutline(player, event.getBlockPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent // Immediate Respawn attachment
    public static void onScreenOpening(ScreenEvent.Opening e) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        if (!(e.getNewScreen() instanceof DeathScreen)) return;

        if (AttachmentUtil.getBoolean(mc.player, KryptoniteAttachments.Addon.IMMEDIATE_RESPAWN)) {
            mc.player.respawn();
            e.setNewScreen(null);
        }
    }

}