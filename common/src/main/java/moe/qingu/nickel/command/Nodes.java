/*
 * Copyright 2025 QiguaiAAAA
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
 * 版权所有 2025 QiguaiAAAA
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

package moe.qingu.nickel.command;

import moe.qingu.nickel.command.builder.parameter.EnumNodeBuilder;
import moe.qingu.nickel.command.node.parameter.generic.StringNode;
import moe.qingu.nickel.command.node.parameter.minecraft.*;
import moe.qingu.nickel.command.node.parameter.minecraft.nbt.NBTCompoundNode;
import moe.qingu.nickel.command.node.parameter.minecraft.nbt.NBTPathNode;
import moe.qingu.nickel.command.node.parameter.minecraft.nbt.NBTTagNode;
import moe.qingu.nickel.command.source.McServerCommandSource;
import moe.qingu.nickel.command.source.McSuggestionBackground;
import moe.qingu.nickel.nbt.path.NBTPath;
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
import moe.qingu.nickel.command.builder.execute.CommandExecutor;
import moe.qingu.nickel.command.builder.execute.ExecuteNodeBuilder;
import moe.qingu.nickel.command.builder.execute.RelayExecuteNodeBuilder;
import moe.qingu.nickel.command.builder.functional.ForEachNodeBuilder;
import moe.qingu.nickel.command.builder.functional.PermitNodeBuilder;
import moe.qingu.nickel.command.builder.functional.RunCommandNodeBuilder;
import moe.qingu.nickel.command.builder.functional.SmartSplitNodeBuilder;
import moe.qingu.nickel.command.builder.literal.LiteralNodeBuilder;
import moe.qingu.nickel.command.builder.literal.LiteralsNodeBuilder;
import moe.qingu.nickel.command.builder.parameter.FastParameterNodeBuilder;
import moe.qingu.nickel.command.builder.parameter.StringNodeBuilder;
import moe.qingu.nickel.command.builder.parameter.minecraft.EntitySelectorNodeBuilder;
import moe.qingu.nickel.command.builder.parameter.minecraft.ItemStackNodeBuilder;
import moe.qingu.nickel.command.builder.parameter.minecraft.MinecraftVec3NodeBuilder;
import moe.qingu.nickel.command.builder.parameter.num.NumberNodeBuilder;
import moe.qingu.nickel.command.node.parameter.ParameterNode;
import moe.qingu.nickel.command.node.parameter.forge.EntityEntrySelectorNode;
import moe.qingu.nickel.command.node.parameter.forge.FluidSelectorNode;
import moe.qingu.nickel.command.node.parameter.forge.OreSelectorNode;
import moe.qingu.nickel.command.node.parameter.generic.BooleanNode;
import moe.qingu.nickel.command.node.parameter.generic.UUIDNode;
import moe.qingu.nickel.command.node.parameter.generic.number.NumberNode;
import moe.qingu.nickel.util.oredict.OreDictionaryEntry;

import javax.annotation.Nonnull;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

/**
 * @author QiguaiAAAA
 */
@SuppressWarnings("unused")
public final class Nodes {

    private Nodes(){}

    @Nonnull
    public static <S,B,FROM extends Iterable<TO>,TO> ForEachNodeBuilder<S,B,FROM,TO> forEach(@Nonnull final String contextToForEach){
        return new ForEachNodeBuilder<>(contextToForEach);
    }

    @Nonnull
    public static <S,B,FROM extends Iterable<TO>,TO> ForEachNodeBuilder<S,B,FROM,TO> forEach(@Nonnull final String contextToForEach,
                                                                                             @Nonnull final Class<? extends ParameterNode<FROM,? super S,? super B>> nodeClass){
        return new ForEachNodeBuilder<>(contextToForEach);
    }

    @Nonnull
    public static <S,B> SmartSplitNodeBuilder.Outer<S,B> smart(){
        return new SmartSplitNodeBuilder.Outer<>();
    }

    @Nonnull
    public static <S,B> PermitNodeBuilder.Impl<S,B> permit(){
        return new PermitNodeBuilder.Impl<>();
    }

    @Nonnull
    public static <S,B> LiteralsNodeBuilder<S,B> literals(){
        return new LiteralsNodeBuilder<>();
    }

    @Nonnull
    public static <S,B> LiteralsNodeBuilder<S,B>.LiteralsChoiceInnerBuilder literals(@Nonnull final String... names){
        return new LiteralsNodeBuilder<S,B>().when(names);
    }

    @Nonnull
    public static <S,B> LiteralNodeBuilder<S,B> literal(@Nonnull String name){
        return new LiteralNodeBuilder<>(name);
    }

    @Nonnull
    public static <S,B> ExecuteNodeBuilder.Impl<S,B> execute(){
        return new ExecuteNodeBuilder.Impl<>();
    }

    @Nonnull
    public static <S,B> ExecuteNodeBuilder.Impl<S,B> execute(@Nonnull final CommandExecutor<? super S> func){
        return Nodes.<S,B>execute().run(func);
    }

    @Nonnull
    public static <S extends McServerCommandSource,B extends McSuggestionBackground> RunCommandNodeBuilder.Redirect<S,B>
    runCommand(@Nonnull final String commandName){
        return new RunCommandNodeBuilder.Redirect<S,B>(commandName);
    }

    @Nonnull
    public static <S extends McServerCommandSource, B extends McSuggestionBackground> RunCommandNodeBuilder<S,B> runCommands(){
        return new RunCommandNodeBuilder<>();
    }

    @Nonnull
    public static <S,B> RelayExecuteNodeBuilder<S,B> relay(){
        return new RelayExecuteNodeBuilder<>();
    }

    @Nonnull
    public static <S,B> RelayExecuteNodeBuilder<S,B> relay(@Nonnull final CommandExecutor<? super S> func){
        return Nodes.<S,B>relay().run(func);
    }

    @Nonnull
    public static <S,B> RelayExecuteNodeBuilder<S,B> relay(@Nonnull final CommandExecutor<? super S> func,
                                                           @Nonnull final CommandExecutor<? super S> funcAfter){
        return Nodes.<S,B>relay().run(func).after(funcAfter);
    }

    @Nonnull
    public static <S,B,N extends Number> NumberNodeBuilder<S,B,N,NumberNode<N,S,B>> $number(@Nonnull final String name, @Nonnull NumberType<N> type){
        return type.create(name);
    }

    @Nonnull
    public static <S,B> NumberNodeBuilder<S,B,Integer,NumberNode<Integer,S,B>> $int(@Nonnull final String name){
        return NumberType.INTEGER.create(name);
    }

    @Nonnull
    public static <S,B> NumberNodeBuilder<S,B,BigInteger,NumberNode<BigInteger,S,B>> $bigint(@Nonnull final String name){
        return NumberType.BIG_INTEGER.create(name);
    }

    @Nonnull
    public static <S,B> NumberNodeBuilder<S,B,BigDecimal,NumberNode<BigDecimal,S,B>> $decimal(@Nonnull final String name){
        return NumberType.BIG_DECIMAL.create(name);
    }

    @Nonnull
    public static <S,B> NumberNodeBuilder<S,B,Double,NumberNode<Double,S,B>> $double(@Nonnull final String name){
        return NumberType.DOUBLE.create(name);
    }

    @Nonnull
    public static <S,B> NumberNodeBuilder<S,B,Long,NumberNode<Long,S,B>> $long(@Nonnull final String name){
        return NumberType.LONG.create(name);
    }

    @Nonnull
    public static <S,B> FastParameterNodeBuilder<S,B,Boolean, BooleanNode<S,B>> $bool(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,BooleanNode::new);
    }

    @Nonnull
    public static <S,B> StringNodeBuilder<S,B> $string(@Nonnull final String name){
        return new StringNodeBuilder<>(name);
    }

    @Nonnull
    public static <S,B> StringNodeBuilder<S,B> $token(@Nonnull final String name){
        return new StringNodeBuilder<S,B>(name)
                .mode(StringNode.Mode.TOKEN);
    }

    @Nonnull
    public static <S,B> StringNodeBuilder<S,B> $greed(@Nonnull final String name){
        return new StringNodeBuilder<S,B>(name)
                .mode(StringNode.Mode.GREED);
    }

    @Nonnull
    public static <S,B,E extends Enum<E>> EnumNodeBuilder<S,B,E> $enum(@Nonnull final String name, @Nonnull final Class<E> cls){
        return new EnumNodeBuilder<>(name,cls);
    }

    @Nonnull
    public static <S,B> FastParameterNodeBuilder<S,B,UUID, UUIDNode<S,B>> $uuid(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,UUIDNode::new);
    }

    // Minecraft

    @Nonnull
    public static MinecraftVec3NodeBuilder.BlockPos $blockPos(@Nonnull final String name){
        return new MinecraftVec3NodeBuilder.BlockPos(name);
    }

    @Nonnull
    public static MinecraftVec3NodeBuilder.BlockPos $vec3i(@Nonnull final String name){
        return $blockPos(name);
    }

    @Nonnull
    public static MinecraftVec3NodeBuilder.Vec3d $vec3d(@Nonnull final String name){
        return new MinecraftVec3NodeBuilder.Vec3d(name);
    }

    @Nonnull
    public static FastParameterNodeBuilder<Item, ItemSelectorNode> $item(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,ItemSelectorNode::new);
    }

    @Nonnull
    public static ItemStackNodeBuilder $itemStack(@Nonnull final String name){
        return new ItemStackNodeBuilder(name);
    }

    @Nonnull
    public static NumberNodeBuilder<Integer,NumberNode<Integer>> $itemStack$count(@Nonnull final String itemStackNodeName){
        return $int(ParameterNode.getInnerParameterName(itemStackNodeName,"count"))
                .min(1)
                .decorate((count,context) ->{
                    context.get(itemStackNodeName,ItemStackNode.class).setCount(count);
                    return count;
                });
    }

    @Nonnull
    public static NumberNodeBuilder<Integer,NumberNode<Integer>> $itemStack$meta(@Nonnull final String itemStackNodeName){
        return $int(ParameterNode.getInnerParameterName(itemStackNodeName,"meta"))
                .min(0)
                .max((int) Short.MAX_VALUE)
                .decorate((meta,context)->{
                    context.get(itemStackNodeName,ItemStackNode.class).setItemDamage(meta);
                    return meta;
                });
    }

    @Nonnull
    public static FastParameterNodeBuilder<Block, BlockSelectorNode> $block(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,BlockSelectorNode::new);
    }

    @Nonnull
    public static FastParameterNodeBuilder<IBlockState, BlockStateNode> $blockState(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name, BlockStateNode::new);
    }

    @Nonnull
    public static EntitySelectorNodeBuilder $entity(@Nonnull final String name){
        return new EntitySelectorNodeBuilder(name).asSingle();
    }

    @Nonnull
    public static EntitySelectorNodeBuilder $entity(@Nonnull final String name, @Nonnull final Class<? extends Entity> targetClass){
        return new EntitySelectorNodeBuilder(name).asSingle().target(targetClass);
    }

    @Nonnull
    public static EntitySelectorNodeBuilder $entities(@Nonnull final String name){
        return new EntitySelectorNodeBuilder(name);
    }

    @Nonnull
    public static EntitySelectorNodeBuilder $entities(@Nonnull final String name, @Nonnull final Class<? extends Entity> targetClass){
        return new EntitySelectorNodeBuilder(name).target(targetClass);
    }

    @Nonnull
    public static EntitySelectorNodeBuilder $player(@Nonnull final String name){
        return $entity(name,EntityPlayer.class);
    }

    @Nonnull
    public static EntitySelectorNodeBuilder $players(@Nonnull final String name){
        return $entities(name,EntityPlayer.class);
    }

    @Nonnull
    public static FastParameterNodeBuilder<World, DimensionNode> $dimension(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,DimensionNode::new);
    }

    @Nonnull
    public static FastParameterNodeBuilder<NBTTagCompound, NBTCompoundNode> $NBT(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,NBTCompoundNode::new);
    }

    @Nonnull
    public static FastParameterNodeBuilder<NBTBase, NBTTagNode> $NBTTag(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,NBTTagNode::new);
    }

    @Nonnull
    public static FastParameterNodeBuilder<NBTPath, NBTPathNode> $NBTPath(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,NBTPathNode::new);
    }

    // Forge

    @Nonnull
    public static FastParameterNodeBuilder<EntityEntry, EntityEntrySelectorNode> $entityEntry(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,EntityEntrySelectorNode::new);
    }

    @Nonnull
    public static FastParameterNodeBuilder<Fluid, FluidSelectorNode> $fluid(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,FluidSelectorNode::new);
    }

    @Nonnull
    public static FastParameterNodeBuilder<OreDictionaryEntry, OreSelectorNode> $ore(@Nonnull final String name){
        return new FastParameterNodeBuilder<>(name,OreSelectorNode::new);
    }
}
