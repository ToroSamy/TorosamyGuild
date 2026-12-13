package net.torosamy.torosamyGuild.papi

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import net.torosamy.torosamyGuild.TorosamyGuild
import net.torosamy.torosamyGuild.api.TorosamyGuildAPI
import net.torosamy.torosamyGuild.type.Color
import net.torosamy.torosamyGuild.utils.ConfigUtil
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

class TorosamyGuildHolder : PlaceholderExpansion() {
    override fun getIdentifier(): String {
        return "guild"
    }

    override fun getAuthor(): String {
        return "Torosamy"
    }

    override fun getVersion(): String {
        return TorosamyGuild.plugin.description.version
    }

    override fun onRequest(player: OfflinePlayer?, params: String): String? {
        if ("prefix" == params) {
            val guild = TorosamyGuildAPI.getGuild((player as Player))
                ?: return TorosamyGuildAPI.getDefaultPrefix()

            return guild.getPrefix()
        }
        
        if ("name" == params) {
            val guild = TorosamyGuildAPI.getGuild((player as Player))
                ?: return ConfigUtil.mainConfig.noGuildHolder

            return guild.getName()
        }

        val split = params.split("_")
        if (split.size != 2) {
            return null
        }
        val guild = TorosamyGuildAPI.getGuild(split[0]) ?: return null

        if ("prefix" == split[1]) {
            return guild.getPrefix()
        }
        if ("owner" == split[1]) {
            return guild.getOwner()
        }
        if ("uuid" == split[1]) {
            return guild.getUuid()
        }
        if ("residence" == split[1]) {
            if (guild.getResidence() == "") {
                return ConfigUtil.langConfig.noResHolder;
            }
            return guild.getResidence();
        }
        if ("score" == split[1]) {
            return guild.getScore().toString()
        }
        if ("color" == split[1]) {
            return guild.getColor().color
        }
        if ("create-time" == split[1]) {
            return guild.getCreateTime().toString()
        }
        if ("level" == split[1]) {
            return guild.getLevel().toString()
        }


        return null
    }

    override fun onPlaceholderRequest(player: Player?, params: String): String? {
        return onRequest(player, params)
    }
}