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

import moe.qingu.nickel.text.PlainText;
import moe.qingu.nickel.text.Text;
import moe.qingu.nickel.text.TranslatableText;
import moe.qingu.nickel.text.style.*;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class NBT2NickelText {

    private NBT2NickelText(){}

    @Nonnull
    public static Text readText(final @Nullable NBTTagCompound compound){
        if(compound == null) return new PlainText("", TextStyle.EMPTY);
        final @Nonnull TextStyle style = readStyle(compound.getCompoundTag("style"));
        if(compound.hasKey("key")) return readTranslatableText(compound, style);
        else return readPlainText(compound, style);
    }

    @Nonnull
    public static PlainText readPlainText(final @Nonnull NBTTagCompound compound, final @Nonnull TextStyle style){
        final String content = compound.getString("text");
        final @Nonnull List<Text> children = compound.hasKey("children")?
                readTexts(compound.getTagList("children", Constants.NBT.TAG_COMPOUND)) : Collections.emptyList();
        return new PlainText(content,style, children.toArray(new Text[0]));
    }

    @Nonnull
    public static TranslatableText readTranslatableText(final @Nonnull NBTTagCompound compound, final @Nonnull TextStyle style){
        final String key = compound.getString("key");
        final @Nullable String fallback = compound.hasKey("fallback") ? compound.getString("fallback") : null;
        final @Nonnull List<Text> elements = compound.hasKey("with")?
                readTexts(compound.getTagList("with", Constants.NBT.TAG_COMPOUND)) : Collections.emptyList();
        final @Nonnull List<Text> children = compound.hasKey("children")?
                readTexts(compound.getTagList("children", Constants.NBT.TAG_COMPOUND)) : Collections.emptyList();
        return new TranslatableText(key, elements.toArray(), fallback, style, children.toArray(new Text[0]));
    }

    @Nonnull
    private static List<Text> readTexts(final @Nonnull NBTTagList list){
        if(list.isEmpty()) return Collections.emptyList();
        if(list.getTagType() != Constants.NBT.TAG_COMPOUND) return Collections.emptyList();
        final List<Text> texts = new ArrayList<>();
        for(final NBTBase tag: list) if(tag instanceof NBTTagCompound) texts.add(readText((NBTTagCompound) tag));
        return texts;
    }

    @Nonnull
    public static TextStyle readStyle(final @Nonnull NBTTagCompound compound){
        final byte decorations = compound.getByte("d");
        final @Nullable TextColor color = compound.hasKey("c")? TextColor.of(compound.getInteger("c")) : null;
        final @Nullable ClickEvent onClick = compound.hasKey("oc")? readClickEvent(compound.getCompoundTag("oc")) : null;
        final @Nullable HoverEvent onHover = compound.hasKey("oh")? readHoverEvent(compound.getCompoundTag("oh")) : null;
        final @Nullable ShiftClickEvent onShiftClick = compound.hasKey("osc")? readShiftClickEvent(compound.getCompoundTag("osc")) : null;
        if(decorations == 0 && color == null && onClick == null && onHover == null && onShiftClick == null) return TextStyle.EMPTY;
        return new TextStyle(color, decorations, onClick, onHover, onShiftClick);
    }

    @Nonnull
    public static ClickEvent readClickEvent(final @Nonnull NBTTagCompound compound){
        final int id = compound.getInteger("i");
        final String val = compound.getString("n");
        return new ClickEvent(id, val);
    }

    @Nonnull
    public static HoverEvent readHoverEvent(final @Nonnull NBTTagCompound compound){
        final int id = compound.getInteger("i");
        final Text val = readText(compound.getCompoundTag("n"));
        return new HoverEvent(id, val);
    }

    @Nonnull
    public static ShiftClickEvent readShiftClickEvent(final @Nonnull NBTTagCompound compound){
        final int id = compound.getInteger("i");
        final String val = compound.getString("n");
        return new ShiftClickEvent(id, val);
    }
}
