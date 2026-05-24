package com.freelancer.gemplugin.manager;

import com.freelancer.gemplugin.GemPlugin;
import com.freelancer.gemplugin.gems.GemType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AbilityManager {
    private final GemPlugin plugin;
    private final Map<UUID, Map<Integer, Long>> cooldowns = new ConcurrentHashMap<>();
    private final Random random = new Random();
    private final Set<Location> activeDomainBlocks = Collections.synchronizedSet(new HashSet<>());

    public AbilityManager(GemPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isDomainBlock(Location loc) {
        return activeDomainBlocks.contains(loc);
    }

    public void updateActionBar(Player player) {
        ItemStack gem = plugin.getGemManager().getPlayerGem(player);
        if (gem == null) return;
        GemType type = plugin.getGemManager().getGemType(gem);
        boolean upgraded = plugin.getGemManager().isUpgraded(gem);

        Component message = Component.text("Abilities: ", NamedTextColor.GRAY);
        message = message.append(getCooldownComponent(player, 1, 0)); // CD for ability 1
        if (upgraded) {
            message = message.append(Component.text(" | ", NamedTextColor.DARK_GRAY));
            message = message.append(getCooldownComponent(player, 2, 0)); // CD for ability 2
        }

        player.sendActionBar(message);
    }

    private Component getCooldownComponent(Player player, int ability, long totalCd) {
        long cd = getRemainingCooldown(player, ability);
        if (cd <= 0) {
            return Component.text("A" + ability + ": READY", NamedTextColor.GREEN).decoration(TextDecoration.BOLD, true);
        } else {
            return Component.text("A" + ability + ": " + (cd / 1000) + "s", NamedTextColor.RED);
        }
    }

    public long getRemainingCooldown(Player player, int ability) {
        Map<Integer, Long> pCd = cooldowns.get(player.getUniqueId());
        if (pCd == null) return 0;
        long end = pCd.getOrDefault(ability, 0L);
        return Math.max(0, end - System.currentTimeMillis());
    }

    public void setCooldown(Player player, int ability, long seconds) {
        cooldowns.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>()).put(ability, System.currentTimeMillis() + (seconds * 1000));
    }

    public void clearCooldown(Player player, int ability) {
        Map<Integer, Long> pCd = cooldowns.get(player.getUniqueId());
        if (pCd != null) {
            if (ability == 0) pCd.clear(); // 0 for all
            else pCd.remove(ability);
        }
    }

    public void useAbility(Player player, int abilityNum) {
        ItemStack gem = plugin.getGemManager().getPlayerGem(player);
        if (gem == null) {
            player.sendMessage(Component.text("You don't have a gem!", NamedTextColor.RED));
            return;
        }

        GemType type = plugin.getGemManager().getGemType(gem);
        boolean upgraded = plugin.getGemManager().isUpgraded(gem);

        if (abilityNum == 2 && !upgraded) {
            player.sendMessage(Component.text("Your gem is not upgraded!", NamedTextColor.RED));
            return;
        }

        if (getRemainingCooldown(player, abilityNum) > 0) {
            player.sendMessage(Component.text("Ability is on cooldown!", NamedTextColor.RED));
            return;
        }

        executeAbility(player, type, abilityNum);
    }

    private void executeAbility(Player player, GemType type, int num) {
        switch (type) {
            case STRENGTH -> {
                if (num == 1) executeStrength1(player);
                else executeStrength2(player);
            }
            case LIGHTNING -> {
                if (num == 1) executeLightning1(player);
                else executeLightning2(player);
            }
            case WIND -> {
                if (num == 1) executeWind1(player);
                else executeWind2(player);
            }
            case ENDER -> {
                if (num == 1) executeEnder1(player);
                else executeEnder2(player);
            }
        }
    }

    // --- STRENGTH ABILITIES ---
    private void executeStrength1(Player player) {
        setCooldown(player, 1, 40);
        Location loc = player.getLocation();
        loc.getWorld().spawnParticle(Particle.GUST, loc, 50, 4, 0.5, 4, 0.1);
        loc.getWorld().spawnParticle(Particle.SMOKE, loc, 100, 4, 1, 4, 0.05);
        loc.getWorld().spawnParticle(Particle.FLAME, loc, 50, 4, 1, 4, 0.05);
        loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1f, 1f);

        for (Entity entity : player.getNearbyEntities(8, 8, 8)) {
            if (entity instanceof LivingEntity living) {
                if (living.equals(player)) continue;
                living.setVelocity(new Vector(0, 1.5, 0));
                living.damage(4.0); // 2 hearts
            }
        }
    }

    private void executeStrength2(Player player) {
        setCooldown(player, 2, 240);
        Location loc = player.getLocation();
        
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 50 || !player.isOnline()) {
                    this.cancel();
                    return;
                }
                player.getWorld().spawnParticle(Particle.FLAME, player.getLocation().add(0, 1, 0), 20, 0.5, 1, 0.5, 0.02);
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 2);

        List<Player> targets = new ArrayList<>();
        for (Entity e : player.getNearbyEntities(15, 15, 15)) {
            if (e instanceof Player p && !p.equals(player)) {
                targets.add(p);
                if (targets.size() >= 2) break;
            }
        }

        for (Player target : targets) {
            target.sendMessage(Component.text("You have been caught by Strength hands!", NamedTextColor.RED));
            target.setVelocity(player.getLocation().getDirection().multiply(5).setY(2));
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                target.setVelocity(new Vector(0, 10, 0));
            }, 10L);
        }
    }

    // --- LIGHTNING ABILITIES ---
    private void executeLightning1(Player player) {
        setCooldown(player, 1, 35);
        
        org.bukkit.block.Block targetBlock = player.getTargetBlockExact(50);
        Location targetLoc;
        if (targetBlock != null) {
            targetLoc = targetBlock.getLocation();
        } else {
            targetLoc = player.getTargetBlock(null, 50).getLocation();
        }
        
        // Visual beam to target
        Vector dir = targetLoc.toVector().subtract(player.getEyeLocation().toVector()).normalize();
        for (double d = 0; d < player.getEyeLocation().distance(targetLoc); d += 0.5) {
            player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, player.getEyeLocation().add(dir.clone().multiply(d)), 1, 0, 0, 0, 0);
        }

        for (int i = 0; i < 6; i++) {
            final int radius = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                targetLoc.getWorld().strikeLightning(targetLoc); // Real lightning for damage and effect
                targetLoc.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, targetLoc, 1);
                
                for (Entity e : targetLoc.getWorld().getNearbyEntities(targetLoc, Math.max(1, radius), 3, Math.max(1, radius))) {
                    if (e instanceof LivingEntity le && !le.equals(player)) {
                        le.damage(5.0);
                        le.setNoDamageTicks(0); // Allow rapid damage from multiple strikes
                    }
                }
                drawCircle(targetLoc, radius, Particle.ELECTRIC_SPARK);
                drawCircle(targetLoc, radius, Particle.GUST);
            }, i * 5L);
        }
    }

    private void executeLightning2(Player player) {
        setCooldown(player, 2, 300);
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 100 || !player.isOnline()) {
                    this.cancel();
                    return;
                }
                Location loc = player.getLocation().add(0, 5, 0);
                loc.getWorld().spawnParticle(Particle.CLOUD, loc, 50, 2, 0.1, 2, 0.01);
                
                if (ticks % 10 == 0) {
                    for (Entity e : player.getNearbyEntities(20, 10, 20)) {
                        if (e instanceof LivingEntity le && !le.equals(player)) {
                            le.getWorld().strikeLightning(le.getLocation());
                        }
                    }
                }
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    // --- WIND ABILITIES ---
    private void executeWind1(Player player) {
        setCooldown(player, 1, 25);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 7)); // Speed 8
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 200 || !player.isOnline()) {
                    this.cancel();
                    return;
                }
                player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation(), 5, 0.1, 0.1, 0.1, 0.01);
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    private void executeWind2(Player player) {
        setCooldown(player, 2, 180);
        Vector dir = player.getLocation().getDirection().normalize();
        for (int i = 0; i < 15; i++) {
            final int dist = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                Location pLoc = player.getLocation().add(dir.clone().multiply(dist));
                pLoc.getWorld().spawnParticle(Particle.CLOUD, pLoc, 50, 1, 1, 1, 0.1);
                for (Entity e : pLoc.getWorld().getNearbyEntities(pLoc, 2, 2, 2)) {
                    if (!e.equals(player)) {
                        e.setVelocity(new Vector(0, 10, 0).add(dir.clone().multiply(5)));
                    }
                }
            }, i * 2L);
        }
    }

    // --- ENDER ABILITIES ---
    private void executeEnder1(Player player) {
        setCooldown(player, 1, 60); 
        for (int i = 0; i < 15; i++) {
            Enderman enderman = (Enderman) player.getWorld().spawnEntity(player.getLocation(), EntityType.ENDERMAN);
            enderman.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 200, 2)); // Res 3
            enderman.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, 1)); // Str 2
            Bukkit.getScheduler().runTaskLater(plugin, enderman::remove, 200L);
            
            // AI to attack nearby
            new org.bukkit.scheduler.BukkitRunnable() {
                @Override
                public void run() {
                    if (enderman.isDead() || !enderman.isValid()) {
                        this.cancel();
                        return;
                    }
                    for (Entity e : enderman.getNearbyEntities(25, 25, 25)) {
                        if (e instanceof LivingEntity le && !le.equals(player) && !(le instanceof Enderman)) {
                            enderman.setTarget(le);
                            break;
                        }
                    }
                }
            }.runTaskTimer(plugin, 0, 20);
        }
    }

    private void executeEnder2(Player player) {
        setCooldown(player, 2, 420);
        Location center = player.getLocation();
        int radius = 12; // Slightly smaller for performance and playability
        
        // Store original blocks to restore later
        Map<Location, org.bukkit.block.data.BlockData> originalBlocks = new HashMap<>();
        List<Location> domainLocations = new ArrayList<>();
        
        // Create the physical domain
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    double distance = Math.sqrt(x*x + y*y + z*z);
                    if (distance > radius - 1 && distance <= radius) {
                        Location loc = center.clone().add(x, y, z);
                        if (loc.getBlock().getType() != Material.AIR) {
                            originalBlocks.put(loc.clone(), loc.getBlock().getBlockData());
                        }
                        loc.getBlock().setType(random.nextBoolean() ? Material.CRYING_OBSIDIAN : Material.BLACK_STAINED_GLASS);
                        activeDomainBlocks.add(loc.clone());
                        domainLocations.add(loc.clone());
                    }
                }
            }
        }

        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 500) { // 25 seconds
                    this.cancel();
                    // Restore blocks
                    for (Location loc : originalBlocks.keySet()) {
                        loc.getBlock().setBlockData(originalBlocks.get(loc));
                    }
                    // Clean up the domain shell (set to air if it wasn't original)
                    for (Location loc : domainLocations) {
                        if (!originalBlocks.containsKey(loc)) {
                            loc.getBlock().setType(Material.AIR);
                        }
                        activeDomainBlocks.remove(loc);
                    }
                    return;
                }
                
                drawSphere(center, radius - 1, Particle.DRAGON_BREATH);
                drawSphere(center, radius - 3, Particle.REVERSE_PORTAL); // Internal end particles
                
                if (player.isOnline()) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 40, 1));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 40, 1));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 40, 1));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1));
                }

                for (Entity e : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
                    if (e instanceof LivingEntity le && !le.equals(player)) {
                        // Check if actually in the sphere
                        if (le.getLocation().distance(center) <= radius) {
                            le.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 40, 1));
                            le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 1));
                            le.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 100, 1));
                            le.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 60, 0, false, false));
                            le.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0, false, false));
                        }
                    }
                }
                ticks += 20;
            }
        }.runTaskTimer(plugin, 0, 20);
    }

    private void drawCircle(Location loc, double radius, Particle particle) {
        for (double t = 0; t < 2 * Math.PI; t += Math.PI / 16) {
            double x = radius * Math.cos(t);
            double z = radius * Math.sin(t);
            loc.getWorld().spawnParticle(particle, loc.clone().add(x, 0, z), 1, 0, 0, 0, 0);
        }
    }

    private void drawSphere(Location center, double radius, Particle particle) {
        for (double i = 0; i <= Math.PI; i += Math.PI / 10) {
            double r = Math.sin(i) * radius;
            double y = Math.cos(i) * radius;
            for (double a = 0; a < Math.PI * 2; a += Math.PI / 10) {
                double x = Math.cos(a) * r;
                double z = Math.sin(a) * r;
                center.getWorld().spawnParticle(particle, center.clone().add(x, y, z), 1, 0, 0, 0, 0);
            }
        }
    }
}
