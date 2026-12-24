package top.solar.anticheat.module;

import lombok.RequiredArgsConstructor;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@RequiredArgsConstructor
public final class ModuleLoader {
    private final Logger logger;
    private final Deque<Module> enabled = new ArrayDeque<>();

    public boolean enable(final List<Module> modules) {
        for (final Module module : modules) {
            try {
                module.enable();
                this.enabled.push(module);
            } catch (final Exception exception) {
                this.logger.log(Level.SEVERE, "Failed to enable " + module.getClass().getSimpleName(), exception);
                this.disable();
                return false;
            }
        }

        return true;
    }

    public void disable() {
        while (!this.enabled.isEmpty()) {
            final Module module = this.enabled.pop();

            try {
                module.disable();
            } catch (final Exception exception) {
                this.logger.log(Level.WARNING, "Failed to disable " + module.getClass().getSimpleName(), exception);
            }
        }
    }
}
