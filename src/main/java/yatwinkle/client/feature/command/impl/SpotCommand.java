package yatwinkle.client.feature.command.impl;

import yatwinkle.ClientMain;
import yatwinkle.client.feature.command.Command;
import yatwinkle.client.helper.IMinecraftLogger;

public class SpotCommand extends Command implements IMinecraftLogger {

    public SpotCommand() {
        super("spot", "Manage spots", ".spot <x> <y> <z> | clear", "gps", "way", "wp");
    }

    @Override
    public void execute(String[] args) {
        if (args.length == 0) {
            info("Usage: " + getSyntax());
            return;
        }

        if (args[0].equalsIgnoreCase("clear")) {
            ClientMain.instance().spots().clear();
            info("All spots removed.");
            return;
        }

        if (args.length < 3) {
            info("Invalid coordinates. Usage: " + getSyntax());
            return;
        }

        try {
            double x = Double.parseDouble(args[0]);
            double y = Double.parseDouble(args[1]);
            double z = Double.parseDouble(args[2]);

            ClientMain.instance().spots().add(x, y, z);
            info(String.format("Spot added at %.1f %.1f %.1f", x, y, z));

        } catch (NumberFormatException e) {
            error("Invalid number format.");
        }
    }
}
