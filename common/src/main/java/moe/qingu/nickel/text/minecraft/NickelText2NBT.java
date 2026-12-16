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

package moe.qingu.nickel.text.minecraft;

import moe.qingu.nickel.text.*;
import moe.qingu.nickel.text.builder.WrapTextBuilder;
import moe.qingu.nickel.text.style.TextStyle;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import javax.annotation.Nonnull;
import java.util.List;

public final class NickelText2NBT {

    private NickelText2NBT(){}

    @Nonnull
    public static NBTTagCompound toNBT(final @Nonnull IText text){
        return toNBT(WrapTextBuilder.toText(text));
    }

    @Nonnull
    public static NBTTagCompound toNBT(final @Nonnull Text text){
        if(text instanceof PlainText) return toNBT((PlainText) text);
        else if(text instanceof TranslatableText) return toNBT((TranslatableText) text);
        else return toNBT(toPlainText(text));
    }

    @Nonnull
    public static NBTTagCompound toNBT(final @Nonnull PlainText text){
        final NBTTagCompound compound = new NBTTagCompound();
        compound.setTag("style", toNBT(text.style()));
        compound.setString("text", text.content);
        if(!text.children().isEmpty()) compound.setTag("children", toNBT(text.children()));
        return compound;
    }

    @Nonnull
    public static NBTTagCompound toNBT(final @Nonnull TranslatableText text){
        final NBTTagCompound compound = new NBTTagCompound();
        compound.setTag("style", toNBT(text.style()));
        compound.setString("key", text.key);
        if(text.elements != null) compound.setTag("with", toNBT(text.elements));
        if(text.fallback != null) compound.setString("fallback", text.fallback);
        if(!text.children().isEmpty()) compound.setTag("children", toNBT(text.children()));
        return compound;
    }

    @Nonnull
    private static NBTTagList toNBT(final @Nonnull List<? extends IText> children){
        final NBTTagList list = new NBTTagList();
        for(final IText t: children) list.appendTag(toNBT(t));
        return list;
    }

    @Nonnull
    public static NBTTagCompound toNBT(final @Nonnull TextStyle style){
        final NBTTagCompound compound = new NBTTagCompound();
        compound.setByte("d",style.decorations);
        if(style.color != null) compound.setInteger("c", style.color.color);
        if(style.onClick != null){
            final NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("i", style.onClick.actionID);
            tag.setString("n", style.onClick.value);
            compound.setTag("oc", tag);
        }
        if(style.onHover != null){
            final NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("i", style.onHover.actionID);
            tag.setTag("n", toNBT(style.onHover.value));
            compound.setTag("oh", tag);
        }
        if(style.onShiftClick != null){
            final NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("i", style.onShiftClick.actionID);
            tag.setString("n", style.onShiftClick.value);
            compound.setTag("osc", tag);
        }
        return compound;
    }

    private static PlainText toPlainText(final @Nonnull Text text){
        return new PlainText(text.toShallowString(),
                text.style(),
                text.children().stream().map(NickelText2NBT::toPlainText).toArray(Text[]::new));
    }
}
