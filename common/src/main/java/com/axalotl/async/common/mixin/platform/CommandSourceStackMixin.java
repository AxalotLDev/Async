package com.axalotl.async.common.mixin.platform;

import com.axalotl.async.common.platform.PlatformPermission;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CommandSourceStack.class)
public abstract class CommandSourceStackMixin {

    @Inject(method = "permissions", at = @At("RETURN"), cancellable = true)
    private void makeSourceAware(CallbackInfoReturnable<PermissionSet> cir) {
        PermissionSet permissions = cir.getReturnValue();
        if (!(permissions instanceof PlatformPermission.SourceAware)) {
            cir.setReturnValue(new PlatformPermission.SourceAware(permissions, (CommandSourceStack) (Object) this));
        }
    }
}