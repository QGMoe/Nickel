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

package moe.qingu.nickel.mc.command.argument;

import moe.qingu.nickel.command.argument.Argument;
import moe.qingu.nickel.command.context.ExecuteContext;
import moe.qingu.nickel.command.exception.NickelException;
import moe.qingu.nickel.command.exception.NickelRuntimeException;
import net.minecraft.entity.Entity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;

public class ArgumentEntities extends Argument<List<Entity>> {

    @SuppressWarnings("unchecked")
    public ArgumentEntities(@Nonnull final String id) {
        super(id, (Class<List<Entity>>) (Class<?>) List.class);
    }

    @Nonnull
    @Override
    public List<Entity> cast(@Nonnull final Object obj) throws NickelException {
        return castEntities(obj);
    }

    @Nonnull
    public static Entity getEntity(@Nonnull final ExecuteContext<?> c,@Nonnull final String key) throws NickelException {
        final Object context = c.getContexts().get(key);
        if(context == null) throw new NickelRuntimeException("nickel.command.context.get.non_entity");
        return castEntity(context);
    }

    @Nonnull
    private static Entity castEntity(@Nonnull final Object context) throws NickelException{
        if(context instanceof Collection<?>){
            return getEntityInCollection((Collection<?>) context);
        }else if(context instanceof Entity){
            return (Entity) context;
        }else if(context instanceof Optional<?>){
            final Optional<?> optional = (Optional<?>) context;
            if(!optional.isPresent()) throw new NickelRuntimeException("nickel.command.context.get.non_entity");
            throwIfInvalidEntityClass(optional.get());
            return (Entity) optional.get();
        }else throw new NickelRuntimeException("nickel.command.context.get.unknown_argument.entity",context.getClass());
    }

    @Nonnull
    private static Entity getEntityInCollection(@Nonnull final Collection<?> collection) throws NickelException {
        if(collection.isEmpty()) throw new NickelRuntimeException("nickel.command.context.get.non_entity");
        if(collection instanceof List<?>){
            final List<?> list = (List<?>) collection;
            throwIfInvalidEntityClass(list.get(0));
            return (Entity) list.get(0);
        }else if(collection instanceof Queue<?>){
            final Queue<?> queue = (Queue<?>) collection;
            final Object ele = queue.peek();
            if(ele == null) throw new NickelRuntimeException("nickel.command.context.get.non_entity");
            throwIfInvalidEntityClass(ele);
            return (Entity) ele;
        }
        final Object ele = collection.iterator().next();
        throwIfInvalidEntityClass(ele);
        return (Entity) ele;
    }

    @Nonnull
    public static List<Entity> getEntities(@Nonnull final ExecuteContext<?> c, @Nonnull final String key) throws NickelException{
        final Object context = c.getContexts().get(key);
        if(context == null) throw new NickelRuntimeException("nickel.command.context.get.non_entity");
        return castEntities(context);
    }

    @Nonnull
    private static List<Entity> castEntities(@Nonnull final Object context) throws NickelException{
        if(context instanceof Collection<?>){
            return getEntitiesInCollection((Collection<?>) context);
        }else if(context instanceof Entity){
            return Collections.singletonList((Entity) context);
        }else if(context instanceof Optional<?>){
            final Optional<?> optional = (Optional<?>) context;
            if(!optional.isPresent()) throw new NickelRuntimeException("nickel.command.context.get.non_entity");
            throwIfInvalidEntitiesClass(optional.get());
            return Collections.singletonList((Entity) optional.get());
        }else throw new NickelRuntimeException("nickel.command.context.get.unknown_argument.entities", context.getClass());
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    private static List<Entity> getEntitiesInCollection(@Nonnull final Collection<?> collection) throws NickelException{
        if(collection.isEmpty()) throw new NickelRuntimeException("nickel.command.context.get.non_entity");
        if(collection instanceof List<?>){
            final List<?> list = (List<?>) collection;
            throwIfInvalidEntitiesClass(list.get(0));
            return (List<Entity>) list;
        }else if(collection instanceof Queue<?>){
            final Queue<?> queue = (Queue<?>) collection;
            throwIfInvalidEntitiesClass(queue.peek());
            return new ArrayList<>((Queue<? extends Entity>)queue);
        }
        throwIfInvalidEntitiesClass(collection.iterator().next());
        return new ArrayList<>((Collection<? extends Entity>) collection);
    }

    private static void throwIfInvalidEntityClass(@Nullable final Object ele) throws NickelException {
        if(!(ele instanceof Entity))
            throw new NickelRuntimeException("nickel.command.context.get.unknown_argument.entity",ele==null?"NULL":ele.getClass());
    }

    private static void throwIfInvalidEntitiesClass(@Nullable final Object ele) throws NickelException {
        if(!(ele instanceof Entity))
            throw new NickelRuntimeException("nickel.command.context.get.unknown_argument.entities",ele==null?"NULL":ele.getClass());
    }
}
