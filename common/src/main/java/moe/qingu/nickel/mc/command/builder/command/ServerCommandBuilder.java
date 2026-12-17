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

package moe.qingu.nickel.mc.command.builder.command;

import moe.qingu.nickel.mc.command.permission.ForgePermissionBuilder;
import moe.qingu.nickel.mc.command.source.McServerCommandSource;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import moe.qingu.nickel.mc.command.node.ServerCommandNode;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

/**
 * @since 0.2.0
 * @author QiguaiAAAA
 */
public class ServerCommandBuilder extends MinecraftCommandBuilder<McServerCommandSource, ServerCommandNode, ServerCommandBuilder> {
    public static final BiPredicate<MinecraftServer, ICommandSender> PERMIT_ALL = (server, sender) -> true;
    public static final BiPredicate<MinecraftServer, ICommandSender> REJECT_ALL = (server, sender) -> false;

    protected @Nonnull BiPredicate<MinecraftServer, ICommandSender> funcPermissionCheck = PERMIT_ALL;
    protected @Nonnull ForgePermissionBuilder<ServerCommandBuilder> builder = new ForgePermissionBuilder<>(this);

    public ServerCommandBuilder(@Nonnull final String name){
        super(name);
    }

    @Nonnull
    public ServerCommandBuilder require(final int requiredPermissionLevel) {
        this.builder.requiredPermissionLevel = requiredPermissionLevel;
        return this;
    }

    @Nonnull
    public ServerCommandBuilder require(@Nonnull final BiPredicate<MinecraftServer,ICommandSender> funcPermissionCheck) {
        if(funcPermissionCheck == REJECT_ALL) this.funcPermissionCheck = REJECT_ALL;
        this.funcPermissionCheck = combinePredicates(this.funcPermissionCheck,funcPermissionCheck);
        return this;
    }

    @Nonnull
    public ForgePermissionBuilder<ServerCommandBuilder>.PermissionAPINodeInnerBuilder require(@Nonnull final String permissionNode){
        return builder.require(permissionNode);
    }

    @Nonnull
    public ServerCommandBuilder registerMissingPermissions(){
        builder.autoRegisterMissingPermissions = true;
        return this;
    }

    @Nonnull
    public ServerCommandBuilder requirePlayer(final boolean needPlayer){
        builder.passIfNotPlayer = !needPlayer;
        return this;
    }

    public void register(@Nonnull final FMLServerStartingEvent event){
        event.registerServerCommand(build());
    }

    @Nonnull
    @Override
    public ServerCommandNode build(){
        builder.doRegisterPermissions();
        final ServerCommandNode command = new ServerCommandNode(name);
        command.setAliases(aliases.stream().distinct().sorted().collect(Collectors.toList()));
        command.setChildNode(buildChildNode());
        command.setCheckPermissionFunction(buildPermitPredicate());
        if(usage != null) command.setUsage(usage);
        command.init();
        return command;
    }

    @Nonnull
    protected BiPredicate<MinecraftServer,ICommandSender> buildPermitPredicate(){
        if(funcPermissionCheck == REJECT_ALL) return REJECT_ALL;
        BiPredicate<MinecraftServer,ICommandSender> permitFunc = funcPermissionCheck;
        if(builder.requiredPermissionLevel>0){
            permitFunc = combinePredicates(permitFunc,buildPermitByLevel());
        }
        permitFunc = combinePredicates(permitFunc, builder.buildPermissionPredicate());
        return permitFunc;
    }

    @Nonnull
    protected BiPredicate<MinecraftServer,ICommandSender> buildPermitByLevel(){
        return (server, sender) ->
                sender.canUseCommand(builder.requiredPermissionLevel,name);
    }

    @Nonnull
    protected static BiPredicate<MinecraftServer,ICommandSender> combinePredicates(@Nonnull final BiPredicate<MinecraftServer,ICommandSender> current,
                                                                                   @Nullable final BiPredicate<MinecraftServer,ICommandSender> toBeCombined){
        if(toBeCombined == null) return current;
        return current == PERMIT_ALL?toBeCombined:current.and(toBeCombined);
    }
}
