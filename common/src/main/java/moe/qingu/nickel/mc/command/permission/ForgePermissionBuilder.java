/*
 * Copyright 2026 QGMoe
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * 版权所有 2026 QGMoe
 * 根据Apache许可证第2.0版（“本许可证”）许可；
 * 除非符合本许可证的规定，否则你不得使用此文件。
 * 你可以在此获取本许可证的副本：
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * 除非所适用法律要求或经书面同意，在本许可证下分发的软件是“按原样”分发的，
 * 没有任何形式的担保或条件，不论明示或默示。
 * 请查阅本许可证了解有关本许可证下许可和限制的具体要求。
 * 中文译文来自开放原子开源基金会，非官方译文，如有疑议请以英文原文为准
 */

package moe.qingu.nickel.mc.command.permission;

import moe.qingu.nickel.command.context.CommandContext;
import moe.qingu.nickel.mc.command.source.McCommandSource;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.server.permission.DefaultPermissionLevel;
import net.minecraftforge.server.permission.PermissionAPI;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static moe.qingu.nickel.command.node.functional.PermitNode.*;

public final class ForgePermissionBuilder<P> {
    public static final BiPredicate<MinecraftServer, ICommandSender> PASS_IF_NOT_PLAYER =
            (server, sender) -> !(sender instanceof EntityPlayer);
    public static final BiPredicate<MinecraftServer, ICommandSender> PASS_IF_PLAYER =
            (server, sender) -> sender instanceof EntityPlayer;
    public static final Predicate<CommandContext<? extends McCommandSource>> PASS_IF_NOT_PLAYER_CTX =
            ctx -> !(ctx.source.getSender() instanceof EntityPlayer);
    public static final Predicate<CommandContext<? extends McCommandSource>> PASS_IF_PLAYER_CTX =
            ctx -> ctx.source.getSender() instanceof EntityPlayer;

    private final @Nonnull P p;
    public int requiredPermissionLevel = 0;
    public @Nullable Set<PermissionAPINodeInnerBuilder> requiredPermissions = null;
    public boolean autoRegisterMissingPermissions = false;
    public boolean passIfNotPlayer = true;

    public ForgePermissionBuilder(final @Nonnull P p) {
        this.p = p;
    }

    @Nonnull
    public PermissionAPINodeInnerBuilder require(@Nonnull final String permissionNode){
        final PermissionAPINodeInnerBuilder builder = new PermissionAPINodeInnerBuilder(permissionNode);
        if(this.requiredPermissions == null) this.requiredPermissions = new HashSet<>();
        this.requiredPermissions.add(builder);
        return builder;
    }

    public void doRegisterPermissions(){
        if(!this.autoRegisterMissingPermissions || requiredPermissions == null) return;
        for(@Nonnull PermissionAPINodeInnerBuilder builder:requiredPermissions){
            if(PermissionAPI.getPermissionHandler().getRegisteredNodes().contains(builder.node)) continue;
            PermissionAPI.registerNode(builder.node,builder.level,builder.comment);
        }
    }

    @Nullable
    public BiPredicate<MinecraftServer, ICommandSender> buildPermissionPredicate(){
        if(requiredPermissions != null){
            final Set<String> permissions = requiredPermissions.stream()
                    .map(s -> s.node)
                    .collect(Collectors.toSet());
            final BiPredicate<MinecraftServer,ICommandSender> checkNodePermissions =
                    (server, sender) -> {
                for(final String node:permissions){
                    if(!PermissionAPI.hasPermission((EntityPlayer) sender,node)) return false;
                }
                return true;
            };
            return passIfNotPlayer? PASS_IF_NOT_PLAYER.or(checkNodePermissions):PASS_IF_PLAYER.and(checkNodePermissions);
        }return passIfNotPlayer? null: PASS_IF_PLAYER;
    }

    @Nonnull
    public <SOURCE extends McCommandSource> Predicate<? super CommandContext<? extends SOURCE>> buildPredicateCTX(
            final @Nullable Predicate<? super CommandContext<? extends SOURCE>> base
    ){
        doRegisterPermissions();
        if(base == REJECT_ALL) return REJECT_ALL;
        @Nonnull Predicate<? super CommandContext<? extends SOURCE>> permitFunc = base == null? PERMIT_ALL: base;
        permitFunc = combinePredicates(permitFunc, buildLevelPredicateCTX());
        permitFunc = combinePredicates(permitFunc, buildPermissionPredicateCTX());
        return permitFunc;
    }

    @Nullable
    public <SOURCE extends McCommandSource> Predicate<? super CommandContext<? extends SOURCE>> buildLevelPredicateCTX(){
        if(requiredPermissionLevel <= 0) return null;
        return (ctx) ->
                ctx.source.getSender().canUseCommand(requiredPermissionLevel,ctx.source.getCommand().getName());
    }

    @Nullable
    public <SOURCE extends McCommandSource> Predicate<? super CommandContext<? extends SOURCE>> buildPermissionPredicateCTX(){
        if(requiredPermissions != null){
            final Set<String> permissions = requiredPermissions.stream()
                    .map(s -> s.node)
                    .collect(Collectors.toSet());
            return buildPermitByPermissionsCTX(permissions);
        }else return passIfNotPlayer? null: PASS_IF_PLAYER_CTX;
    }

    @Nonnull
    private <SOURCE extends McCommandSource> Predicate<? super CommandContext<? extends SOURCE>>
    buildPermitByPermissionsCTX(final @Nonnull Set<String> permissions) {
        final Predicate<CommandContext<? extends McCommandSource>> checkNodePermissions = ctx -> {
            for(String node: permissions){
                if(!PermissionAPI.hasPermission((EntityPlayer) ctx.source.getSender(),node)) return false;
            }
            return true;
        };
        return passIfNotPlayer? PASS_IF_NOT_PLAYER_CTX.or(checkNodePermissions):PASS_IF_PLAYER_CTX.and(checkNodePermissions);
    }

    public final class PermissionAPINodeInnerBuilder {
        private final String node;
        private DefaultPermissionLevel level = DefaultPermissionLevel.NONE;
        private String comment = "";

        private PermissionAPINodeInnerBuilder(final @Nonnull String node) {
            this.node = Objects.requireNonNull(node);
        }

        @Nonnull
        public PermissionAPINodeInnerBuilder comment(@Nonnull final String comment){
            this.comment = comment;
            return this;
        }

        @Nonnull
        public PermissionAPINodeInnerBuilder allow(@Nonnull final DefaultPermissionLevel level){
            this.level = level;
            return this;
        }

        @Nonnull
        public P register(){
            PermissionAPI.registerNode(node,level,comment);
            return p;
        }

        @Nonnull
        public P done(){
            return p;
        }
    }
}
