package carpetddsaddition.mixin.feature.crafterrecipelock;

import org.spongepowered.asm.mixin.Mixin;

//#if MC >= 12004
//$$ import net.minecraft.core.FrontAndTop;
//$$ import net.minecraft.world.level.block.CrafterBlock;
//$$ import net.minecraft.world.level.block.state.properties.EnumProperty;
//$$ import org.spongepowered.asm.mixin.gen.Accessor;
//#else
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 12004
//$$ // Exposes the crafter orientation property for recipe-lock visuals.
//$$ // 为配方锁定显示提供合成器朝向属性。
//$$ @Mixin(CrafterBlock.class)
//$$ public interface CrafterBlockOrientationAccessor {
//$$     @Accessor("ORIENTATION")
//$$     static EnumProperty<FrontAndTop> dds$getOrientation() { throw new AssertionError(); }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.CrafterBlockOrientationTarget")
public interface CrafterBlockOrientationAccessor {}
//#endif