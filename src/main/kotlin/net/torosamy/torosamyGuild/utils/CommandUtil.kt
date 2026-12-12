package net.torosamy.torosamyGuild.utils

import net.torosamy.torosamyCore.commands.CommandManager
import net.torosamy.torosamyGuild.TorosamyGuild
import net.torosamy.torosamyGuild.commands.AdminCommands
import net.torosamy.torosamyGuild.commands.OwnerCommands
import net.torosamy.torosamyGuild.commands.PlayerCommands
import net.torosamy.torosamyGuild.commands.ResCommands

object CommandUtil {
    private val commanderManager: CommandManager = CommandManager(TorosamyGuild.plugin)

    val ADMIN_COMMANDS: AdminCommands = AdminCommands();
    val PLAYER_COMMANDS: PlayerCommands = PlayerCommands();
    val OWNER_COMMANDS: OwnerCommands = OwnerCommands();
    val RES_COMMANDS: ResCommands = ResCommands();

    fun registerCommand() {
        commanderManager.annotationParser.parse(ADMIN_COMMANDS)
        commanderManager.annotationParser.parse(PLAYER_COMMANDS)
        commanderManager.annotationParser.parse(OWNER_COMMANDS)
        commanderManager.annotationParser.parse(RES_COMMANDS)
    }
}