package yatwinkle.client.feature.command.impl;

import net.minecraft.util.Formatting;
import yatwinkle.client.feature.command.Command;
import yatwinkle.client.service.command.CommandException;
import yatwinkle.client.service.command.Commands;

public class PrefixCommand extends Command {

    public PrefixCommand() {
        super("prefix", "Changes the command prefix", "prefix <new_char>");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            throw new CommandException("Please specify a new prefix character.");
        }

        String newPrefix = args[0];

        if (newPrefix.length() > 2) {
            throw new CommandException("Prefix can consist of a maximum of two characters.");
        }

        Commands.PREFIX = newPrefix;

        info("Command prefix changed to " + Formatting.GREEN + newPrefix + Formatting.RESET + ".");
    }
}
