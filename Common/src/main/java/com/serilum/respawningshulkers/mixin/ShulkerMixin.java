package com.serilum.respawningshulkers.mixin;

import com.serilum.respawningshulkers.util.Reference;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Shulker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = Shulker.class, priority = 1001)
public class ShulkerMixin {
	@ModifyArg(method = "hitByShulkerBullet()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	public Entity hitByShulkerBullet_tagDuplicate(Entity duplicatedShulker) {
		duplicatedShulker.addTag(Reference.MOD_ID + ".duplicated");
		return duplicatedShulker;
	}
}
