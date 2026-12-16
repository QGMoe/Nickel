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

package moe.qingu.nickel.command.builder.literal;

import moe.qingu.nickel.command.builder.NoSplitNodeBuilder;
import moe.qingu.nickel.command.builder.functional.SmartSplitNodeBuilder;
import moe.qingu.nickel.command.context.CommandContext;
import moe.qingu.nickel.command.node.literal.LiteralNode;

import javax.annotation.Nonnull;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

import static moe.qingu.nickel.command.node.functional.PermitNode.*;

/**
 * @author QiguaiAAAA
 */
public class LiteralNodeBuilder<SOURCE, BACKGROUND, SELF extends LiteralNodeBuilder<SOURCE, BACKGROUND, SELF>>
        extends NoSplitNodeBuilder<SOURCE, BACKGROUND, LiteralNode<SOURCE, BACKGROUND>, SELF> {
    @SuppressWarnings("deprecation")
    protected static final BiConsumer<LiteralNodeBuilder<?,?,?>,
            SmartSplitNodeBuilder.Inner<Object,Object,LiteralNodeBuilder<?,?,?>>> ON_SMART_DONE =
            (self, smart) -> self.bakedChildNode = smart.build();

    private final @Nonnull String name;
    protected Predicate<? super CommandContext<? extends SOURCE>> funcCheckPermission = PERMIT_ALL;

    public LiteralNodeBuilder(@Nonnull final String name) {
        this.name = name.trim();
        if(this.name.contains(" ") || this.name.isEmpty()) throw new IllegalArgumentException();
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF require(@Nonnull final Predicate<? super CommandContext<? extends SOURCE>> funcCheckPermission) {
        if(this.funcCheckPermission == REJECT_ALL) return (SELF) this;
        this.funcCheckPermission = combinePredicates(this.funcCheckPermission,funcCheckPermission);
        return (SELF) this;
    }

    @SuppressWarnings({"unchecked"})
    @Nonnull
    public SmartSplitNodeBuilder.Inner<SOURCE, BACKGROUND, SELF> smart(){
        return new SmartSplitNodeBuilder.Inner<>((SELF) this,
                (BiConsumer<SELF,? super SmartSplitNodeBuilder.Inner<SOURCE,BACKGROUND,SELF>>) ON_SMART_DONE);
    }

    @Nonnull
    @Override
    public LiteralNode<SOURCE, BACKGROUND> build() {
        final LiteralNode<SOURCE, BACKGROUND> node = new LiteralNode<>(name);
        node.setChecker(buildPermitPredicate());
        node.setChildNode(buildChildNode());
        return node;
    }

    // PROTECT AREA

    @Nonnull
    protected Predicate<? super CommandContext<? extends SOURCE>> buildPermitPredicate(){
        return funcCheckPermission;
    }

    @Nonnull
    protected static <S> Predicate<? super CommandContext<? extends S>> combinePredicates(
            @Nonnull final Predicate<? super CommandContext<? extends S>> current,
            @Nonnull final Predicate<? super CommandContext<? extends S>> toBeCombined){
        return current == PERMIT_ALL?toBeCombined: ctx-> current.test(ctx) && toBeCombined.test(ctx);
    }

    public static final class Impl<S, B> extends LiteralNodeBuilder<S, B, Impl<S, B>>{
        public Impl(@Nonnull final String name) {
            super(name);
        }
    }
}
