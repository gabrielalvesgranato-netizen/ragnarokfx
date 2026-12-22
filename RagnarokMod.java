package com.ragnarok.fx;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

@Mod(RagnarokMod.ID)
public class RagnarokMod {
    public static final String ID = "ragnarokfx";
    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, ID);

    public static final DeferredHolder<MobEffect, MobEffect> DEFEITO = reg("tela_defeito", 0xFF2030);
    public static final DeferredHolder<MobEffect, MobEffect> TERREMOTO = reg("terremoto", 0x8A5A2B);
    public static final DeferredHolder<MobEffect, MobEffect> SANGRAMENTO = reg("sangramento", 0x8B0000);
    public static final DeferredHolder<MobEffect, MobEffect> CORRUPCAO = reg("corrupcao", 0x7B1FA2);
    public static final DeferredHolder<MobEffect, MobEffect> LOUCURA = reg("loucura", 0xC0C0C0);
    public static final DeferredHolder<MobEffect, MobEffect> ESTATICA = reg("estatica", 0x777777);
    public static final DeferredHolder<MobEffect, MobEffect> MARCA = reg("marca_ragnarok", 0xD4AF37);
    public static final DeferredHolder<MobEffect, MobEffect> RACHADA = reg("visao_rachada", 0xBBDDFF);
    public static final DeferredHolder<MobEffect, MobEffect> DESMAIO = reg("desmaio", 0x222222);
    public static final DeferredHolder<MobEffect, MobEffect> CONGELAMENTO = reg("congelamento", 0x99DDFF);
    public static final DeferredHolder<MobEffect, MobEffect> FEBRE = reg("febre", 0xFF7722);
    public static final DeferredHolder<MobEffect, MobEffect> POSSESSAO = reg("possessao", 0x550000);
    public static final DeferredHolder<MobEffect, MobEffect> VIGIADO = reg("vigiado", 0xFFDD22);
    public static final DeferredHolder<MobEffect, MobEffect> TUNEL = reg("visao_tunel", 0x101010);
    public static final DeferredHolder<MobEffect, MobEffect> RADIACAO = reg("radiacao", 0x66FF22);
    public static final DeferredHolder<MobEffect, MobEffect> PESO = EFFECTS.register("peso_do_mundo",
            () -> new RagEffect(0x333344).addAttributeModifier(Attributes.MOVEMENT_SPEED,
                    ResourceLocation.fromNamespaceAndPath(ID, "peso"), -0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    public static final DeferredHolder<MobEffect, MobEffect> PARALISIA = EFFECTS.register("paralisia",
            () -> new RagEffect(0x2299CC).addAttributeModifier(Attributes.MOVEMENT_SPEED,
                    ResourceLocation.fromNamespaceAndPath(ID, "paralisia"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    private static DeferredHolder<MobEffect, MobEffect> reg(String name, int color) {
        return EFFECTS.register(name, () -> new RagEffect(color));
    }

    public RagnarokMod(IEventBus bus) {
        EFFECTS.register(bus);
        bus.addListener(Net::register);
        NeoForge.EVENT_BUS.addListener(Commands_::register);
        NeoForge.EVENT_BUS.addListener(RagnarokMod::onJump);
    }

    static void onJump(LivingEvent.LivingJumpEvent e) {
        LivingEntity l = e.getEntity();
        if (l.hasEffect(PARALISIA) || l.hasEffect(PESO))
            l.setDeltaMovement(l.getDeltaMovement().x, 0, l.getDeltaMovement().z);
    }

    static class RagEffect extends MobEffect {
        RagEffect(int color) { super(MobEffectCategory.HARMFUL, color); }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amp) {
            return duration % Math.max(10, 40 >> Math.min(amp, 2)) == 0;
        }

        @Override
        public boolean applyEffectTick(LivingEntity l, int amp) {
            if (this == SANGRAMENTO.get()) l.hurt(l.damageSources().magic(), 1.0F);
            if (this == RADIACAO.get()) l.hurt(l.damageSources().wither(), 1.0F);
            if (this == CONGELAMENTO.get()) l.setTicksFrozen(Math.min(l.getTicksRequiredToFreeze(), l.getTicksFrozen() + 80));
            return true;
        }
    }
}
