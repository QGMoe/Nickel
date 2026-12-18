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

package moe.qingu.nickel.mc.text;

import moe.qingu.nickel.text.Texts;
import moe.qingu.nickel.text.builder.PlainTextBuilder;
import moe.qingu.nickel.text.builder.TranslationTextBuilder;
import moe.qingu.nickel.text.builder.hover.HoverEventBuilder;
import moe.qingu.nickel.text.style.HoverEvent;
import moe.qingu.nickel.text.style.HoverEvents;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nonnull;

import static moe.qingu.nickel.text.Texts.plain;

public final class McHovers {

    private McHovers(){}

    @Nonnull
    public static ShowItem item(){
        return new ShowItem();
    }

    @Nonnull
    public static HoverEventBuilder item(final @Nonnull Item item){
        return new ShowItem().of(item);
    }

    @Nonnull
    public static HoverEventBuilder item(final @Nonnull Item item, final int count){
        return new ShowItem().of(item,count);
    }

    @Nonnull
    public static HoverEventBuilder itemStack(final @Nonnull ItemStack stack){
        return new ShowItem().of(stack);
    }

    @Nonnull
    public static HoverEventBuilder block(final @Nonnull Block block){
        return new ShowItem().of(block);
    }

    @Nonnull
    public static ShowEntity entity(){
        return new ShowEntity();
    }

    @Nonnull
    public static HoverEventBuilder entity(final @Nonnull Entity entity){
        return new ShowEntity().of(entity);
    }

    public static final class ShowItem implements HoverEventBuilder {
        private ItemStack stack;

        @Nonnull
        public HoverEventBuilder of(@Nonnull final Item item){
            this.stack = new ItemStack(item,1);
            return this;
        }

        @Nonnull
        public HoverEventBuilder of(@Nonnull final Item item, final int count){
            this.stack = new ItemStack(item,count);
            return this;
        }

        @Nonnull
        public HoverEventBuilder of(@Nonnull final ItemStack stack){
            this.stack = stack;
            return this;
        }

        @Nonnull
        public HoverEventBuilder of(@Nonnull final Block block){
            return of(Item.getItemFromBlock(block));
        }

        @Nonnull
        @Override
        @Deprecated
        public HoverEvent build() {
            if(stack == null) throw new IllegalStateException();
            return new HoverEvent(HoverEvents.SHOW_ITEM,plain(stack.writeToNBT(new NBTTagCompound()).toString()));
        }
    }

    public static final class ShowEntity implements HoverEventBuilder {
        private Entity entity;

        @Nonnull
        public HoverEventBuilder of(@Nonnull final Entity entity){
            this.entity = entity;
            return this;
        }

        /**
         * @see Entity#getHoverEvent()
         */
        @SuppressWarnings("JavadocReference")
        @Nonnull
        @Override
        public HoverEvent build() {
            if(entity == null) throw new IllegalStateException();
            final NBTTagCompound nbt = new NBTTagCompound();
            final ResourceLocation id = EntityList.getKey(entity);

            nbt.setString("id", entity.getCachedUniqueIdString());
            if (id != null) nbt.setString("type", id.toString());
            nbt.setString("name", entity.getName());

            return new HoverEvent(HoverEvents.SHOW_ENTITY, plain(nbt.toString()));
        }
    }

    public static final class Shows{

        @Nonnull
        public static PlainTextBuilder block(final @Nonnull Block block){
            return plain(block.getLocalizedName()).hoverTo(McHovers.block(block));
        }

        @Nonnull
        public static TranslationTextBuilder item(final @Nonnull Item item){
            return Texts.translation(item.getTranslationKey()).hoverTo(McHovers.item(item));
        }

        @Nonnull
        public static TranslationTextBuilder itemStack(final @Nonnull ItemStack stack){
            return Texts.translation(stack.getTranslationKey()).hoverTo(McHovers.itemStack(stack));
        }

        @Nonnull
        public static PlainTextBuilder entity(final @Nonnull Entity entity){
            return plain(entity.getName()).hoverTo(McHovers.entity(entity));
        }
    }
}
