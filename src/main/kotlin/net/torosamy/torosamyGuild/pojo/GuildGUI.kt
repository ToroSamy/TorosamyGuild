package net.torosamy.torosamyGuild.pojo

import me.clip.placeholderapi.PlaceholderAPI
import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.item.meta.ItemLore
import net.torosamy.torosamyCore.menu.MenuHolder
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyGuild.utils.ConfigUtil
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent

class GuildGUI : MenuHolder {
    private val guild: Guild
    private val viewer: Player
    constructor(guild: Guild, viewer: Player) :
        super(guild.getName(), guild.getName(), 9, false) {
        this.guild = guild
        this.viewer = viewer
        initBasicInfo()
        initDonates()
    }

    private fun initDonates() {
        val item = ConfigUtil.mainConfig.guiMemberDonation.item.clone()

        val lore = guild.getDonates()
            .map { (key, value) -> " - &6$key&f: &e$value" }
            .toList()

        ItemLore.getInstance().setValue(item, lore)

        inventory.setItem(ConfigUtil.mainConfig.guiMemberDonation.menuOption.slot, item)
    }

    private fun initBasicInfo() {
        val item = ConfigUtil.mainConfig.guiBasicInfo.item.clone()

        val list = ItemLore.getInstance().getValue(item)
            .map { PlaceholderAPI.setPlaceholders(null, it.replace("GuildName", guild.getName())) }
            .toList()

        ItemLore.getInstance().setValue(item, list)

        inventory.setItem(ConfigUtil.mainConfig.guiBasicInfo.menuOption.slot, item)
    }

    private fun clickBasicInfoItem(event: InventoryClickEvent): Boolean {
        val option = ConfigUtil.mainConfig.guiBasicInfo.menuOption

        if (event.slot != option.slot) return false

        val sourceScripts = if (event.isLeftClick) option.leftScript else option.rightScript

        val scripts = sourceScripts.map {
            it.replace("GuildName", guild.getName())
        }

        val deny = option.denyScript.mapValues { (_, valueList) ->
            valueList.map { it.replace("GuildName", guild.getName()) }
        }

        TorosamyCoreAPI.runScripts(viewer, scripts, deny, option.holder)
        return true
    }

    private fun clickDonationItem(event: InventoryClickEvent): Boolean {
        val option = ConfigUtil.mainConfig.guiMemberDonation.menuOption

        if (event.slot != option.slot) return false

        if (event.isLeftClick) {
            TorosamyCoreAPI.runScripts(viewer, option.leftScript, option.denyScript, option.holder)
            return true
        }

        TorosamyCoreAPI.runScripts(viewer, option.rightScript, option.denyScript, option.holder)
        return true
    }

    override fun handleClick(event: InventoryClickEvent, player: Player) {
        if (clickBasicInfoItem(event)) {
            return
        }

        clickDonationItem(event)
    }

    override fun handleCloseGUI(event: InventoryCloseEvent, player: Player) {
        return
    }
}