package net.torosamy.torosamyGuild



import net.milkbowl.vault.economy.Economy
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyGuild.api.TorosamyGuildAPI
import net.torosamy.torosamyGuild.papi.TorosamyGuildHolder
import net.torosamy.torosamyGuild.scheduler.AutoSaveTask
import net.torosamy.torosamyGuild.utils.*
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin

class TorosamyGuild : JavaPlugin() {
    companion object {
        private val placeholder = TorosamyGuildHolder()
        lateinit var plugin: TorosamyGuild
            private set
        lateinit var economy: Economy
            private set
    }
    override fun onEnable() {
        plugin = this
        registerEconomy()
        ListenerUtil.registerListener()
        CommandUtil.registerCommand()
        ConfigUtil.initConfig()
        ConfigUtil.reloadConfig()

        placeholder.register()
        TorosamyGuildAPI.loadGuilds()

        AutoSaveTask().runTaskTimer(plugin, 0L, 20L)


        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a插件 &eTorosamyGuild &a成功开启喵~"))
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a作者 &eTorosamy|yweiyang"))
    }

    override fun onDisable() {
        placeholder.unregister()
        ConfigUtil.saveConfig()
        TorosamyGuildAPI.saveGuilds()

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c插件 &eTorosamyGuild &c成功关闭喵~"))
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c作者 &eTorosamy|yweiyang"))
    }

    private fun registerEconomy() {
        val registration = server.servicesManager.getRegistration(Economy::class.java) ?: return

        economy = registration.provider
    }
}