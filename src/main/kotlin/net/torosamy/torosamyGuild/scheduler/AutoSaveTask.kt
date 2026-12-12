package net.torosamy.torosamyGuild.scheduler

import net.torosamy.torosamyGuild.api.TorosamyGuildAPI
import net.torosamy.torosamyGuild.utils.ConfigUtil
import org.bukkit.scheduler.BukkitRunnable

class AutoSaveTask:BukkitRunnable() {
    private var remainTime = ConfigUtil.mainConfig.autoSave.minutes * 60L

    override fun run() {
        if (ConfigUtil.mainConfig.autoSave.enabled) {
            return
        }

        if(remainTime > 0) {
            remainTime--
            return
        }

        remainTime = ConfigUtil.mainConfig.autoSave.minutes * 60L
        TorosamyGuildAPI.saveGuilds()
    }
}