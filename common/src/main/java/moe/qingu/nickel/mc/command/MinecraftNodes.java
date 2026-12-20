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

package moe.qingu.nickel.mc.command;

import com.google.common.annotations.Beta;
import moe.qingu.nickel.command.Nodes;
import moe.qingu.nickel.command.context.CommandContext;
import moe.qingu.nickel.command.utils.CommandPrinter;
import moe.qingu.nickel.mc.command.builder.command.ClientCommandBuilder;
import moe.qingu.nickel.mc.command.builder.command.ServerCommandBuilder;
import moe.qingu.nickel.command.builder.functional.PrinterNodeBuilder;
import moe.qingu.nickel.mc.command.builder.functional.ForgePermitNodeBuilder;
import moe.qingu.nickel.mc.command.builder.functional.RunCommandNodeBuilder;
import moe.qingu.nickel.mc.command.builder.literal.ForgeLiteralNodeBuilder;
import moe.qingu.nickel.mc.command.builder.literal.ForgeLiteralsNodeBuilder;
import moe.qingu.nickel.command.builder.parameter.FastParameterNodeBuilder;
import moe.qingu.nickel.mc.command.builder.parameter.EntitySelectorNodeBuilder;
import moe.qingu.nickel.mc.command.builder.parameter.ItemStackNodeBuilder;
import moe.qingu.nickel.mc.command.builder.parameter.MinecraftVec3NodeBuilder;
import moe.qingu.nickel.command.builder.parameter.num.NumberNodeBuilder;
import moe.qingu.nickel.command.node.parameter.ParameterNode;
import moe.qingu.nickel.mc.command.node.parameter.forge.EntityEntrySelectorNode;
import moe.qingu.nickel.mc.command.node.parameter.forge.FluidSelectorNode;
import moe.qingu.nickel.mc.command.node.parameter.forge.OreSelectorNode;
import moe.qingu.nickel.command.node.parameter.generic.number.NumberNode;
import moe.qingu.nickel.mc.command.node.parameter.*;
import moe.qingu.nickel.mc.command.node.parameter.nbt.NBTCompoundNode;
import moe.qingu.nickel.mc.command.node.parameter.nbt.NBTPathNode;
import moe.qingu.nickel.mc.command.node.parameter.nbt.NBTTagNode;
import moe.qingu.nickel.mc.command.source.McClientCommandSource;
import moe.qingu.nickel.mc.command.source.McCommandSource;
import moe.qingu.nickel.mc.command.source.McServerCommandSource;
import moe.qingu.nickel.mc.command.source.McSuggestionBackground;
import moe.qingu.nickel.nbt.path.NBTPath;
import moe.qingu.nickel.mc.util.oredict.OreDictionaryEntry;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;
import java.util.function.Predicate;

public class MinecraftNodes<SOURCE extends McCommandSource, BACKGROUND extends McSuggestionBackground> extends Nodes<SOURCE, BACKGROUND> {
    @Override
    @SuppressWarnings("unchecked")
    public <S extends SOURCE, B extends BACKGROUND> MinecraftNodes<S, B> LIMIT() {
        return (MinecraftNodes<S, B>) this;
    }

    // Factory

    @Nonnull
    public <S extends SOURCE,B extends BACKGROUND> PrinterNodeBuilder<S,B,? extends PrinterNodeBuilder<S,B,?>>
    print(@Nonnull final CommandPrinter<? super S> content){
        return new PrinterNodeBuilder.Impl<S,B>().content(content);
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> MinecraftVec3NodeBuilder.BlockPos<S,B> $blockPos(@Nonnull final String name){
        return new MinecraftVec3NodeBuilder.BlockPos<>(name);
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> MinecraftVec3NodeBuilder.BlockPos<S,B> $vec3i(@Nonnull final String name){
        return $blockPos(name);
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> MinecraftVec3NodeBuilder.Vec3d<S,B> $vec3d(@Nonnull final String name){
        return new MinecraftVec3NodeBuilder.Vec3d<>(name);
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> FastParameterNodeBuilder<S,B, Item, ItemSelectorNode<S,B>>
    $item(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,ItemSelectorNode::new);
    }

    @Nonnull
    public final  <S extends SOURCE,B extends BACKGROUND> ItemStackNodeBuilder<S,B> $itemStack(@Nonnull final String name){
        return new ItemStackNodeBuilder<>(name);
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> NumberNodeBuilder<S, B, Integer, NumberNode<Integer,S,B>>
    $itemStack$count(@Nonnull final String itemStackNodeName){
        return this.<S,B>$int(ParameterNode.getInnerParameterName(itemStackNodeName,"count"))
                .min(1)
                .decorate((count,context) ->{
                    context.get(itemStackNodeName, this::$itemStack).setCount(count);
                    return count;
                });
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> NumberNodeBuilder<S, B, Integer,NumberNode<Integer,S,B>>
    $itemStack$meta(@Nonnull final String itemStackNodeName){
        return this.<S,B>$int(ParameterNode.getInnerParameterName(itemStackNodeName,"meta"))
                .min(0)
                .max((int) Short.MAX_VALUE)
                .decorate((meta,context)->{
                    context.get(itemStackNodeName, this::$itemStack).setItemDamage(meta);
                    return meta;
                });
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> FastParameterNodeBuilder<S, B, Block, BlockSelectorNode<S,B>>
    $block(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,BlockSelectorNode::new);
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> FastParameterNodeBuilder<S, B, IBlockState, BlockStateNode<S,B>>
    $blockState(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name, BlockStateNode::new);
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> FastParameterNodeBuilder<S, B, NBTTagCompound, NBTCompoundNode<S,B>>
    $NBT(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,NBTCompoundNode::new);
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> FastParameterNodeBuilder<S, B, NBTBase, NBTTagNode<S, B>>
    $NBTTag(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,NBTTagNode::new);
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> FastParameterNodeBuilder<S, B, NBTPath, NBTPathNode<S,B>>
    $NBTPath(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,NBTPathNode::new);
    }

    // Forge

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> FastParameterNodeBuilder<S, B, EntityEntry, EntityEntrySelectorNode<S,B>>
    $entityEntry(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,EntityEntrySelectorNode::new);
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> FastParameterNodeBuilder<S,B, Fluid, FluidSelectorNode<S,B>>
    $fluid(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,FluidSelectorNode::new);
    }

    @Nonnull
    public final <S extends SOURCE,B extends BACKGROUND> FastParameterNodeBuilder<S,B, OreDictionaryEntry, OreSelectorNode<S,B>>
    $ore(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,OreSelectorNode::new);
    }

    public static class Server<SOURCE extends McServerCommandSource, BACKGROUND extends McSuggestionBackground>
            extends MinecraftNodes<SOURCE, BACKGROUND>{
        public static final Server<McServerCommandSource, McSuggestionBackground> N = new Server<>();

        @Override
        @SuppressWarnings("unchecked")
        public <S extends SOURCE, B extends BACKGROUND> Server<S, B> LIMIT() {
            return (Server<S, B>) this;
        }

        // Factory

        @Nonnull
        public <S extends SOURCE,B extends BACKGROUND> ForgePermitNodeBuilder<S, B> permit(){
            return new ForgePermitNodeBuilder<>();
        }

        @Nonnull
        public <S extends SOURCE,B extends BACKGROUND> ForgePermitNodeBuilder<S, B>
        permit(@Nonnull final Predicate<? super CommandContext<? extends SOURCE>> funcCheckPermission){
            return this.<S, B>permit().require(funcCheckPermission);
        }

        @Nonnull
        @Override
        public <S extends SOURCE,B extends BACKGROUND> ForgeLiteralNodeBuilder<S, B> literal(@Nonnull String name){
            return new ForgeLiteralNodeBuilder<>(name);
        }

        @Nonnull
        @Override
        public <S extends SOURCE, B extends BACKGROUND> ForgeLiteralsNodeBuilder<S, B> literals() {
            return new ForgeLiteralsNodeBuilder<>();
        }

        @Nonnull
        @Override
        public <S extends SOURCE, B extends BACKGROUND>
        ForgeLiteralsNodeBuilder<S, B>.ForgeLiteralsChoiceInnerBuilder literals(@Nonnull final String... names) {
            return this.<S,B>literals().when(names);
        }

        @Nonnull
        public final ServerCommandBuilder command(final @Nonnull String name){
            return new ServerCommandBuilder(name);
        }

        @Nonnull
        @Beta
        public final <S extends SOURCE,B extends BACKGROUND> RunCommandNodeBuilder.Redirect<S,B>
        runCommand(@Nonnull final String commandName){
            return new RunCommandNodeBuilder.Redirect<>(commandName);
        }

        @Nonnull
        @Beta
        public final <S extends SOURCE, B extends BACKGROUND> RunCommandNodeBuilder<S,B> runCommands(){
            return new RunCommandNodeBuilder<>();
        }

        @Nonnull
        public final <S extends SOURCE,B extends BACKGROUND> EntitySelectorNodeBuilder<S,B> $entity(@Nonnull final String name){
            return new EntitySelectorNodeBuilder<S,B>(name).asSingle();
        }

        @Nonnull
        public final <S extends SOURCE,B extends BACKGROUND> EntitySelectorNodeBuilder<S,B>
        $entity(@Nonnull final String name, @Nonnull final Class<? extends Entity> targetClass){
            return new EntitySelectorNodeBuilder<S,B>(name).asSingle().target(targetClass);
        }

        @Nonnull
        public final <S extends SOURCE,B extends BACKGROUND> EntitySelectorNodeBuilder<S,B> $entities(@Nonnull final String name){
            return new EntitySelectorNodeBuilder<>(name);
        }

        @Nonnull
        public final <S extends SOURCE,B extends BACKGROUND> EntitySelectorNodeBuilder<S,B>
        $entities(@Nonnull final String name, @Nonnull final Class<? extends Entity> targetClass){
            return new EntitySelectorNodeBuilder<S,B>(name).target(targetClass);
        }

        @Nonnull
        public final <S extends SOURCE,B extends BACKGROUND> EntitySelectorNodeBuilder<S,B> $player(@Nonnull final String name){
            return $entity(name, EntityPlayer.class);
        }

        @Nonnull
        public final <S extends SOURCE,B extends BACKGROUND> EntitySelectorNodeBuilder<S,B> $players(@Nonnull final String name){
            return $entities(name,EntityPlayer.class);
        }

        @Nonnull
        public final <S extends SOURCE,B extends BACKGROUND> FastParameterNodeBuilder<S, B, World, DimensionNode<S,B>>
        $dimension(@Nonnull final String name){
            return new FastParameterNodeBuilder<>(name,DimensionNode::new);
        }
    }

    @SideOnly(Side.CLIENT)
    public static class Client<SOURCE extends McClientCommandSource, BACKGROUND extends McSuggestionBackground>
            extends MinecraftNodes<SOURCE, BACKGROUND>{
        public static final Client<McClientCommandSource, McSuggestionBackground> N = new Client<>();

        @Override
        @SuppressWarnings("unchecked")
        public <S extends SOURCE, B extends BACKGROUND> Client<S, B> LIMIT() {
            return (Client<S, B>) this;
        }

        // Factory

        @Nonnull
        public final ClientCommandBuilder command(final @Nonnull String name){
            return new ClientCommandBuilder(name);
        }
    }
}
