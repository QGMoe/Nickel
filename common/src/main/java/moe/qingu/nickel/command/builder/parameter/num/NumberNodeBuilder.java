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

package moe.qingu.nickel.command.builder.parameter.num;

import moe.qingu.nickel.command.builder.parameter.ParameterNodeBuilder;
import moe.qingu.nickel.command.node.ICommandNode;
import moe.qingu.nickel.command.node.parameter.generic.number.NumberNode;
import moe.qingu.nickel.command.utils.OptionalMode;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * @author QiguaiAAAA
 */
public class NumberNodeBuilder<S, B,N extends Number, T extends NumberNode<N, S, B>>
        extends ParameterNodeBuilder<S, B,N, T,NumberNodeBuilder<S, B,N,T>> {
    protected final @Nonnull NumberBuilder<N, T, S, B> builder;
    protected N minValue;
    protected N maxValue;

    public NumberNodeBuilder(@Nonnull final String name, @Nonnull final NumberBuilder<N, T, S, B> builder) {
        super(name);
        this.builder = builder;
    }

    @Nonnull
    public NumberNodeBuilder<S,B,N, T> min(final N minValue) {
        this.minValue = minValue;
        return this;
    }

    @Nonnull
    public NumberNodeBuilder<S,B,N, T> max(final N maxValue) {
        this.maxValue = maxValue;
        return this;
    }

    @Nonnull
    @Override
    protected final T buildInstance() {
        return builder.build(name, optional, buildChildNode(), langKey, commentKey, minValue, maxValue);
    }

    public interface NumberBuilder<NUM extends Number, TYPE extends NumberNode<NUM, SOURCE, BACKGROUND>, SOURCE, BACKGROUND>{

        @Nonnull
        TYPE build(@Nonnull final String name,
                   @Nonnull final OptionalMode optionalMode,
                   @Nullable final ICommandNode<? super SOURCE,? super BACKGROUND> child,
                   @Nullable final String localizedName,
                   @Nullable final String comment,
                   @Nullable final NUM minValue,
                   @Nullable final NUM maxValue);
    }
}
