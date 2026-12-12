package net.torosamy.torosamyGuild.commands


import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.event.HoverEvent
import net.milkbowl.vault.economy.EconomyResponse
import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyGuild.TorosamyGuild
import net.torosamy.torosamyGuild.api.TorosamyGuildAPI
import net.torosamy.torosamyGuild.pojo.Guild
import net.torosamy.torosamyGuild.pojo.GuildGUI
import net.torosamy.torosamyGuild.utils.ConfigUtil
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.incendo.cloud.annotations.Argument
import org.incendo.cloud.annotations.Command
import org.incendo.cloud.annotations.CommandDescription
import org.incendo.cloud.annotations.Permission

class PlayerCommands {
    @Command("guild join <name>")
    @Permission("torosamyguild.join")
    @CommandDescription("申请加入公会")
    fun applyJoinGuild(player: Player, @Argument("name") name: String) {
        val playerGuild = TorosamyGuildAPI.getGuild(player)
        
        if (playerGuild != null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.alreadyHasGuild.replace("%guild_prefix%", playerGuild.getPrefix())))
            return
        }

        val guild = TorosamyGuildAPI.getGuild(name)
        
        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (guild.applied(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.applyRepeat))
            return
        }

        guild.apply(player.name)
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.applySuccessful.replace("%guild_prefix%", guild.getPrefix())))
    }


    @Command("guild quit")
    @Permission("torosamyguild.quit")
    @CommandDescription("退出公会")
    fun quitGuild(player: Player) {
        val guild = TorosamyGuildAPI.getGuild(player)
        
        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (guild.isOwner(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isGuildOwner.replace("%guild_prefix%", guild.getPrefix())))
            return
        }

        guild.quit(player.name)
    }


    @Command("guild help")
    @Permission("torosamyguild.help")
    @CommandDescription("显示公会使用帮助")
    fun help(sender: CommandSender) {
        ConfigUtil.langConfig.commandHelp.forEach {
            sender.sendMessage(MessageUtil.component(it)) 
        }
    }

    @Command("guild donate <amount>")
    @Permission("torosamyguild.donate")
    @CommandDescription("给自己的公会捐赠积分")
    fun donateScoreDouble(player: Player, @Argument("amount") amount: Double) {
        if(amount <= 0) {
            return
        }
        
        val guild = TorosamyGuildAPI.getGuild(player)
        
        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (TorosamyGuild.economy.getBalance(player) < amount) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.scoreNoEnough))
            return
        }
        val response = TorosamyGuild.economy.withdrawPlayer(player, amount)
        
        if (response.type == EconomyResponse.ResponseType.FAILURE) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.scoreNoEnough))
            return
        }

        guild.donate(player.name, amount)
        
        player.sendMessage(MessageUtil.component(
                ConfigUtil.langConfig.donateSuccessful
                    .replace("%score%", amount.toString())
                    .replace("%guild_prefix%", guild.getPrefix())
        ))
    }

    @Command("guild open <name>")
    @Permission("torosamyguild.open")
    @CommandDescription("打开公会展示菜单")
    fun openGuildGUI(player: Player, @Argument("name") name: String) {
        val guild = TorosamyGuildAPI.getGuild(name)
        
        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }
        
        player.openInventory(GuildGUI(guild, player).inventory)
    }


    @Command("guild apply")
    @Permission("torosamyguild.apply")
    @CommandDescription("显示自己所有的加入申请")
    fun showAllApply(player: Player) {
        val guild = TorosamyGuildAPI.getGuild(player)
        
        if (guild != null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.alreadyHasGuild.replace("%guild_prefix%",guild.getPrefix())))
            TorosamyGuildAPI.clearApply(player.name)
            
            return
        }
        
        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.applyList))
        
        val guilds = TorosamyGuildAPI.getGuildsApplied(player)
        
        for (it in guilds) {
            player.sendMessage(MessageUtil.component(it.getPrefix()))
        }
    }

    @Command("guild cancel <name>")
    @Permission("torosamyguild.cancel")
    @CommandDescription("取消加入公会")
    fun cancelApply(player: Player, @Argument("name") name: String) {
        val playerGuild = TorosamyGuildAPI.getGuild(player)

        if (playerGuild != null) {
            TorosamyGuildAPI.clearApply(player.name)
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.alreadyHasGuild.replace("%guild_prefix%", playerGuild.getPrefix())))
            return
        }

        val guild = TorosamyGuildAPI.getGuild(name)

        if (guild == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundGuild))
            return
        }

        if (!guild.applied(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundApply))
            return
        }

        if (!guild.removeApply(player.name)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.notFoundApply))
            return
        }

        player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.cancelApplySuccessful.replace("%guild_prefix%", guild.getPrefix())))
    }
    
    @Command("guild rank")
    @Permission("torosamyguild.rank")
    @CommandDescription("显示公会排行榜")
    fun defaultGuildRank(player: Player) {
        guildRank(player, 1)
    }
    
    @Command("guild rank <page>")
    @Permission("torosamyguild.rank")
    @CommandDescription("显示公会排行榜")
    fun guildRank(player: Player, @Argument("page") page: Int) {
        val guilds = TorosamyGuildAPI.updateRank()
        
        if (guilds.isEmpty()) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.topUpdating))
            return
        }
        val pageSize = ConfigUtil.mainConfig.maxPageShow
        
        val startIndex = TorosamyCoreAPI.getStartIndex(guilds.size, pageSize, page)

        val endIndex = TorosamyCoreAPI.getEndIndex(guilds.size, pageSize, page)

        val totalPage = TorosamyCoreAPI.getTotalPage(guilds.size, pageSize)

        if (page !in 1..totalPage || startIndex == -1 || endIndex == -1) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.pageError))
            return
        }

        val nextPage = if (page + 1 > totalPage) totalPage else page + 1

        ConfigUtil.langConfig.topHeader.forEach {
            val message = it
                .replace("%update_time%", MessageUtil.pareTimestamp(TorosamyGuildAPI.getLastUpdateRankTimestamp()))
                .replace("%now_page%", page.toString())
                .replace("%total_page%", totalPage.toString())
                .replace("%next_page%", nextPage.toString())

            player.sendMessage(MessageUtil.component(message))
        }

        for (i in startIndex until endIndex) {
            if (i >= guilds.size) {
                break
            }

            val guild: Guild = guilds[i]

            val component = MessageUtil.component((i + 1).toString() + ". " + guild.getPrefix())
                .hoverEvent(HoverEvent.showText(MessageUtil.component(ConfigUtil.langConfig.clickOpenMenu)))
                .clickEvent(ClickEvent.runCommand("/guild open " + guild.getName()))

            player.sendMessage(component)
        }

        ConfigUtil.langConfig.topFooter.forEach {
            val message = it
                .replace("%update_time%", MessageUtil.pareTimestamp(TorosamyGuildAPI.getLastUpdateRankTimestamp()))
                .replace("%now_page%", page.toString())
                .replace("%total_page%", totalPage.toString())
                .replace("%next_page%", nextPage.toString())
            player.sendMessage(MessageUtil.component(message))
        }
        
        
    }
}