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

package moe.qingu.nickel.command.builder.parameter;

import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import moe.qingu.nickel.command.node.parameter.generic.EnumNode;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author QGMoe
 */
public class EnumNodeBuilder<S,B,E extends Enum<E>> extends ParameterNodeBuilder<S,B,E, EnumNode<E,S,B>,EnumNodeBuilder<S,B,E>>{
    protected final @Nonnull Class<E> cls;
    protected final @Nonnull ImmutableSet<String> names;
    protected @Nullable Object2ReferenceMap<String, E> maps;
    protected String typeTranslationKey;

    public EnumNodeBuilder(@Nonnull final String name,@Nonnull final Class<E> type) {
        super(name);
        this.cls = type;
        this.names = ImmutableSet.copyOf(Arrays.stream(type.getEnumConstants()).map(Object::toString).collect(Collectors.toList()));
    }

    @Nonnull
    public EnumNodeBuilder<S,B,E> translateType(final @Nullable String typeTranslationKey){
        this.typeTranslationKey = typeTranslationKey;
        return this;
    }

    @Nonnull
    public EnumNodeBuilder<S,B,E> map(final @Nonnull String alias, final @Nonnull E target){
        Objects.requireNonNull(alias);
        Objects.requireNonNull(target);
        if(names.contains(alias) || maps != null && maps.containsKey(alias))
            throw new IllegalArgumentException(alias + " is already mapped!");
        if(maps == null) maps = new Object2ReferenceOpenHashMap<>();
        maps.put(alias, target);
        return this;
    }

    @Nonnull
    public EnumNodeBuilder<S,B,E> map(){
        maps = null;
        return this;
    }

    @Nonnull
    @Override
    protected EnumNode<E,S,B> buildInstance() {
        final @Nonnull EnumNode<E,S,B> node = new EnumNode<>(name, cls, optional, buildChildNode(), langKey, commentKey,
                typeTranslationKey, maps);
        return node;
    }
}
