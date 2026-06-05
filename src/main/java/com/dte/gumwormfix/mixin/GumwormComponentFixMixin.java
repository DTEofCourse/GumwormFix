package com.dte.gumwormfix.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.List;

@Mixin(targets = "dev.onyxstudios.cca.api.v3.component.ComponentKey", remap = false)
public class GumwormComponentFixMixin {

    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private void preventGumWormCcaCrash(Object provider, CallbackInfoReturnable<Object> cir) {
        if (provider instanceof Entity entity) {
            if (entity.getClass().getSimpleName().equals("GumWormSegmentEntity")) {
                try {
                    Class<?> componentClass = Class.forName("dev.onyxstudios.cca.api.v3.component.Component");

                    Class<?> powerHolderClass = Class.forName("io.github.apace100.apoli.component.PowerHolderComponent");

                    Object emptyComponent = java.lang.reflect.Proxy.newProxyInstance(
                            powerHolderClass.getClassLoader(),
                            new Class<?>[]{componentClass, powerHolderClass},
                            (proxy, method, args) -> {
                                if (method.getReturnType().equals(List.class)) {
                                    return Collections.emptyList();
                                }
                                if (method.getReturnType().equals(boolean.class)) {
                                    return false;
                                }
                                return null;
                            }
                    );

                    cir.setReturnValue(emptyComponent);

                } catch (ClassNotFoundException e) {
                    cir.setReturnValue(null);
                }
            }
        }
    }
}