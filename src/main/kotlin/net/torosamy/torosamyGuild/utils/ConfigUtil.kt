package net.torosamy.torosamyGuild.utils

import net.torosamy.torosamyCore.config.Config
import net.torosamy.torosamyCore.config.ConfigFile
import net.torosamy.torosamyGuild.TorosamyGuild
import net.torosamy.torosamyGuild.config.LangConfig
import net.torosamy.torosamyGuild.config.MainConfig

object ConfigUtil {
    private val configs: ArrayList<Config> = ArrayList()

    val mainConfig: MainConfig = MainConfig()
    val langConfig: LangConfig = LangConfig()

    fun initConfig() {
        configs.clear()
        configs.add(Config(mainConfig, ConfigFile(TorosamyGuild.plugin,"config.yml")))
        configs.add(Config(langConfig, ConfigFile(TorosamyGuild.plugin,"lang.yml")))
    }

    fun reloadConfig() {
        for (config in configs) {
            config.load()
        }
    }

    fun saveConfig() {
        for (config in configs) {
            config.save()
        }
    }
}