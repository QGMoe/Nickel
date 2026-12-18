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

package moe.qingu.nickel.text;

import com.google.common.collect.ImmutableList;
import moe.qingu.nickel.text.i18n.I18nProvider;
import moe.qingu.nickel.text.style.TextStyle;
import org.apache.commons.lang3.ArrayUtils;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Objects;

public final class TranslatableText extends Text {
    public final @Nonnull String key;
    public final @Nullable ImmutableList<ImmutableText> elements;
    public final @Nullable String fallback;

    public TranslatableText(@Nonnull final String key,
                            @Nullable final Object[] elements,
                            @Nullable final String fallback,
                            @Nonnull final TextStyle style,
                            @Nonnull final Text... children) {
        super(style, children);
        this.key = key;
        this.elements = formaliseElements(elements);
        this.fallback = fallback;
    }

    private TranslatableText(@Nonnull final String key,
                             @Nullable final ImmutableList<ImmutableText> elements,
                             @Nullable final String fallback,
                             @Nonnull final TextStyle style,
                             @Nullable final ImmutableList<Text> children) {
        super(style, children);
        this.key = key;
        this.elements = elements;
        this.fallback = fallback;
    }

    @Nullable
    private static ImmutableList<ImmutableText> formaliseElements(final @Nullable Object[] elements){
        return elements == null || elements.length == 0? null:
                ImmutableList.copyOf(Arrays.stream(elements)
                        .map(e -> {
                            if(e instanceof IText) return ((IText)e).toImmutable();
                            else if(e instanceof Long) return GenericText.of((Long) e, TextStyle.EMPTY);
                            else if(e instanceof Integer) return GenericText.of((Integer) e, TextStyle.EMPTY);
                            else if(e instanceof Short) return GenericText.of((Short) e,TextStyle.EMPTY);
                            else if(e instanceof Byte) return GenericText.of((Byte) e,TextStyle.EMPTY);
                            else if(e instanceof Character) return GenericText.of((Character) e, TextStyle.EMPTY);
                            else if(e instanceof Double) return GenericText.of((Double) e, TextStyle.EMPTY);
                            else if(e instanceof Float) return GenericText.of((Float) e, TextStyle.EMPTY);
                            else if(e instanceof Boolean) return GenericText.of((Boolean) e, TextStyle.EMPTY);
                            else return new PlainText(Objects.toString(e), TextStyle.EMPTY);
                        })
                        .toArray(ImmutableText[]::new));
    }

    @Nonnull
    @Override
    public String toShallowString() {
        final @Nullable I18nProvider provider = I18nProvider.getProvider();
        final @Nullable String res = provider == null? null: provider.format(key, elements == null? ArrayUtils.EMPTY_OBJECT_ARRAY: elements.toArray());
        if(res == null) return fallback == null?
                String.format(key,  elements == null? ArrayUtils.EMPTY_OBJECT_ARRAY: elements.toArray()) :
                String.format(fallback, elements == null? ArrayUtils.EMPTY_OBJECT_ARRAY: elements.toArray());
        else return res;
    }

    @Nonnull
    @Override
    public TranslatableText withStyle(@Nonnull final TextStyle style) {
        return new TranslatableText(key, elements, fallback, style, children);
    }

    @Nonnull
    @Override
    public Text withChildren(@Nonnull final Text... children) {
        return new TranslatableText(key, elements, fallback, style, formaliseChildren(children));
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.key.hashCode() ^ Objects.hashCode(elements);
    }

    @Override
    public boolean equals(@Nullable final Object obj) {
        if(super.equals(obj) && obj instanceof TranslatableText){
            final TranslatableText text = (TranslatableText) obj;
            return text.key.equals(key) && Objects.equals(this.elements, text.elements);
        }else return false;
    }
}
