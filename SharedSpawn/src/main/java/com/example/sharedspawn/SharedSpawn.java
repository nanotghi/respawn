package com.example.sharedspawn;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class SharedSpawn extends JavaPlugin implements Listener {

    // 금 압력판
    private static final Material CHECKPOINT = Material.LIGHT_WEIGHTED_PRESSURE_PLATE;

    private Location spawn;

    @Override
    public void onEnable() {
        spawn = getConfig().getLocation("spawn"); // 저장된 스폰 불러오기
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Location to = e.getTo();
        if (to == null) return;

        // 블록 단위로 움직였을 때만 검사 (성능)
        Location from = e.getFrom();
        if (from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ()) return;

        Block plate = to.getBlock();
        if (plate.getType() != CHECKPOINT) return;

        Location newSpawn = plate.getLocation().add(0.5, 0, 0.5);
        newSpawn.setYaw(to.getYaw());

        // 같은 발판이면 무시
        if (spawn != null
                && spawn.getWorld() != null
                && spawn.getWorld().equals(newSpawn.getWorld())
                && spawn.getBlockX() == newSpawn.getBlockX()
                && spawn.getBlockY() == newSpawn.getBlockY()
                && spawn.getBlockZ() == newSpawn.getBlockZ()) return;

        spawn = newSpawn;
        getConfig().set("spawn", spawn);
        saveConfig();

        getServer().broadcastMessage("§6[체크포인트] §f" + e.getPlayer().getName()
                + "님이 공동 스폰 지점을 갱신했습니다!");
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        if (spawn != null) e.setRespawnLocation(spawn);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("공동스폰초기화")) {
            spawn = null;
            getConfig().set("spawn", null);
            saveConfig();
            sender.sendMessage("공동 스폰 지점을 초기화했습니다.");
            return true;
        }
        return false;
    }
}
