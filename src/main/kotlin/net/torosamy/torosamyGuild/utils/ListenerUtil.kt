package net.torosamy.torosamyGuild.utils

import net.torosamy.torosamyGuild.TorosamyGuild
import net.torosamy.torosamyGuild.listener.UpdateListener

object ListenerUtil {
    fun registerListener() {
        TorosamyGuild.plugin.server.pluginManager.registerEvents(UpdateListener(), TorosamyGuild.plugin)
    }
}