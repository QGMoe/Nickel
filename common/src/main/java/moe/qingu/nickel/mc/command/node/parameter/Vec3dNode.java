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

package moe.qingu.nickel.mc.command.node.parameter;

import com.google.common.collect.Lists;
import moe.qingu.nickel.command.exception.NickelException;
import moe.qingu.nickel.command.node.ICommandNode;
import moe.qingu.nickel.command.utils.OptionalMode;
import moe.qingu.nickel.mc.command.exception.NickelRawMCException;
import moe.qingu.nickel.mc.command.source.McCommandSource;
import moe.qingu.nickel.mc.command.source.McSuggestionBackground;
import moe.qingu.nickel.command.suggestor.TokenizeSuggestor;
import moe.qingu.nickel.command.suggestor.Suggestor;
import net.minecraft.command.CommandBase;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import moe.qingu.nickel.command.context.CommandContext;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/**
 * @author QiguaiAAAA
 */
public class Vec3dNode<S extends McCommandSource, B extends McSuggestionBackground> extends MinecraftVec3Node<Vec3d, S, B> {
    public static final DefaultParser<Vec3d, McCommandSource> DEFAULT_PARSER =
            (node, context) -> context.source.getSender().getPositionVector();

    public static final Suggestor<Vec3d, McCommandSource, McSuggestionBackground> DEFAULT_SUGGESTOR = TokenizeSuggestor.of(3,
            (args, context) -> {
                final List<String> suggests = Lists.newArrayList("~");
                if(context.background.getTargetPos() == null){
                    final Vec3d pos = context.source.getSender().getPositionVector();
                    switch (args.length){
                        case 1:
                            suggests.add(String.valueOf(pos.x));
                            break;
                        case 2:
                            suggests.add(String.valueOf(pos.y));
                            break;
                        case 3:
                            suggests.add(String.valueOf(pos.z));
                            break;
                        default:return Collections.emptyList();
                    }
                }else {
                    final Vec3i pos = context.background.getTargetPos();
                    switch (args.length){
                        case 1:
                            suggests.add(String.valueOf(pos.getX()));
                            break;
                        case 2:
                            suggests.add(String.valueOf(pos.getY()));
                            break;
                        case 3:
                            suggests.add(String.valueOf(pos.getZ()));
                            break;
                        default:return Collections.emptyList();
                    }
                }
                return suggests;
            });

    public Vec3dNode(@Nonnull final String name,
                     @Nonnull final OptionalMode optional,
                     @Nullable final ICommandNode<? super S,? super B> child,
                     @Nullable final String localizedName,
                     @Nullable final String comment) {
        super(name, optional, child, localizedName, comment);
        setDefaultParser(DEFAULT_PARSER);
        setSuggestProvider(DEFAULT_SUGGESTOR);
    }

    @Override
    public int getTokenCount() {
        return 3;
    }

    @Nonnull
    @Override
    public Class<Vec3d> getTypeClass() {
        return Vec3d.class;
    }

    @Nonnull
    @Override
    public String getTypeTranslationKey() {
        return "nickel.command.parameter.minecraft.vector3d";
    }

    @Override
    @Nonnull
    public Vec3d parse(@Nonnull final String[] args, @Nonnull final CommandContext<? extends S> context) throws NickelException {
        final Vec3d pos = context.source.getSender().getPositionVector();
        final CommandBase.CoordinateArg[] coors = new CommandBase.CoordinateArg[3];
        for (int i=0;i<3;i++){
            final double base;
            switch (i){
                case 0:
                    base = pos.x;
                    break;
                case 1:
                    base = pos.y;
                    break;
                default:
                    base = pos.z;
            }
            try {
                coors[i] = CommandBase.parseCoordinate(base,args[i],doCenterBlock);
            } catch (final @Nonnull NumberInvalidException e) {
                throw new NickelRawMCException(e);
            }
        }
        return new Vec3d(coors[0].getResult(),coors[1].getResult(),coors[2].getResult());
    }
}
