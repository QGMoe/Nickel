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

package moe.qingu.nickel.command.builder.functional;

import moe.qingu.nickel.command.builder.ISmartNodeBuilder;
import moe.qingu.nickel.command.claim.ClaimResult;
import moe.qingu.nickel.command.exception.NickelTrailingException;
import moe.qingu.nickel.command.node.StemNode;
import moe.qingu.nickel.reader.InputReader;
import moe.qingu.nickel.command.claim.Claimer;
import moe.qingu.nickel.command.builder.INodeBuilder;
import moe.qingu.nickel.command.utils.CommandLogic;
import moe.qingu.nickel.command.node.ICommandNode;
import moe.qingu.nickel.command.node.ISmartNode;
import moe.qingu.nickel.command.node.functional.SmartSplitNode;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import static moe.qingu.nickel.command.Nodes.N;

/**
 * {@link SmartSplitNode}的构建器
 * @author QiguaiAAAA
 */
public abstract class SmartSplitNodeBuilder<SOURCE, BACKGROUND, SELF extends SmartSplitNodeBuilder<SOURCE, BACKGROUND, SELF>> {

    public static final CommandLogic<Object> DEFAULT_EXECUTE_FUNC_CHECKER = ctx -> {
        if(!ctx.input.isRemainingEmpty()){
            assert ctx.getCurrentBranch() != null;
            throw new NickelTrailingException(ctx.getCurrentBranch());
        }
    };
    private static final Claimer<Object> USE_CHILD_CLAIM = ctx -> ClaimResult.NO;

    private final List<ChoiceBuilder<?>> smarts = new ArrayList<>();
    private INodeBuilder<? super SOURCE,? super BACKGROUND, ? extends ICommandNode<? super SOURCE,? super BACKGROUND>> defaultBuilder;

    private SmartSplitNodeBuilder(){}

    /**
     * 向{@link SmartSplitNode}添加下一个智能节点
     * @param builder 智能节点的构建器
     * @return 一个 {@link SmartChoiceBuilder}。
     * 该构建器没有实现 {@link INodeBuilder<>}，以防止不小心将该构建器直接连接到父构建器的下方。也就是说，下方的写法是不允许的：
     * <blockquote><pre> then(smart().then(一个构建器)) </pre></blockquote>
     * 请在构建完这个子节点后调用 {@link SmartChoiceBuilder#done()} 方法以返回 {@link SmartSplitNodeBuilder}。即：
     * <blockquote><pre> then(smart().then(一个构建器).done()) </pre></blockquote>
     * @param <T> 添加个节点类型，必须是 {@link ISmartNode} 的实现类
     */
    @Nonnull
    public <T extends ISmartNode<? super SOURCE,? super BACKGROUND>>
    SmartChoiceBuilder<T> append(@Nonnull final ISmartNodeBuilder<? super SOURCE,? super BACKGROUND, T> builder){
        final SmartChoiceBuilder<T> b = new SmartChoiceBuilder<>(Objects.requireNonNull(builder));
        smarts.add(b);
        return b;
    }

    @Nonnull
    public <T extends ICommandNode<? super SOURCE,? super BACKGROUND>>
    CommonChoiceBuilder<T> append(@Nonnull final INodeBuilder<? super SOURCE,? super BACKGROUND, T> builder){
        final CommonChoiceBuilder<T> b = new CommonChoiceBuilder<>(Objects.requireNonNull(builder));
        smarts.add(b);
        return b;
    }

    /**
     * 定义当{@link SmartSplitNode} 的所有智能节点匹配失败时，默认运行的逻辑。
     * 该方法会将默认节点设置为一个执行节点，并覆盖在此之前执行的 {@link #fallback(INodeBuilder)} 定义的构建器。
     * @param func 默认运行的逻辑。
     * @return {@link SmartSplitNodeBuilder}自身
     */
    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF execute(@Nonnull final CommandLogic<? super SOURCE> func){
        defaultBuilder = N.execute(DEFAULT_EXECUTE_FUNC_CHECKER.then(func));
        return (SELF) this;
    }

    /**
     * 定义当{@link SmartSplitNode} 的所有智能节点匹配失败时，默认的子节点，可以是任意 {@link ICommandNode} 的构建器 {@link INodeBuilder}。
     * 该方法会覆盖在此之前执行的 {@link #execute(CommandLogic)}
     * @param node 默认子节点的构建器
     * @return {@link SmartSplitNodeBuilder}自身
     */
    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF fallback(@Nonnull final INodeBuilder<? super SOURCE,? super BACKGROUND,
            ? extends ICommandNode<? super SOURCE,? super BACKGROUND>> node){
        defaultBuilder = node;
        return (SELF) this;
    }

    @Nonnull
    public SmartSplitNode<SOURCE, BACKGROUND> build() {
        final List<SmartSplitNode.Choice<SOURCE, BACKGROUND>> nodeList =
                smarts.stream()
                        .map(ChoiceBuilder::build)
                        .collect(Collectors.toList());
        return new SmartSplitNode<>(nodeList ,defaultBuilder != null? defaultBuilder.build(): null);
    }

    private static final class WrapperClaimer<S> implements Claimer<S>{

        private final @Nonnull ISmartNode<? super S,?> node;

        private WrapperClaimer(final @Nonnull ISmartNode<? super S, ?> node) {
            this.node = node;
        }

        @Nonnull
        @Override
        public ClaimResult claim(@Nonnull final InputReader<? extends S> input) {
            return node.claim(input);
        }

        @Nonnull
        @Override
        public ClaimResult judge(@Nonnull final InputReader<? extends S> input) {
            return node.claim(input);
        }
    }

    private abstract class ChoiceBuilder<T extends ICommandNode<? super SOURCE,? super BACKGROUND>>{
        private final @Nonnull INodeBuilder<? super SOURCE,? super BACKGROUND, T> child;
        Claimer<? super SOURCE> checker;

        private ChoiceBuilder(@Nonnull INodeBuilder<? super SOURCE, ? super BACKGROUND, T> child) {
            this.child = child;
        }

        @Nonnull
        private SmartSplitNode.Choice<SOURCE, BACKGROUND> build() {
            final @Nonnull ICommandNode<? super SOURCE,? super BACKGROUND> t = Objects.requireNonNull(child).build();
            @Nullable Claimer<? super SOURCE> claimer;

            if(checker == USE_CHILD_CLAIM){
                if(t instanceof ISmartNode<?,?>) claimer = null;
                else if(t instanceof StemNode<?,?>) claimer = compileClaimer((StemNode<? super SOURCE, ? super BACKGROUND>) t);
                else throw new IllegalArgumentException(t.getClass() + " isn't a smart node or a stem node!");
            }else claimer = checker;

            if(t instanceof ISmartNode) return new SmartSplitNode.Choice<>
                    ((ISmartNode<? super SOURCE, ? super BACKGROUND>) t, claimer);
            else return new SmartSplitNode.Choice<>(t, claimer);
        }

        private Claimer<? super SOURCE> compileClaimer(final @Nonnull StemNode<? super SOURCE,? super BACKGROUND> node){
            @Nonnull StemNode<? super SOURCE,? super BACKGROUND> parent;
            @Nullable ICommandNode<? super SOURCE, ? super BACKGROUND> child = node;
            do {
                if(child instanceof ISmartNode<?,?>)
                    return new WrapperClaimer<>((ISmartNode<? super SOURCE, ? super BACKGROUND>) child);
                else if(child instanceof StemNode<?,?>){
                    parent = (StemNode<? super SOURCE, ? super BACKGROUND>) child;
                    if(parent.isRouter())
                        throw new IllegalArgumentException("Can't go through dumb router node while compiling claimer for "+node.getClass());
                } else break;
            } while ((child = parent.getChildNode()) != null);
            throw new IllegalArgumentException("Can't find ISmartNode when compiling claimer for "+node.getClass());
        }
    }

    public final class CommonChoiceBuilder<T extends ICommandNode<? super SOURCE,? super BACKGROUND>> extends ChoiceBuilder<T> {

        private CommonChoiceBuilder(@Nonnull final INodeBuilder<? super SOURCE,? super BACKGROUND, T> nodeBuilder){
            super(nodeBuilder);
        }

        /**
         * 设置当前智能节点的匹配函数。
         * @see ISmartNode#claim(InputReader)
         * @param checker 一个匹配函数，用于智能分支节点根据尚未解析的参数和命令上下文匹配当前节点
         * @return {@link SmartSplitNodeBuilder} 自身
         */
        @Nonnull
        @SuppressWarnings("unchecked")
        public SELF claimIf(@Nonnull final Claimer<? super SOURCE> checker){
            this.checker = Objects.requireNonNull(checker);
            return (SELF) SmartSplitNodeBuilder.this;
        }

        @Nonnull
        @SuppressWarnings("unchecked")
        public SELF claimByChild(){
            this.checker = USE_CHILD_CLAIM;
            return (SELF) SmartSplitNodeBuilder.this;
        }
    }

    public final class SmartChoiceBuilder<T extends ISmartNode<? super SOURCE,? super BACKGROUND>> extends ChoiceBuilder<T> {

        private SmartChoiceBuilder(@Nonnull final INodeBuilder<? super SOURCE,? super BACKGROUND, T> nodeBuilder){
            super(nodeBuilder);
        }

        /**
         * 设置当前智能节点的匹配函数。
         * @see ISmartNode#claim(InputReader)
         * @param checker 一个匹配函数，用于智能分支节点根据尚未解析的参数和命令上下文匹配当前节点
         * @return {@link SmartSplitNodeBuilder} 自身
         */
        @Nonnull
        @SuppressWarnings("unchecked")
        public SELF claimIf(@Nullable final Claimer<? super SOURCE> checker){
            this.checker = checker;
            return (SELF) SmartSplitNodeBuilder.this;
        }

        /**
         * 完成当前子节点的构建，并返回智能分支节点的构建。
         * @return 返回最初的 {@link SmartSplitNodeBuilder} 实例
         */
        @Nonnull
        @SuppressWarnings("unchecked")
        public SELF done(){
            return (SELF) SmartSplitNodeBuilder.this;
        }
    }

    public static final class Outer<S,B> extends SmartSplitNodeBuilder<S,B,Outer<S,B>> implements INodeBuilder<S,B,SmartSplitNode<S,B>>{}

    public static final class Inner<S,B, PARENT> extends SmartSplitNodeBuilder<S,B,Inner<S,B, PARENT>>{

        private final @Nonnull PARENT parentBuilder;
        private final @Nullable BiConsumer<PARENT,? super Inner<S,B, PARENT>> onDone;

        public Inner(@Nonnull final PARENT parentBuilder) {
            this.parentBuilder = parentBuilder;
            onDone=null;
        }

        public Inner(@Nonnull final PARENT parentBuilder,
                     @Nonnull final BiConsumer<PARENT,? super Inner<S,B, PARENT>> onDoneFunc){
            this.parentBuilder = parentBuilder;
            this.onDone = onDoneFunc;
        }

        @Nonnull
        public PARENT done(){
            if(onDone != null) this.onDone.accept(parentBuilder,this);
            return parentBuilder;
        }

        @Deprecated
        @Nonnull
        @Override
        public SmartSplitNode<S,B> build() {
            return super.build();
        }
    }
}
