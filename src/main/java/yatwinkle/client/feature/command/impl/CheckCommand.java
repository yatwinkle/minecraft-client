package yatwinkle.client.feature.command.impl;

import yatwinkle.client.feature.command.Command;
import yatwinkle.client.helper.IMinecraftLogger;
import yatwinkle.client.helper.timer.Timer;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.Objects;

public class CheckCommand extends Command implements IMinecraftLogger {

    private volatile boolean running = false;
    private Thread checkThread = null;

    public CheckCommand() {
        super("check", "Check players from file", ".check start <file> <time> | .check stop");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            info("Usage: " + getSyntax());
            return;
        }

        String mode = args[0].toLowerCase();

        if (mode.equals("stop")) {
            if (running) {
                running = false;
                if (checkThread != null && checkThread.isAlive()) {
                    checkThread.interrupt();
                }
                info("Check stopped.");
            } else {
                error("No check running.");
            }
            return;
        }

        if (mode.equals("start")) {
            if (args.length < 3) {
                info("Usage: .check start <filename> <time>");
                return;
            }

            if (running) {
                error("Check is already running! Use .check stop");
                return;
            }

            String fileName = args[1];
            if (!fileName.contains(".")) {
                fileName += ".txt";
            }

            float delay;
            try {
                delay = Float.parseFloat(args[2]);
            } catch (NumberFormatException e) {
                error("Invalid time format. Example: 1.5");
                return;
            }

            String desktopPath = System.getProperty("user.home") + File.separator + "Desktop";
            File file = new File(desktopPath, fileName);

            if (!file.exists()) {
                error("File not found on Desktop: " + fileName);
                return;
            }

            final File targetFile = file;
            final float finalDelay = delay;

            running = true;
            checkThread = new Thread(() -> {
                try (BufferedReader br = new BufferedReader(new FileReader(targetFile))) {
                    String line;
                    int count = 0;
                    Timer timer = new Timer();

                    info("Starting check for " + targetFile.getName() + " with delay " + finalDelay + "s...");

                    while (running && (line = br.readLine()) != null) {
                        String nick = line.trim();
                        if (nick.isEmpty()) continue;

                        if (client.player != null) {
                            Objects.requireNonNull(client.getNetworkHandler()).sendChatCommand("sfind " + nick);
                            count++;
                        }

                        timer.reset();
                        while (running && !timer.hasReached(finalDelay * 1000)) {
                            try {
                                Thread.sleep(50);
                            } catch (InterruptedException e) {
                                running = false;
                                break;
                            }
                        }
                    }
                    if (running) {
                        info("Check finished. Processed " + count + " nicks.");
                    }
                } catch (Exception e) {
                    error("Error executing check: " + e.getMessage());
                } finally {
                    running = false;
                }
            });
            checkThread.start();
            return;
        }

        info("Usage: " + getSyntax());
    }
}
