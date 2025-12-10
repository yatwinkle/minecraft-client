package yatwinkle.client.feature.command.impl;

import net.minecraft.util.Formatting;
import yatwinkle.ClientMain;
import yatwinkle.client.feature.command.Command;
import yatwinkle.client.feature.module.Module;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class PanicCommand extends Command {

    public PanicCommand() {
        super("panic", "Disables all active modules.", "panic [category]");
    }

    @Override
    public void execute(String[] args) {
        Collection<Module> modules = ClientMain.instance().modules().getAll();
        int count = 0;

        if (args.length == 0) {
            for (Module module : modules) {
                if (module.isActive()) {
                    module.toggle();
                    count++;
                }
            }

            info("Disabled " + Formatting.RED + count + Formatting.RESET + " active modules.");
        } else {
            String categoryName = args[0];
            boolean foundCategory = false;

            for (Module module : modules) {
                String modCategory = module.getCategory().getDisplayName();

                if (modCategory.equalsIgnoreCase(categoryName)) {
                    foundCategory = true;
                    if (module.isActive()) {
                        module.toggle();
                        count++;
                    }
                }
            }

            if (!foundCategory) {
                error("Category '" + categoryName + "' not found.");
            } else {
                info("Disabled " + Formatting.RED + count + Formatting.RESET + " modules in category " + categoryName + ".");
            }
        }
    }

    @Override
    public List<String> suggest(String[] args) {
        if (args.length == 1) {
            String partial = args[0].toLowerCase();
            return ClientMain.instance().modules().getAll().stream()
                    .map(m -> m.getCategory().toString())
                    .distinct()
                    .filter(cat -> cat.toLowerCase().startsWith(partial))
                    .collect(Collectors.toList());
        }

        return super.suggest(args);
    }
}
