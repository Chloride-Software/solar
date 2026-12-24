package top.solar.anticheat.check.api.annotations;

import top.solar.anticheat.check.Category;
import top.solar.anticheat.check.api.enums.CheckState;
import top.solar.anticheat.network.version.ProtocolSupport;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface PartInfo {
    Category category();

    String name();

    String description();

    CheckState state() default CheckState.STABLE;

    boolean timeBased() default false;

    int maxBuffer() default Integer.MAX_VALUE;

    ProtocolSupport support() default ProtocolSupport.LEGACY;
}