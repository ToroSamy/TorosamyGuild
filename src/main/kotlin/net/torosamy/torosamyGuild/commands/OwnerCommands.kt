package net.torosamy.torosamyGuild.commands



import net.torosamy.torosamyCore.config.ConfigFile
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyGuild.TorosamyGuild
import net.torosamy.torosamyGuild.api.TorosamyGuildAPI
import net.torosamy.torosamyGuild.pojo.Guild
import net.torosamy.torosamyGuild.type.Color
import net.torosamy.torosamyGuild.utils.ConfigUtil
import org.bukkit.Bukkit
import org.bukkit.Statistic
import org.bukkit.entity.Player
import org.incendo.cloud.annotations.Argument
import org.incendo.cloud.annotations.Command
import org.incendo.cloud.annotations.CommandDescription
import org.incendo.cloud.annotations.Permission

class OwnerCommands {
    @Command("guild create <name>")
    @Permission("torosamyguild.create")
    @CommandDescription("创建公会")
    fun createGuild(player: Player, @Argument("name") name: String) {
        val alreadyGuild = TorosamyGuildAPI.getGuild(player)
        
        if (alreadyGuild != null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.alreadyHasGuild.replace("%guild_prefix%", alreadyGuild.getPrefix())))
            return
        }
        
        if (name.length < ConfigUtil.mainConfig.prefixMinLength) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.prefixTooShort.replace("%guild_name%", name)))
            return
        }
        
        if (name.length > ConfigUtil.mainConfig.prefixMaxLength) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.prefixTooLong.replace("%guild_name%", name)))
            return
        }


        val second = player.getStatistic(Statistic.PLAY_ONE_MINUTE) / 20
        val condition = ConfigUtil.mainConfig.createTimeCondition  * 60 * 60
        
        if(second < condition) {
            val message = ConfigUtil.langConfig.createTimeCondition
                .replace("%time%", ConfigUtil.mainConfig.createTimeCondition.toString())

            player.sendMessage(MessageUtil.component(message))
            return
        }
        
        val guild = Guild(player, name)
        TorosamyGuildAPI.addGuild(guild)
        
        guild.generateConfig().save(
            ConfigFile(TorosamyGuild.plugin, "${guild.getUuid()}.yml", listOf("Guilds")).getFile(false)
        )
        
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.createSuccessful.replace("%guild_prefix%", guild.getPrefix())))
    }

    @Command("guild delete")
    @Permission("torosamyguild.delete")
    @CommandDescription("解散公会")
    fun deleteGuild(player: Player) {
        val guild = TorosamyGuildAPI.getGuild(player)

        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (!guild.isOwner(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isNotGuildOwner))
            return
        }

        val time: Long = (System.currentTimeMillis() - guild.getCreateTime()) / 60000
        val duration: Long = ConfigUtil.mainConfig.deleteGuildCooldown - time
        if (duration > 0) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.deleteCooldown.replace("%duration%",duration.toString())))
            return
        }
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.deleteSuccessful.replace("%guild_prefix%",guild.getPrefix())))

        guild.setEnabled(false)
        TorosamyGuildAPI.deleteGuild(guild)
    }

    @Command("guild accept <player>")
    @Permission("torosamyguild.accept")
    @CommandDescription("同意玩家的加入申请")
    fun acceptApply(player: Player, @Argument("player") applyPlayer: String) {
        if (player.name == applyPlayer) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.interactionSelfError))
            return
        }
        
        val guild = TorosamyGuildAPI.getGuild(player)

        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (!guild.isOwner(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isNotGuildOwner))
            return
        }
        

        if (!guild.applied(applyPlayer)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundApply))
            return
        }

        TorosamyGuildAPI.clearApply(applyPlayer)

        if (!guild.join(applyPlayer)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.alreadyHasGuild.replace("%guild_prefix%",guild.getPrefix())))
            TorosamyGuildAPI.clearApply(player.name)

            return
        }
        
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.acceptApply.replace("%player_name%",applyPlayer)))

        val member = Bukkit.getPlayer(applyPlayer)
        if (member != null && member.isOnline) {
            member.sendMessage(MessageUtil.component(ConfigUtil.langConfig.acceptApply.replace("%player_name%",applyPlayer)))
        }
    }

    @Command("guild deny <player>")
    @Permission("torosamyguild.deny")
    @CommandDescription("拒绝玩家的加入申请")
    fun denyApply(player: Player, @Argument("player") applyPlayer: String) {
        if (player.name == applyPlayer) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.interactionSelfError))
            return
        }
        
        val guild = TorosamyGuildAPI.getGuild(player)

        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (!guild.isOwner(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isNotGuildOwner))
            return
        }


        if (!guild.applied(applyPlayer)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundApply))
            return
        }

        guild.removeApply(player.name)
        
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.denyApply.replace("%player_name%",applyPlayer)))

        val member = Bukkit.getPlayer(applyPlayer)
        if (member != null && member.isOnline) {
            member.sendMessage(MessageUtil.component(ConfigUtil.langConfig.denyApply.replace("%player_name%",applyPlayer)))
        }
    }

    @Command("guild give <player>")
    @Permission("torosamyguild.give")
    @CommandDescription("将公会转让给一名成员")
    fun giveGuild(player: Player, @Argument("player") memberName: String) {
        if (player.name == memberName) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.interactionSelfError))
            return
        }
        
        val guild = TorosamyGuildAPI.getGuild(player)

        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (!guild.isOwner(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isNotGuildOwner))
            return
        }
        
        if (!guild.isMember(memberName)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isNotGuildMember.replace("%player_name%", memberName)))
            return
        }


        if (!guild.give(player, memberName)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.giveResFail))
            return
        }
        
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.giveGuildSuccessful))
    }

    @Command("guild rename <name>")
    @Permission("torosamyguild.rename")
    @CommandDescription("修改公会的名字")
    fun renameGuild(player: Player, @Argument("name") name: String) {
        val guild = TorosamyGuildAPI.getGuild(player)

        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (!guild.isOwner(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isNotGuildOwner))
            return
        }

        if (name.length < ConfigUtil.mainConfig.prefixMinLength) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.prefixTooShort.replace("%guild_name%", name)))
            return
        }
        if (name.length > ConfigUtil.mainConfig.prefixMaxLength) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.prefixTooLong.replace("%guild_name%", name)))
            return
        }
        
        val oldPrefix = guild.getPrefix()
        
        guild.setName(name)
        val newPrefix = guild.getPrefix()
        
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.renameSuccessful
            .replace("%guild_prefix%", oldPrefix)
            .replace("%new_prefix%", newPrefix)
        ))
    }

    @Command("guild color <color>")
    @Permission("torosamyguild.color")
    @CommandDescription("修改公会头衔颜色")
    fun changeGuildColor(player: Player, @Argument("color") colorCode: String) {
        val guild = TorosamyGuildAPI.getGuild(player)

        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (!guild.isOwner(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isNotGuildOwner))
            return
        }
        
        if (colorCode !in enumValues<Color>().map { it.name }) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.colorNotFound))
            return
        }

        guild.setColor(Color.valueOf(colorCode))
        
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.changeColorSuccessful.replace("%guild_prefix%", guild.getPrefix())))
    }


    @Command("guild kick <player>")
    @Permission("torosamyguild.kick")
    @CommandDescription("将玩家踢出公会")
    fun kickPlayer(player: Player, @Argument("player") memberName: String) {
        if (player.name == memberName) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.interactionSelfError))
            return
        }

        val guild = TorosamyGuildAPI.getGuild(player)

        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (!guild.isOwner(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isNotGuildOwner))
            return
        }

        if (!guild.isMember(memberName)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isNotGuildMember.replace("%player_name%", memberName)))
            return
        }

        guild.quit(memberName)
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.kickSuccessful.replace("%player_name%", memberName)))
    }


    @Command("guild check")
    @Permission("torosamyguild.check")
    @CommandDescription("查看所有想要加入公会的玩家")
    fun checkApply(player: Player) {
        val guild = TorosamyGuildAPI.getGuild(player)

        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (!guild.isOwner(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isNotGuildOwner))
            return
        }
        
        val applies = guild.lookApplies()
        
        if (applies.isEmpty()) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.noApplyToShow))
            return
        }

        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.applyList))
        
        applies.forEach { 
            player.sendMessage(" - $it")
        }
    }
}