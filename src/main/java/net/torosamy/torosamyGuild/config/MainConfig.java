package net.torosamy.torosamyGuild.config;
import net.torosamy.torosamyCore.config.IConfigManage;
import net.torosamy.torosamyCore.menu.MenuItemOption;
import org.bukkit.inventory.ItemStack;

import java.util.List;


public class MainConfig implements IConfigManage {
    public int prefixMaxLength;
    public int prefixMinLength;
    public int deleteGuildCooldown;
    public int createTimeCondition;
    public int maxPageShow;
    public int sortRankCooldown;
    public Double resCostBlock;
    public String noGuildHolder;

    public AutoSave autoSave = new AutoSave();
    public class AutoSave implements IConfigManage {
        public boolean enabled;
        public int minutes;
    }

    public GuildConfig defaultGuildConfig = new GuildConfig();
    public class GuildConfig implements IConfigManage {
        public Double score;
        public String color;
    }

    public MenuButtonConfig guiMemberDonation = new MenuButtonConfig();
    public MenuButtonConfig guiBasicInfo = new MenuButtonConfig();
    public class MenuButtonConfig implements IConfigManage {
        public ItemStack item;
        public MenuItemOption menuOption;
    }
}
