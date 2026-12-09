package com.axalotl.async.common.platform;

import com.mojang.serialization.MapCodec;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;
import org.jspecify.annotations.NonNull;

import java.util.function.Predicate;

public class PlatformPermission {

    public record SourceAware(PermissionSet delegate, CommandSourceStack source) implements PermissionSet {

        @Override
        public boolean hasPermission(@NonNull Permission permission) {
            return delegate.hasPermission(permission);
        }
    }

    private record RequireNode(String node, int level) implements PermissionCheck {

        @Override
        public boolean check(@NonNull PermissionSet permissions) {
            if (permissions instanceof SourceAware sourceAware) {
                return PlatformUtils.hasPermission(sourceAware.source(), node, level);
            }
            return permissions.hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
        }

        @Override
        public @NonNull MapCodec<? extends PermissionCheck> codec() {
            return MapCodec.unit(this);
        }
    }

    public static Predicate<CommandSourceStack> require(String node, int level) {
        return new PermissionProviderCheck<>(new RequireNode(node, level));
    }
}