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

package moe.qingu.nickel.mc.command.node.parameter.forge;

import moe.qingu.nickel.command.exception.NickelException;
import moe.qingu.nickel.command.exception.syntax.NickelSyntaxException;
import moe.qingu.nickel.command.node.ICommandNode;
import moe.qingu.nickel.command.suggestor.Suggestor;
import moe.qingu.nickel.command.utils.OptionalMode;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import moe.qingu.nickel.command.context.CommandContext;
import net.minecraftforge.registries.IForgeRegistry;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static moe.qingu.nickel.text.Texts.translation;

/**
 * @author QiguaiAAAA
 */
public class EntityEntrySelectorNode<S,B> extends ForgeRegistryEntryNode<EntityEntry, S, B> {
    public static final Suggestor<EntityEntry,Object,Object> DEFAULT_SUGGESTOR =
            createSuggestProviderFromRegistry(ForgeRegistries.ENTITIES);

    public EntityEntrySelectorNode(@Nonnull final String name,
                                   @Nonnull final OptionalMode optional,
                                   @Nullable final ICommandNode<? super S,? super B> child,
                                   @Nullable final String localizedName,
                                   @Nullable final String comment) {
        super(name, optional, child, localizedName, comment);
        setSuggestProvider(DEFAULT_SUGGESTOR);
    }

    @Nonnull
    @Override
    public EntityEntry parse(@Nonnull final ResourceLocation id,
                             @Nonnull final CommandContext<? extends S> context) throws NickelException {
        @Nullable final EntityEntry entry  = ForgeRegistries.ENTITIES.getValue(id);

        if (entry == null) {
            throw new NickelSyntaxException(this.currentBranch, this)
                    .withAppendix(translation("nickel.command.parameter.entity_entry.invalid",id));
        } else {
            return entry;
        }
    }

    @Nonnull
    @Override
    public Class<EntityEntry> getTypeClass() {
        return EntityEntry.class;
    }

    @Nonnull
    @Override
    public IForgeRegistry<EntityEntry> getRegistry() {
        return ForgeRegistries.ENTITIES;
    }

    @Nonnull
    @Override
    public String getTypeTranslationKey() {
        return "nickel.command.parameter.forge.entity_entry";
    }
}
