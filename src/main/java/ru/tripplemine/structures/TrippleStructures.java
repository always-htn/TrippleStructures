package ru.tripplemine.structures;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.Orientable;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;
import java.util.Random;

public class TrippleStructures extends JavaPlugin implements CommandExecutor {

    private final Random rnd = new Random();

    @Override
    public void onEnable() {
        Objects.requireNonNull(getCommand("buildstructures")).setExecutor(this);
        getLogger().info("TrippleStructures готов! Введите /buildstructures для генерации построек.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("tripplestructures.admin")) return true;

        World w = Bukkit.getWorld("world");
        World end = Bukkit.getWorld("world_the_end");
        if (w == null || end == null) {
            sender.sendMessage(Component.text("§cМир 'world' или 'world_the_end' не найден!"));
            return true;
        }

        // 1. Генерация Старой лесопилки в обычном мире (x: 1500, y: 70, z: -1500)
        buildSawmill(w, 1500, 70, -1500);
        sender.sendMessage(Component.text("§a✔ «Старая лесопилка» построена в мире world! Сундук: 1500, 70, -1500"));

        // 2. Генерация Небесного Ковчега в Энде (x: 2000, y: 315, z: -2000)
        buildSkyArk(end, 2000, 315, -2000);
        sender.sendMessage(Component.text("§b✔ «Небесный Ковчег» построен в мире world_the_end! Якорь: 2000, 315, -2000"));

        if (sender instanceof Player p) {
            p.sendMessage(Component.text("§eЛесопилка: §f/tp 1500 72 -1500 §8| §eКовчег: §f/mv tp world_the_end §eи §f/tp 2000 317 -2000"));
        }
        return true;
    }

    private void buildSawmill(World w, int cx, int cy, int cz) {
        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist <= 10.5) {
                    for (int dy = 0; dy <= 10; dy++) {
                        w.getBlockAt(cx + dx, cy + dy, cz + dz).setType(Material.AIR);
                    }
                    for (int dy = -4; dy <= -2; dy++) {
                        w.getBlockAt(cx + dx, cy + dy, cz + dz).setType(Material.DIRT);
                    }
                    Material floor = (Math.abs(dx) <= 6 && Math.abs(dz) <= 5)
                            ? (rnd.nextBoolean() ? Material.SPRUCE_PLANKS : Material.STRIPPED_SPRUCE_WOOD)
                            : (rnd.nextInt(4) == 0 ? Material.PODZOL : (rnd.nextInt(3) == 0 ? Material.DIRT_PATH : Material.GRASS_BLOCK));
                    w.getBlockAt(cx + dx, cy - 1, cz + dz).setType(floor);
                }
            }
        }

        int[] px = {-6, 0, 6};
        int[] pz = {-5, 5};
        for (int x : px) {
            for (int z : pz) {
                for (int y = 0; y <= 4; y++) {
                    w.getBlockAt(cx + x, cy + y, cz + z).setType(Material.SPRUCE_LOG);
                }
                w.getBlockAt(cx + x, cy, cz + z).getRelative(0, 0, z < 0 ? 1 : -1).setType(Material.LANTERN);
            }
        }

        for (int dx = -5; dx <= 5; dx++) {
            if (dx == 0) continue;
            w.getBlockAt(cx + dx, cy, cz - 5).setType(Material.SPRUCE_PLANKS);
            w.getBlockAt(cx + dx, cy + 1, cz - 5).setType(Material.SPRUCE_FENCE);
            w.getBlockAt(cx + dx, cy + 3, cz - 5).setType(Material.SPRUCE_PLANKS);
        }
        for (int dz = -4; dz <= 4; dz++) {
            w.getBlockAt(cx - 6, cy, cz + dz).setType(Material.SPRUCE_PLANKS);
            w.getBlockAt(cx - 6, cy + 1, cz + dz).setType(Material.SPRUCE_FENCE);
            w.getBlockAt(cx - 6, cy + 3, cz + dz).setType(Material.SPRUCE_PLANKS);
        }

        for (int dz = -6; dz <= 6; dz++) {
            int roofH = 6 - Math.abs(dz) / 2;
            Material roofMat = (Math.abs(dz) % 2 == 0) ? Material.SPRUCE_SLAB : Material.DARK_OAK_SLAB;
            for (int dx = -7; dx <= 7; dx++) {
                w.getBlockAt(cx + dx, cy + roofH, cz + dz).setType(roofMat);
            }
        }

        for (int dx = -4; dx <= -2; dx++) {
            w.getBlockAt(cx + dx, cy, cz + 2).setType(Material.OAK_PLANKS);
            Block log = w.getBlockAt(cx + dx, cy + 1, cz + 2);
            log.setType(Material.STRIPPED_OAK_LOG);
            if (log.getBlockData() instanceof Orientable or) {
                or.setAxis(Axis.X);
                log.setBlockData(or);
            }
        }
        w.getBlockAt(cx - 3, cy + 1, cz + 2).setType(Material.STONECUTTER);

        for (int dz = -2; dz <= 1; dz++) {
            for (int i = 0; i < 3; i++) {
                Block b = w.getBlockAt(cx + 3 + i, cy, cz + dz);
                b.setType(Material.OAK_LOG);
                if (b.getBlockData() instanceof Orientable or) { or.setAxis(Axis.Z); b.setBlockData(or); }
            }
            for (int i = 0; i < 2; i++) {
                Block b = w.getBlockAt(cx + 3 + i, cy + 1, cz + dz);
                b.setType(Material.SPRUCE_LOG);
                if (b.getBlockData() instanceof Orientable or) { or.setAxis(Axis.Z); b.setBlockData(or); }
            }
        }

        w.getBlockAt(cx, cy - 1, cz).setType(Material.CHISELED_STONE_BRICKS);
        w.getBlockAt(cx, cy, cz).setType(Material.CHEST);
    }

    private void buildSkyArk(World w, int cx, int cy, int cz) {
        for (int dz = -12; dz <= 12; dz++) {
            int halfW = Math.max(1, 6 - (int) (Math.pow(dz, 2) / 28.0));
            for (int dx = -halfW; dx <= halfW; dx++) {
                w.getBlockAt(cx + dx, cy - 3, cz + dz).setType(Material.DARK_OAK_PLANKS);
                w.getBlockAt(cx + dx, cy - 2, cz + dz).setType(Material.SPRUCE_PLANKS);
                Material deck = (Math.abs(dx) == halfW || Math.abs(dz) == 12)
                        ? Material.GOLD_BLOCK
                        : (rnd.nextInt(5) == 0 ? Material.STRIPPED_WARPED_HYPHAE : Material.WARPED_PLANKS);
                w.getBlockAt(cx + dx, cy - 1, cz + dz).setType(deck);

                if (Math.abs(dx) == halfW || Math.abs(dz) == 12) {
                    w.getBlockAt(cx + dx, cy, cz + dz).setType(Material.DARK_OAK_FENCE);
                    if (Math.abs(dz) % 4 == 0) {
                        w.getBlockAt(cx + dx, cy + 1, cz + dz).setType(Material.SOUL_LANTERN);
                    }
                }
            }
        }

        for (int i = 1; i <= 5; i++) {
            w.getBlockAt(cx, cy - 1 + i / 2, cz + 12 + i).setType(Material.DARK_OAK_LOG);
        }

        for (int y = 0; y <= 12; y++) {
            w.getBlockAt(cx, cy + y, cz - 4).setType(Material.SPRUCE_LOG);
        }
        for (int y = 4; y <= 10; y++) {
            for (int dx = -4; dx <= 4; dx++) {
                Material sail = (Math.abs(dx) <= 1) ? Material.LIGHT_BLUE_WOOL : Material.WHITE_WOOL;
                w.getBlockAt(cx + dx, cy + y, cz - 3).setType(sail);
            }
        }

        w.getBlockAt(cx, cy - 1, cz).setType(Material.CRYING_OBSIDIAN);
        w.getBlockAt(cx, cy, cz).setType(Material.RESPAWN_ANCHOR);

        w.getBlockAt(cx + 2, cy, cz).setType(Material.CHEST);
        w.getBlockAt(cx - 2, cy, cz).setType(Material.CHEST);
        w.getBlockAt(cx, cy, cz + 2).setType(Material.CHEST);
    }
}
