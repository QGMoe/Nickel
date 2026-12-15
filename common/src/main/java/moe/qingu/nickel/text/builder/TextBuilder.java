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

package moe.qingu.nickel.text.builder;

import moe.qingu.nickel.text.IText;
import moe.qingu.nickel.text.Text;
import moe.qingu.nickel.text.builder.hover.HoverEventBuilder;
import moe.qingu.nickel.text.style.*;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import static moe.qingu.nickel.text.Texts.plain;
import static moe.qingu.nickel.text.Texts.wrap;

/**
 * @author QGMoe
 */
public abstract class TextBuilder<S extends TextBuilder<S>> implements IText {
    private final @Nonnull List<TextBuilder<?>> children = new ArrayList<>();
    protected @Nonnull TextStyle style = TextStyle.EMPTY;

    @Nonnull
    @SuppressWarnings("unchecked")
    public final S color(@Nonnull final TextColor color){
        this.style = this.style.color(color);
        return (S) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public final S bold(final @Nullable Boolean yes){
        this.style = this.style.bold(yes);
        return (S) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public final S italic(final @Nullable Boolean yes){
        this.style = this.style.italic(yes);
        return (S) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public final S underlined(final @Nullable Boolean yes){
        this.style = this.style.underlined(yes);
        return (S) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public final S obfuscated(final @Nullable Boolean yes){
        this.style = this.style.obfuscated(yes);
        return (S) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public final S strikethrough(final @Nullable Boolean yes){
        this.style = this.style.strikethrough(yes);
        return (S) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public final HoverEventBuilder.Inner<S> hoverTo(final int action){
        return new HoverEventBuilder.Inner<>(action,event -> {
            this.style = this.style.onHover(event);
            return (S) this;
        });
    }

    @Nonnull
    public final S hoverTo(@Nullable final HoverEventBuilder<?> builder){
        return hoverTo(builder==null?null:builder.build());
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public final S hoverTo(@Nullable final HoverEvent event){
        this.style = this.style.onHover(event);
        return (S) this;
    }

    @Nonnull
    public final ClickEventBuilder clickTo(final int action){
        return new ClickEventBuilder(action);
    }

    @Nonnull
    public final ShiftClickEventBuilder shiftClickTo(final int action){
        return new ShiftClickEventBuilder(action);
    }

    @Nonnull
    public final S append(@Nonnull final String text){
        return append(plain(text));
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public final S append(@Nonnull final TextBuilder<?> builder){
        children.add(builder);
        return (S) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public final S append(@Nonnull final IText text){
        children.add(wrap(text));
        return (S) this;
    }

    @Nonnull
    @Override
    public final String toShallowString() {
        return toImmutable().toShallowString();
    }

    @Nonnull
    @Override
    public final String toString() {
        return toImmutable().toString();
    }

    @Nonnull
    protected final Text[] immutableChildren(){
        return children.stream().map(TextBuilder::toImmutable).toArray(Text[]::new);
    }

    @Nonnull
    @Override
    public TextStyle style() {
        return this.style;
    }

    @Nonnull
    @Override
    public List<TextBuilder<?>> children() {
        return children;
    }

    @Nonnull
    @Override
    public abstract Text toImmutable();

    public final class ClickEventBuilder{
        private final int action;

        public ClickEventBuilder(final int action) {
            this.action = action;
        }

        @SuppressWarnings("unchecked")
        @Nonnull
        public S then(final @Nonnull String value){
            TextBuilder.this.style = TextBuilder.this.style.onClick(new ClickEvent(action, value));
            return (S) TextBuilder.this;
        }
    }

    public final class ShiftClickEventBuilder{
        private final int action;

        public ShiftClickEventBuilder(final int action) {
            this.action = action;
        }

        @SuppressWarnings("unchecked")
        @Nonnull
        public S then(final @Nonnull String value){
            TextBuilder.this.style = TextBuilder.this.style.onShiftClick(new ShiftClickEvent(action, value));
            return (S) TextBuilder.this;
        }
    }
}
