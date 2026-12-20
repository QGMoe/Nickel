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

package moe.qingu.nickel.command.exception.syntax;

import moe.qingu.nickel.command.node.IDocumentaryNode;
import moe.qingu.nickel.command.branch.CommandBranch;
import moe.qingu.nickel.reader.InputReader;
import moe.qingu.nickel.text.provider.TextProvider;
import moe.qingu.nickel.text.style.TextColor;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;

import static moe.qingu.nickel.text.Texts.translation;

public class NickelNumberException extends NickelSyntaxException {
    protected final @Nonnull String input;
    protected final @Nonnull Type type;
    protected final @Nullable Number para;

    public NickelNumberException(@Nonnull final CommandBranch fromBranch,
                                 @Nonnull final IDocumentaryNode<?,?> fromNode,
                                 @Nonnull final String input) {
        this(fromBranch, fromNode, input, Type.INVALID, null);
    }

    public NickelNumberException(@Nonnull final CommandBranch fromBranch,
                                 @Nonnull final IDocumentaryNode<?,?> fromNode,
                                 @Nonnull final String input,
                                 @Nonnull final Type type,
                                 @Nullable final Number para) {
        super(fromBranch, fromNode);
        this.input = Objects.requireNonNull(input);
        this.type = Objects.requireNonNull(type);
        this.para = para;
    }

    @Nonnull
    @Override
    public NickelNumberException withCause(@Nonnull final Throwable e) {
        return (NickelNumberException) super.withCause(e);
    }

    @Nonnull
    @Override
    public NickelNumberException withAppendix(@Nonnull final TextProvider appendix) {
        return (NickelNumberException) super.withAppendix(appendix);
    }

    @Nonnull
    @Override
    public NickelNumberException withCursor(@Nonnull final InputReader<?> input,final int loc) {
        return (NickelNumberException) super.withCursor(input, loc);
    }

    @Nonnull
    @Override
    public TextProvider getDetails() {
        return this.appendix == null? type.getProvider(input, para): appendix;
    }

    public enum Type{
        INVALID("commands.generic.num.invalid",
                "%s is invalid number",
                self -> (val, ignored) -> translation(self.key, val).fallback(self.fallback).color(TextColor.RED)),
        TOO_MIN("commands.generic.num.tooSmall",
                "%s is smaller than %s",
                self -> (val, min) -> translation(self.key, val, min).fallback(self.fallback).color(TextColor.RED)),
        TOO_MAX("commands.generic.num.tooBig",
                "%s is larger than %s",
                self -> (val,max) -> translation(self.key, val, max).fallback(self.fallback).color(TextColor.RED));

        public final @Nonnull String key;
        public final @Nonnull String fallback;
        private @Nonnull BiFunction<String, Number, TextProvider> providerFactory;

        Type(final @Nonnull String key,
             final @Nonnull String fallback,
             final @Nonnull Function<Type, BiFunction<String ,Number, TextProvider>> factoryGetter) {
            this.key = key;
            this.fallback = fallback;
            this.providerFactory = factoryGetter.apply(this);
        }

        public void setProviderFactory(@Nonnull final BiFunction<String, Number, TextProvider> providerFactory) {
            this.providerFactory = Objects.requireNonNull(providerFactory);
        }

        @Nonnull
        public TextProvider getProvider(final @Nonnull String input,final @Nullable Number para){
            return providerFactory.apply(input, para);
        }
    }
}
