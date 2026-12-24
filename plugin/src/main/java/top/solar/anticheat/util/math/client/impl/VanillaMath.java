package top.solar.anticheat.util.math.client.impl;

import top.solar.anticheat.util.math.client.ClientMath;
import top.solar.anticheat.util.mcp.MathHelper;

public class VanillaMath implements ClientMath {
    public static float sqrt(float f) {
        return (float) Math.sqrt(f);
    }

    @Override
    public float sin(float value) {
        return MathHelper.sin(value);
    }

    @Override
    public float cos(float value) {
        return MathHelper.cos(value);
    }
}
