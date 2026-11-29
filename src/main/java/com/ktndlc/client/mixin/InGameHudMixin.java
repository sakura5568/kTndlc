package com.ktndlc.client.mixin;

import com.ktndlc.client.KTndlcClient;
import com.ktndlc.client.config.HudLayout;
import com.ktndlc.client.module.ClientModule;
import com.ktndlc.client.module.impl.WaypointModule;
import com.ktndlc.client.module.impl.StaffListModule;
import com.ktndlc.client.module.impl.HitMarkerModule;
import com.ktndlc.client.module.impl.InfoHudModule;
import com.ktndlc.client.module.impl.FarmStatsModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    private static final int PANEL = 0xA9101217;
    private static final int EDGE = 0xFFE04444;
    private static final int WHITE = 0xFFF2F2F2;
    private static final int MUTED = 0xFFB0B4BC;

    private void ktndlc$line(DrawContext ctx, MinecraftClient client, String value, int x, int y) {
        int w = client.textRenderer.getWidth(value) + 12;
        ctx.fill(x, y - 3, x + w, y + 11, PANEL);
        ctx.fill(x, y - 3, x + 2, y + 11, EDGE);
        ctx.drawText(client.textRenderer, Text.literal(value), x + 6, y, WHITE, true);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void ktndlc$renderHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (KTndlcClient.MODULES == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        int left = HudLayout.leftX;
        int top = HudLayout.leftY;

        if (KTndlcClient.MODULES.enabled("Watermark")) {
            ktndlc$line(context, client, "KTNDLC  |  REDLINE", left, top);
            top += 17;
        }
        if (KTndlcClient.MODULES.enabled("FPS")) {
            ktndlc$line(context, client, "FPS  " + client.getCurrentFps(), left, top);
            top += 17;
        }
        if (KTndlcClient.MODULES.enabled("Ping") && client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) { ktndlc$line(context, client, "PING  " + entry.getLatency() + " ms", left, top); top += 17; }
        }
        if (KTndlcClient.MODULES.enabled("Coordinates")) {
            var p = client.player.getPos();
            ktndlc$line(context, client, String.format(Locale.ROOT, "XYZ  %.1f  %.1f  %.1f", p.x, p.y, p.z), left, top);
            top += 17;
        }
        if (KTndlcClient.MODULES.enabled("Waypoints")) {
            ktndlc$line(context, client, "ТОЧКА  " + WaypointModule.lastWaypoint(), left, top);
            top += 17;
        }
        if (KTndlcClient.MODULES.enabled("Armor")) {
            List<String> armor = new ArrayList<>();
            for (ItemStack stack : client.player.getInventory().armor) {
                if (!stack.isEmpty()) armor.add(stack.getName().getString() + " " + (stack.getMaxDamage() == 0 ? "-" : (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage() + "%"));
            }
            ktndlc$line(context, client, "БРОНЯ  " + (armor.isEmpty() ? "Нет" : String.join("  ", armor)), left, top);
            top += 17;
        }
        if (KTndlcClient.MODULES.enabled("Potions")) {
            for (var effect : client.player.getStatusEffects()) {
                String name = effect.getEffectType().value().getName().getString();
                int seconds = effect.getDuration() / 20;
                ktndlc$line(context, client, name + " " + seconds + "s", left, top);
                top += 16;
                if (top > context.getScaledWindowHeight() - 20) break;
            }
        }
        if (KTndlcClient.MODULES.enabled("Cooldowns")) {
            int pct = Math.round(client.player.getAttackCooldownProgress(0.0f) * 100);
            ktndlc$line(context, client, "ПЕРЕЗАРЯДКА АТАКИ  " + pct + "%", left, top);
        }

        if (KTndlcClient.MODULES.enabled("StaffList")) {
            ktndlc$line(context, client, "ИГРОКОВ ОНЛАЙН  " + StaffListModule.onlinePlayers().size(), left, top);
            top += 17;
            int shown = 0;
            for (String playerName : StaffListModule.onlinePlayers()) {
                ktndlc$line(context, client, playerName, left, top);
                top += 16;
                if (++shown >= 8 || top > context.getScaledWindowHeight() - 20) break;
            }
        }

        if (KTndlcClient.MODULES.enabled("FarmStats")) {
            long seconds = FarmStatsModule.sessionSeconds();
            String duration = String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60);
            ktndlc$line(context, client, "ФАРМ  " + duration + "  |  ПРОДАЖ " + FarmStatsModule.soldEvents(), left, top);
            top += 17;
            ktndlc$line(context, client, String.format(Locale.ROOT, "RECOGNIZED INCOME  %.2f", FarmStatsModule.recognizedMoney()), left, top);
            top += 17;
        }

        int right = context.getScaledWindowWidth() - HudLayout.rightMargin;
        int moduleY = HudLayout.rightY;
        if (KTndlcClient.MODULES.enabled("ModuleList") || KTndlcClient.MODULES.enabled("Keybinds")) {
            for (ClientModule module : KTndlcClient.MODULES.all()) {
                if (!module.enabled() || module.category().title().equals("HUD")) continue;
                String label = module.name();
                int w = client.textRenderer.getWidth(label) + 12;
                context.fill(right - w, moduleY - 3, right, moduleY + 11, PANEL);
                context.fill(right - 2, moduleY - 3, right, moduleY + 11, EDGE);
                context.drawText(client.textRenderer, Text.literal(label), right - w + 6, moduleY, WHITE, true);
                moduleY += 16;
            }
        }

        // Optional all-in-one information dashboard. Every section is independently selectable.
        if (KTndlcClient.MODULES.enabled("InfoHUD")) {
            int dashboardY = Math.max(top, 12);
            if (InfoHudModule.showFps) {
                ktndlc$line(context, client, "FPS  " + client.getCurrentFps(), left, dashboardY);
                dashboardY += 17;
            }
            if (InfoHudModule.showPing && client.getNetworkHandler() != null) {
                var pingEntry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                if (pingEntry != null) {
                    ktndlc$line(context, client, "PING  " + pingEntry.getLatency() + " ms", left, dashboardY);
                    dashboardY += 17;
                }
            }
            if (InfoHudModule.showTime) {
                ktndlc$line(context, client, "TIME  " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")), left, dashboardY);
                dashboardY += 17;
            }
            if (InfoHudModule.showUid) {
                String uuid = client.player.getUuidAsString();
                ktndlc$line(context, client, "UID  " + uuid.substring(0, Math.min(8, uuid.length())), left, dashboardY);
                dashboardY += 17;
            }
            if (InfoHudModule.showCoordinates) {
                var pos = client.player.getPos();
                ktndlc$line(context, client, String.format(Locale.ROOT, "XYZ  %.1f  %.1f  %.1f", pos.x, pos.y, pos.z), left, dashboardY);
                dashboardY += 17;
            }
            if (InfoHudModule.showEffects) {
                ktndlc$line(context, client, "АКТИВНЫЕ ЭФФЕКТЫ", left, dashboardY);
                dashboardY += 16;
                int shownEffects = 0;
                for (var effect : client.player.getStatusEffects()) {
                    String effectName = effect.getEffectType().value().getName().getString();
                    int seconds = Math.max(0, effect.getDuration() / 20);
                    int amplifier = effect.getAmplifier() + 1;
                    ktndlc$line(context, client, effectName + " " + amplifier + "  " + seconds + "s", left, dashboardY);
                    dashboardY += 15;
                    if (++shownEffects >= 8 || dashboardY > context.getScaledWindowHeight() - 24) break;
                }
                if (shownEffects == 0) {
                    ktndlc$line(context, client, "Нет", left, dashboardY);
                    dashboardY += 15;
                }
            }
            if (InfoHudModule.showActiveModules) {
                ktndlc$line(context, client, "АКТИВНЫЕ МОДУЛИ", left, dashboardY);
                dashboardY += 16;
                int shownModules = 0;
                for (ClientModule active : KTndlcClient.MODULES.all()) {
                    if (!active.enabled() || active.category().title().equals("HUD") || active.name().equals("InfoHUD")) continue;
                    ktndlc$line(context, client, active.name(), left, dashboardY);
                    dashboardY += 15;
                    if (++shownModules >= 10 || dashboardY > context.getScaledWindowHeight() - 24) break;
                }
                if (shownModules == 0) {
                    ktndlc$line(context, client, "Нет", left, dashboardY);
                    dashboardY += 15;
                }
            }
            if (InfoHudModule.showWarnings) {
                List<String> warnings = new ArrayList<>();
                if (InfoHudModule.warnLowHealth && client.player.getHealth() <= 6.0f)
                    warnings.add("МАЛО ЗДОРОВЬЯ  " + String.format(Locale.ROOT, "%.1f HP", client.player.getHealth()));
                if (InfoHudModule.warnLowFood && client.player.getHungerManager().getFoodLevel() <= 6)
                    warnings.add("МАЛО ЕДЫ  " + client.player.getHungerManager().getFoodLevel() + "/20");
                if (InfoHudModule.warnLowArmor) {
                    for (ItemStack armorStack : client.player.getInventory().armor) {
                        if (!armorStack.isEmpty() && armorStack.getMaxDamage() > 0) {
                            int remaining = (armorStack.getMaxDamage() - armorStack.getDamage()) * 100 / armorStack.getMaxDamage();
                            if (remaining <= 20) warnings.add("НИЗКАЯ ПРОЧНОСТЬ  " + armorStack.getName().getString() + " " + remaining + "%");
                        }
                    }
                    ItemStack held = client.player.getMainHandStack();
                    if (!held.isEmpty() && held.getMaxDamage() > 0) {
                        int remaining = (held.getMaxDamage() - held.getDamage()) * 100 / held.getMaxDamage();
                        if (remaining <= 15) warnings.add("ПРЕДМЕТ СЛОМАН  " + remaining + "%");
                    }
                }
                if (InfoHudModule.warnExpiringEffects) {
                    for (var effect : client.player.getStatusEffects()) {
                        int seconds = effect.getDuration() / 20;
                        if (seconds > 0 && seconds <= 30) {
                            warnings.add("ЭФФЕКТ ЗАКАНЧИВАЕТСЯ  " + effect.getEffectType().value().getName().getString() + " " + seconds + "s");
                        }
                    }
                }
                if (!warnings.isEmpty()) {
                    ktndlc$line(context, client, "ПРЕДУПРЕЖДЕНИЯ", left, dashboardY);
                    dashboardY += 16;
                    for (String warning : warnings) {
                        ktndlc$line(context, client, "! " + warning, left, dashboardY);
                        dashboardY += 15;
                        if (dashboardY > context.getScaledWindowHeight() - 24) break;
                    }
                }
            }
        }

        float hitMarkerAlpha = HitMarkerModule.getAlpha();
        if (KTndlcClient.MODULES.enabled("HitMarker") && HitMarkerModule.effect == HitMarkerModule.Effect.CROSSHAIR) {
            float alpha = hitMarkerAlpha;
            if (alpha > 0.0f) {
                int color = HitMarkerModule.colorWithAlpha(alpha);
                int cx = context.getScaledWindowWidth() / 2;
                int cy = context.getScaledWindowHeight() / 2;
                int size = Math.max(3, Math.round(HitMarkerModule.size));
                int thickness = Math.max(1, HitMarkerModule.thickness);
                int gap = 3;
                // Four short diagonal strokes surrounding the crosshair.
                for (int i = 0; i < size; i++) {
                    int offset = gap + i;
                    context.fill(cx - offset - thickness, cy - offset - thickness, cx - offset, cy - offset, color);
                    context.fill(cx + offset, cy - offset - thickness, cx + offset + thickness, cy - offset, color);
                    context.fill(cx - offset - thickness, cy + offset, cx - offset, cy + offset + thickness, color);
                    context.fill(cx + offset, cy + offset, cx + offset + thickness, cy + offset + thickness, color);
                }
            }
        }

        // ProjectileTracker: compact list of nearby projectile entities.
        if (KTndlcClient.MODULES.enabled("ProjectileTracker")) {
            var projectiles = client.world.getEntitiesByClass(ProjectileEntity.class,
                    client.player.getBoundingBox().expand(32.0), entity -> entity.isAlive());
            int shown = 0;
            for (ProjectileEntity projectile : projectiles) {
                double distance = client.player.distanceTo(projectile);
                ktndlc$line(context, client, "PROJECTILE  " + projectile.getName().getString() + "  " + String.format(Locale.ROOT, "%.1fm", distance), left, top);
                top += 16;
                if (++shown >= 5 || top > context.getScaledWindowHeight() - 20) break;
            }
            if (shown == 0) { ktndlc$line(context, client, "PROJECTILES  none nearby", left, top); top += 16; }
        }

        // PearlPredict: lightweight ballistic estimate; intentionally does not claim collision accuracy.
        if (KTndlcClient.MODULES.enabled("PearlPredict")) {
            var pearls = client.world.getEntitiesByClass(EnderPearlEntity.class,
                    client.player.getBoundingBox().expand(48.0), entity -> entity.isAlive());
            EnderPearlEntity nearestPearl = null;
            double nearestDistance = Double.MAX_VALUE;
            for (EnderPearlEntity pearl : pearls) {
                double distance = client.player.distanceTo(pearl);
                if (distance < nearestDistance) { nearestDistance = distance; nearestPearl = pearl; }
            }
            if (nearestPearl != null) {
                var predicted = nearestPearl.getPos();
                var velocity = nearestPearl.getVelocity();
                for (int tick = 0; tick < 60; tick++) {
                    predicted = predicted.add(velocity);
                    velocity = velocity.multiply(0.99).add(0.0, -0.03, 0.0);
                    if (predicted.y <= client.world.getBottomY()) break;
                }
                ktndlc$line(context, client, String.format(Locale.ROOT,
                        "PEARL LANDING ~ X %.1f Y %.1f Z %.1f", predicted.x, predicted.y, predicted.z), left, top);
                top += 16;
            }
        }

        // PotionTracker: effects synchronized for nearby player entities.
        if (KTndlcClient.MODULES.enabled("PotionTracker")) {
            int tracked = 0;
            for (PlayerEntity other : client.world.getPlayers()) {
                if (other == client.player || !other.isAlive() || client.player.distanceTo(other) > 24.0f) continue;
                if (other.getStatusEffects().isEmpty()) continue;
                for (var effect : other.getStatusEffects()) {
                    String effectName = effect.getEffectType().value().getName().getString();
                    ktndlc$line(context, client, other.getName().getString() + "  " + effectName + " " + (effect.getDuration() / 20) + "s", left, top);
                    top += 15;
                    if (++tracked >= 8 || top > context.getScaledWindowHeight() - 20) break;
                }
                if (tracked >= 8 || top > context.getScaledWindowHeight() - 20) break;
            }
            if (tracked == 0) { ktndlc$line(context, client, "TARGET POTIONS  none visible", left, top); top += 16; }
        }

        // ProjectileESP: screen-edge direction cues for the nearest projectiles.
        if (KTndlcClient.MODULES.enabled("ProjectileESP")) {
            var projectiles = client.world.getEntitiesByClass(ProjectileEntity.class,
                    client.player.getBoundingBox().expand(32.0), entity -> entity.isAlive());
            int shown = 0;
            for (ProjectileEntity projectile : projectiles) {
                var delta = projectile.getPos().subtract(client.player.getPos());
                double bearing = Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0;
                double relative = ((bearing - client.player.getYaw() + 540.0) % 360.0) - 180.0;
                String direction = Math.abs(relative) < 25 ? "FRONT" : (relative > 0 ? "RIGHT" : "LEFT");
                ktndlc$line(context, client, "! " + direction + "  " + projectile.getName().getString() + "  " + String.format(Locale.ROOT, "%.1fm", client.player.distanceTo(projectile)),
                        Math.max(8, context.getScaledWindowWidth() - 210), 18 + shown * 16);
                if (++shown >= 4) break;
            }
        }

        if (KTndlcClient.MODULES.enabled("TargetHUD") && client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target) {
            String line = target.getName().getString() + "  " + String.format(Locale.ROOT, "%.1f / %.1f HP", target.getHealth(), target.getMaxHealth());
            ktndlc$line(context, client, line, Math.max(8, context.getScaledWindowWidth() / 2 - 70), context.getScaledWindowHeight() / 2 + 18);
        }
    }
}
