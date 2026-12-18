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

package moe.qingu.nickel.mc.command.node;

import moe.qingu.nickel.command.node.ICommandNode;
import moe.qingu.nickel.mc.NickelAPIMod;
import moe.qingu.nickel.command.exception.*;
import moe.qingu.nickel.mc.command.source.McServerCommandSource;
import moe.qingu.nickel.mc.command.source.McSuggestionBackground;
import moe.qingu.nickel.reader.InputReader;
import moe.qingu.nickel.command.suggestor.Suggestion;
import moe.qingu.nickel.mc.network.PacketSuggestionReminder;
import moe.qingu.nickel.text.IText;
import moe.qingu.nickel.text.style.TextColor;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import moe.qingu.nickel.mc.command.builder.command.ServerCommandBuilder;
import moe.qingu.nickel.command.context.ExecuteContext;
import moe.qingu.nickel.command.context.SuggestContext;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;

import static moe.qingu.nickel.text.Texts.plain;
import static moe.qingu.nickel.text.Texts.wrap;

/**
 * @author QiguaiAAAA
 */
public class ServerCommandNode extends MinecraftCommandNode<McServerCommandSource> {
    protected BiPredicate<MinecraftServer,ICommandSender> funcCheckPermission = ServerCommandBuilder.PERMIT_ALL;

    public ServerCommandNode(@Nonnull final String name,
                             @Nonnull final List<String> aliases,
                             @Nullable final ICommandNode<? super McServerCommandSource, ? super McSuggestionBackground> childNode) {
        super(name, aliases, childNode);
    }

    public void setCheckPermissionFunction(@Nonnull final BiPredicate<MinecraftServer,ICommandSender> function){
        this.funcCheckPermission = function;
    }

    @Override
    public boolean checkPermission(@Nonnull final MinecraftServer server, @Nonnull final ICommandSender sender) {
        return funcCheckPermission.test(server,sender);
    }

    @Nonnull
    @Override
    public List<String> getTabCompletions(@Nonnull final MinecraftServer server,
                                          @Nonnull final ICommandSender sender,
                                          @Nonnull final String[] args,
                                          @Nullable final BlockPos targetPos) {
        if(childNode == null) return Collections.emptyList();
        final InputReader<McServerCommandSource> input = new InputReader<>(this.name + " " +String.join(" ",args));
        input.skipContents();
        final McServerCommandSource source = new McServerCommandSource(sender, this, server);
        final McSuggestionBackground background = new McSuggestionBackground(targetPos);
        final SuggestContext<McServerCommandSource,McSuggestionBackground> context = new SuggestContext<>(input,source, background);
        final boolean isPlayer = sender instanceof EntityPlayerMP;
        IText msg = null;
        Suggestion suggests = null;
        try {
            suggests = context.enter(childNode);
            if(suggests == null) return Collections.emptyList();
            return suggests.getSuggestions();
        }catch (final @Nonnull NickelException e){
            if(isPlayer) msg = e.getSuggestInfo();
        } catch (final @Nonnull Throwable t) {
            if(isPlayer) msg = plain(Objects.toString(t.getMessage())).color(TextColor.RED);
        }finally {
            if(isPlayer) NickelAPIMod.CHANNEL.sendTo(
                    new PacketSuggestionReminder(msg==null?
                            suggests == null || suggests.getFrom() == null?null: wrap(suggests.getFrom().getDocument())
                                    .color(TextColor.AQUA):
                            msg),(EntityPlayerMP) sender);
        }
        return Collections.emptyList();
    }

    @Override
    public void execute(@Nonnull final MinecraftServer server,
                        @Nonnull final ICommandSender sender,
                        @Nonnull final String[] args) throws CommandException {
        if(childNode == null) return;
        final InputReader<McServerCommandSource> input = new InputReader<>(this.name + " " + String.join(" ",args));
        input.skipContents();
        super.execute(new ExecuteContext<>(input, new McServerCommandSource(sender, this, server)));
    }
}
