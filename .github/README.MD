# Solar
Solar is a modified version of AntiHaxerman, designed to add additional functionality and packetevents support.

Check out Tecnio's work here: https://github.com/Tecnio/antihaxerman

## License
This project is licensed under MIT (the same license that AHM used at the time of this project being made).

## Compiling
Please keep in mind you will need to use Java 21 or higher to build Solar!

Use the `build` Gradle task to build Solar. The build will be located in `build/libs` as `Solar.jar`.

## Modules
- `api` has the public interfaces and events in `top.solar.api`. It must not depend on `plugin`.
- `plugin` is Solar itself in `top.solar.anticheat`, and implements the API.

## API
The build also creates `build/libs/Solar-api.jar`, which only contains `top.solar.api`. Add it to your plugin as `compileOnly`, do not shade it, and put `depend: [Solar]` (or `softdepend`) in your `plugin.yml`.

Keep the hook in its own class, so that your plugin still loads when Solar is missing:

```java
public final class SolarHook {
    public static void init() {
        SolarApiAccessor.registerEnableCallback(() -> {
            try {
                final SolarApi api = SolarApiAccessor.access().get();
                if (api == null) return;

                api.events().repository().registerListener(MitigationEvent.class, event -> {
                    if (event.check().type() == CheckType.MOVEMENT && isDashing(event.user().uuid())) event.cancelled(true);
                });
            } catch (final SolarNotLoadedException exception) {
                exception.printStackTrace();
            }
        });
    }
}
```

Check events are called on the player's netty thread. Use the Bukkit scheduler before touching the world.
