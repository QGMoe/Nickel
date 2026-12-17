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

package moe.qingu.nickel.text.style;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Objects;

public final class TextStyle {
    public static final TextStyle EMPTY = new TextStyle(
            null,
            (byte) 0,
            null,
            null,
            null
    );
    public static final TextStyle ROOT = new TextStyle(
            TextColor.WHITE,
            Decorations.underlined(
                    Decorations.strikethrough(
                            Decorations.obfuscated(
                                    Decorations.italic(
                                            Decorations.bold(
                                                    Decorations.DEFAULT, Boolean.FALSE),
                                            Boolean.FALSE),
                                    Boolean.FALSE),
                            Boolean.FALSE),
                    Boolean.FALSE),
            ClickEvents.EMPTY,
            HoverEvents.EMPTY,
            ShiftClickEvents.EMPTY);


    public final @Nullable TextColor color;
    public final byte decorations;
    public final @Nullable ClickEvent onClick;
    public final @Nullable HoverEvent onHover;
    public final @Nullable ShiftClickEvent onShiftClick;

    public TextStyle(@Nullable final TextColor color,
                     final byte decorations,
                     @Nullable final ClickEvent onClick,
                     @Nullable final HoverEvent onHover,
                     @Nullable final ShiftClickEvent onShiftClick) {
        this.color = color;
        this.decorations = Decorations.formalise(decorations);
        this.onClick = onClick;
        this.onHover = onHover;
        this.onShiftClick = onShiftClick;
    }

    @Nonnull
    public TextStyle color(final @Nullable TextColor color){
        if(Objects.equals(color, this.color)) return this;
        return new TextStyle(color, decorations, onClick, onHover, onShiftClick);
    }

    @Nonnull
    public TextStyle bold(final @Nullable Boolean status){
        final byte decorations = Decorations.bold(this.decorations, status);
        if(decorations == this.decorations) return this;
        else return new TextStyle(this.color, decorations, this.onClick, this.onHover, this.onShiftClick);
    }

    @Nonnull
    public TextStyle italic(final @Nullable Boolean status){
        final byte decorations = Decorations.italic(this.decorations, status);
        if(decorations == this.decorations) return this;
        else return new TextStyle(this.color, decorations, this.onClick, this.onHover, this.onShiftClick);
    }

    @Nonnull
    public TextStyle obfuscated(final @Nullable Boolean status){
        final byte decorations = Decorations.obfuscated(this.decorations, status);
        if(decorations == this.decorations) return this;
        else return new TextStyle(this.color, decorations, this.onClick, this.onHover, this.onShiftClick);
    }

    @Nonnull
    public TextStyle strikethrough(final @Nullable Boolean status){
        final byte decorations = Decorations.strikethrough(this.decorations, status);
        if(decorations == this.decorations) return this;
        else return new TextStyle(this.color, decorations, this.onClick, this.onHover, this.onShiftClick);
    }

    @Nonnull
    public TextStyle underlined(final @Nullable Boolean status){
        final byte decorations = Decorations.underlined(this.decorations, status);
        if(decorations == this.decorations) return this;
        else return new TextStyle(this.color, decorations, this.onClick, this.onHover, this.onShiftClick);
    }

    @Nonnull
    public TextStyle decorate(final byte decorations){
        if(this.decorations == Decorations.formalise(decorations)) return this;
        else return new TextStyle(this.color, decorations, onClick, onHover, onShiftClick);
    }

    @Nonnull
    public TextStyle onClick(final @Nullable ClickEvent event){
        return Objects.equals(event, this.onClick)? this: new TextStyle(color, decorations, event, onHover, onShiftClick);
    }

    @Nonnull
    public TextStyle onHover(final @Nullable HoverEvent event){
        return Objects.equals(event, this.onHover)? this: new TextStyle(color, decorations, onClick, event, onShiftClick);
    }

    @Nonnull
    public TextStyle onShiftClick(final @Nullable ShiftClickEvent event){
        return Objects.equals(event, this.onShiftClick)? this: new TextStyle(color, decorations, onClick, onHover, event);
    }

    public boolean isFullset(){
        return this.color != null
                && this.onHover != null
                && this.onClick != null
                && this.onShiftClick != null
                && Decorations.bold(decorations) != null
                && Decorations.italic(decorations) != null
                && Decorations.underlined(decorations) != null
                && Decorations.strikethrough(decorations) != null
                && Decorations.obfuscated(decorations) != null;
    }

    public boolean isEmpty(){
        return this.color == null
                && this.onHover == null
                && this.onClick == null
                && this.onShiftClick == null
                && Decorations.bold(decorations) == null
                && Decorations.italic(decorations) == null
                && Decorations.underlined(decorations) == null
                && Decorations.strikethrough(decorations) == null
                && Decorations.obfuscated(decorations) == null;
    }

    @Nonnull
    public TextStyle merge(final @Nonnull TextStyle other){
        final @Nullable TextColor c = this.color == null? other.color : this.color;
        final byte d = Decorations.merge(this.decorations, other.decorations);
        final @Nullable ClickEvent ce = this.onClick == null? other.onClick: this.onClick;
        final @Nullable HoverEvent he = this.onHover == null? other.onHover: this.onHover;
        final @Nullable ShiftClickEvent sce = this.onShiftClick == null? other.onShiftClick: this.onShiftClick;
        return this.color(c).decorate(d).onClick(ce).onHover(he).onShiftClick(sce);
    }

    @Override
    public int hashCode() {
        int hash = decorations;
        if(this.color != null) hash ^= color.hashCode();
        if(this.onHover != null) hash ^= onHover.hashCode();
        if(this.onClick != null) hash ^= onClick.hashCode();
        if(this.onShiftClick != null) hash ^= onShiftClick.hashCode();
        return hash;
    }

    @Override
    public boolean equals(final @Nullable Object obj) {
        if(obj instanceof TextStyle){
            final TextStyle style = (TextStyle) obj;
            return style.decorations == this.decorations
                    && Objects.equals(style.color, this.color)
                    && Objects.equals(style.onClick, this.onClick)
                    && Objects.equals(style.onHover, this.onHover)
                    && Objects.equals(style.onShiftClick, this.onShiftClick);
        }else return false;
    }
}
