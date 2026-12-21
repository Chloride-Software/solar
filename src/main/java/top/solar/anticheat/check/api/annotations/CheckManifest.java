package top.solar.anticheat.check.api.annotations;

import top.solar.anticheat.check.api.enums.CheckState;
import top.solar.anticheat.version.ProtocolSupport;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface CheckManifest {
    String name();

    String type();

    String description();

    CheckState state() default CheckState.STABLE;

    // Whilst -1 it will not decay automatically.
    int decay() default 60;

    int threshold() default 20;

    int maxBuffer() default Integer.MAX_VALUE;

    ProtocolSupport support() default ProtocolSupport.LEGACY;
}