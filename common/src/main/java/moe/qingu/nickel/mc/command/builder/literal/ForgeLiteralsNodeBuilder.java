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

package moe.qingu.nickel.mc.command.builder.literal;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import moe.qingu.nickel.command.builder.INodeBuilder;
import moe.qingu.nickel.command.builder.literal.LiteralsNodeBuilder;
import moe.qingu.nickel.command.context.CommandContext;
import moe.qingu.nickel.command.node.ICommandNode;
import moe.qingu.nickel.command.node.functional.PermitNode;
import moe.qingu.nickel.mc.command.permission.ForgePermissionBuilder;
import moe.qingu.nickel.mc.command.source.McServerCommandSource;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.function.Predicate;

/**
 * @author QGMoe
 */
public class ForgeLiteralsNodeBuilder<SOURCE extends McServerCommandSource, BACKGROUND>
        extends LiteralsNodeBuilder<SOURCE, BACKGROUND, ForgeLiteralsNodeBuilder<SOURCE, BACKGROUND>> {
    protected final ForgePermissionBuilder<ForgeLiteralsNodeBuilder<SOURCE, BACKGROUND>> builder = new ForgePermissionBuilder<>(this);
    protected final Reference2ReferenceMap<INodeBuilder<?,?,?>, ForgePermissionBuilder<?>> node2forgeMap = new Reference2ReferenceOpenHashMap<>();

    @Nonnull
    @Override
    public ForgeLiteralsChoiceInnerBuilder when(@Nonnull final String literal) {
        return new ForgeLiteralsChoiceInnerBuilder(literal);
    }

    @Nonnull
    @Override
    public ForgeLiteralsChoiceInnerBuilder when(@Nonnull final String... literals) {
        return new ForgeLiteralsChoiceInnerBuilder(literals);
    }

    @Nonnull
    public ForgeLiteralsNodeBuilder<SOURCE, BACKGROUND> require(final int requiredPermissionLevel) {
        builder.requiredPermissionLevel = requiredPermissionLevel;
        return this;
    }

    @Nonnull
    public ForgePermissionBuilder<ForgeLiteralsNodeBuilder<SOURCE, BACKGROUND>>.PermissionAPINodeInnerBuilder
    require(@Nonnull final String permissionNode){
        return builder.require(permissionNode);
    }

    @Nonnull
    public ForgeLiteralsNodeBuilder<SOURCE, BACKGROUND> requirePlayer(final boolean needPlayer){
        builder.passIfNotPlayer = !needPlayer;
        return this;
    }

    @Nonnull
    public ForgeLiteralsNodeBuilder<SOURCE, BACKGROUND> registerMissingPermissions(){
        builder.autoRegisterMissingPermissions = true;
        return this;
    }

    @Nonnull
    @Override
    protected Reference2ReferenceOpenHashMap<ICommandNode<? super SOURCE, ? super BACKGROUND>,
            Predicate<? super CommandContext<? extends SOURCE>>> buildPermissionMap(
                    final @Nonnull Reference2ReferenceOpenHashMap<INodeBuilder<?, ?, ?>,
                            ICommandNode<? super SOURCE, ? super BACKGROUND>> build2built) {
        this.funcCheckPermission = builder.buildPredicateCTX(this.funcCheckPermission);
        return node2predicateMap.entrySet().stream()
                .map(e -> Triple.of(e.getKey(), e.getValue(), node2forgeMap.get(e.getKey())))
                .map(e ->
                        Pair.<ICommandNode<? super SOURCE, ? super BACKGROUND>, //这里需要明确声明类型否则推断会出问题
                                Predicate<? super CommandContext<? extends SOURCE>>>of(build2built.get(e.getLeft()),
                                e.getRight() == null? e.getMiddle() == null? null: e.getMiddle():
                                        e.getRight().buildPredicateCTX(e.getMiddle())))
                .filter(e -> e.getLeft() != null
                        && e.getRight() != null && e.getRight() != PermitNode.PERMIT_ALL)
                .collect(Reference2ReferenceOpenHashMap::new,
                        (map, pair)->
                                map.put(pair.getLeft(),pair.getRight()),
                        (a,b)->{});
    }

    public class ForgeLiteralsChoiceInnerBuilder extends LiteralsChoiceInnerBuilder{
        protected @Nullable ForgePermissionBuilder<ForgeLiteralsChoiceInnerBuilder> builder;

        protected ForgeLiteralsChoiceInnerBuilder(@Nonnull final String... literals) {
            super(literals);
        }

        @Nonnull
        @Override
        public ForgeLiteralsChoiceInnerBuilder require(@Nonnull final Predicate<? super CommandContext<? extends SOURCE>> funcCheckPermission) {
            return (ForgeLiteralsChoiceInnerBuilder) super.require(funcCheckPermission);
        }

        @Nonnull
        public ForgeLiteralsChoiceInnerBuilder require(final int requiredPermissionLevel) {
            if(builder == null) builder = new ForgePermissionBuilder<>(this);
            builder.requiredPermissionLevel = requiredPermissionLevel;
            return this;
        }

        @Nonnull
        public ForgePermissionBuilder<ForgeLiteralsChoiceInnerBuilder>.PermissionAPINodeInnerBuilder
        require(@Nonnull final String permissionNode){
            if(builder == null) builder = new ForgePermissionBuilder<>(this);
            return builder.require(permissionNode);
        }

        @Nonnull
        public ForgeLiteralsChoiceInnerBuilder requirePlayer(final boolean needPlayer){
            if(builder == null) builder = new ForgePermissionBuilder<>(this);
            builder.passIfNotPlayer = !needPlayer;
            return this;
        }

        @Nonnull
        public ForgeLiteralsChoiceInnerBuilder registerMissingPermissions(){
            if(builder == null) builder = new ForgePermissionBuilder<>(this);
            builder.autoRegisterMissingPermissions = true;
            return this;
        }

        @Nonnull
        @Override
        public ForgeLiteralsNodeBuilder<SOURCE, BACKGROUND> then(@Nonnull final INodeBuilder<? super SOURCE, ? super BACKGROUND,
                ? extends ICommandNode<? super SOURCE, ? super BACKGROUND>> nodeBuilder) {
            if(builder != null){
                if(checker == null) node2predicateMap.put(nodeBuilder, null);
                node2forgeMap.put(nodeBuilder, builder);
            }
            return super.then(nodeBuilder);
        }
    }
}
