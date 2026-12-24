package top.solar.api;

import lombok.experimental.UtilityClass;
import top.solar.api.exception.SolarNotLoadedException;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Static access to a running Solar. Do not shade this package, or your copy will never be provided.
 */
@UtilityClass
public class SolarApiAccessor {
    private final List<Runnable> CALLBACKS = new ArrayList<>();
    private SolarApi api;

    public synchronized WeakReference<SolarApi> access() throws SolarNotLoadedException {
        if (api == null) throw new SolarNotLoadedException();

        return new WeakReference<>(api);
    }

    /**
     * Runs the callback once Solar is enabled, or immediately if it already is.
     */
    public void registerEnableCallback(final Runnable callback) {
        synchronized (SolarApiAccessor.class) {
            if (api == null) {
                CALLBACKS.add(callback);
                return;
            }
        }

        callback.run();
    }

    /**
     * Internal, called by Solar once it is enabled.
     */
    public void provide(final SolarApi provided) {
        final List<Runnable> callbacks;

        synchronized (SolarApiAccessor.class) {
            if (api != null) throw new IllegalStateException("The Solar API is already provided");

            api = provided;
            callbacks = new ArrayList<>(CALLBACKS);
            CALLBACKS.clear();
        }

        for (final Runnable callback : callbacks) {
            try {
                callback.run();
            } catch (final Throwable throwable) {
                Logger.getLogger("Solar").log(Level.WARNING, "An API enable callback failed", throwable);
            }
        }
    }

    /**
     * Internal, called by Solar when it is disabled.
     */
    public synchronized void revoke() {
        api = null;
        CALLBACKS.clear();
    }
}
