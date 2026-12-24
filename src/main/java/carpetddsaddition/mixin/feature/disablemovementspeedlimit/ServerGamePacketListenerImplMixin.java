/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 *
 * Movement threshold approach adapted from I'm Fast (26.3/Fabric).
 * https://github.com/Gabriel-Hiss/Im-Fast
 *
 * MIT License
 *
 * Copyright (c) 2024 Gabriel-Hiss
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package carpetddsaddition.mixin.feature.disablemovementspeedlimit;

import carpetddsaddition.generated.DDSRules;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;

// Keep unrelated movement validation and teleport handling intact.
// 仅放宽移动阈值，不修改其他校验和传送逻辑。
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    // The player position handler was extracted in 26.3.
    // 26.3 将玩家位置处理提取至独立方法。
    //#if MC >= 260300
    //$$ @ModifyConstant(method = "handlePlayerPositionChange", constant = @Constant(floatValue = 100.0F), require = 1, allow = 1)
    //#else
    @ModifyConstant(method = "handleMovePlayer", constant = @Constant(floatValue = 100.0F), require = 1, allow = 1)
    //#endif
    private float carpetDDSAddition$playerSpeed(float original) {
        return DDSRules.disableMovementSpeedLimit() ? Float.MAX_VALUE : original;
    }

    //#if MC >= 260300
    //$$ @ModifyConstant(method = "handlePlayerPositionChange", constant = @Constant(floatValue = 300.0F), require = 1, allow = 1)
    //#else
    @ModifyConstant(method = "handleMovePlayer", constant = @Constant(floatValue = 300.0F), require = 1, allow = 1)
    //#endif
    private float carpetDDSAddition$elytraSpeed(float original) {
        return DDSRules.disableMovementSpeedLimit() ? Float.MAX_VALUE : original;
    }

    @ModifyConstant(method = "handleMoveVehicle", constant = @Constant(doubleValue = 100.0), require = 1, allow = 1)
    private double carpetDDSAddition$vehicleSpeed(double original) {
        return DDSRules.disableMovementSpeedLimit() ? Double.MAX_VALUE : original;
    }

    // Restrict legacy discrepancy hooks to the residual-distance check, not collision or floating boxes.
    // 旧版偏差注入仅限定于残余位移判定，避免修改碰撞箱或悬空检测。
    //#if MC >= 260300
    //$$ @ModifyConstant(method = "handlePlayerPositionChange", constant = @Constant(doubleValue = 0.0625), require = 1, allow = 1)
    //#else
    @ModifyConstant(method = "handleMovePlayer", constant = @Constant(doubleValue = 0.0625),
            slice = @Slice(from = @At(value = "CONSTANT", args = "doubleValue=-0.5"),
                    to = @At(value = "CONSTANT", args = "stringValue={} moved wrongly!")),
            require = 1, allow = 1)
    //#endif
    private double carpetDDSAddition$playerDiscrepancy(double original) {
        return DDSRules.disableMovementSpeedLimit() ? Double.MAX_VALUE : original;
    }

    //#if MC >= 260300
    //$$ // Preserve the tested 26.3 vehicle discrepancy hook.
    //$$ // 保留已实测通过的 26.3 载具位置偏差注入点。
    //$$ @ModifyConstant(method = "handleMoveVehicle", constant = @Constant(doubleValue = 0.0625, ordinal = 0), require = 1, allow = 1)
    //#else
    // The discrepancy threshold is the first 0.0625 after the actual vehicle move.
    // 载具实际移动后的第一个 0.0625 是偏差阈值，避开移动前后的碰撞箱常量。
    @ModifyConstant(method = "handleMoveVehicle", constant = @Constant(doubleValue = 0.0625, ordinal = 0),
            slice = @Slice(from = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V",
                    shift = At.Shift.AFTER)),
            require = 1, allow = 1)
    //#endif
    private double carpetDDSAddition$vehicleDiscrepancy(double original) {
        return DDSRules.disableMovementSpeedLimit() ? Double.MAX_VALUE : original;
    }
}
