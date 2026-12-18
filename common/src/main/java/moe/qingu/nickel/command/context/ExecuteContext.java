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

package moe.qingu.nickel.command.context;

import moe.qingu.nickel.command.exception.NickelException;
import moe.qingu.nickel.command.node.ICommandNode;
import moe.qingu.nickel.command.argument.Argument;
import moe.qingu.nickel.command.argument.ArgumentTypeSource;
import moe.qingu.nickel.reader.InputReader;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * @author QiguaiAAAA
 */
public final class ExecuteContext<S> extends CommandContext<S>{
    private static final Function<String,String> OnNoContextFound = k->{
        throw new IllegalArgumentException("Context "+k+" doesn't exist!");
    };

    final @Nonnull ContextStack<ICommandNode<? super S,?>> nodeContext = new ContextStack<>();
    private final Map<String,Object> contexts = new HashMap<>();

    public ExecuteContext(@Nonnull final InputReader<S> context, @Nonnull final S source) {
        super(context, source);
    }

    @Nullable
    @Override
    public ICommandNode<? super S, ?> getCurrentNode() {
        return nodeContext.isEmpty()? null:nodeContext.context.peek();
    }

    public void enter(final @Nonnull ICommandNode<? super S,?> node) throws NickelException {
        this.nodeContext.context.push(node);
        try(@Nonnull final ContextStack<?> ignored = this.nodeContext){
            final int begin = input.getCursor();
            node.execute(input,this);
            input.setCursor(begin);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T remove(@Nonnull final String key){
        return (T) contexts.remove(key);
    }

    public void put(@Nonnull final String key, @Nonnull final Object content){
        contexts.put(key,content);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(@Nonnull final String key){
        return (T) contexts.computeIfAbsent(key, OnNoContextFound);
    }

    @SuppressWarnings({"unchecked", "unused"})
    public <T> T get(@Nonnull final String key, @Nonnull final Function<String, ArgumentTypeSource<T>> paraType){
        return (T) contexts.computeIfAbsent(key, OnNoContextFound);
    }

    @Nonnull
    public <T> T get(@Nonnull final Argument<T> arg) throws NickelException {
        return arg.cast(contexts.computeIfAbsent(arg.id, OnNoContextFound));
    }

    //
    // Helper Methods
    //

    public float getFloat(@Nonnull final String key){
        return ((Number) contexts.get(key)).floatValue();
    }

    public double getDouble(@Nonnull final String key){
        return ((Number) contexts.get(key)).doubleValue();
    }

    public int getInt(@Nonnull final String key){
        return ((Number) contexts.get(key)).intValue();
    }

    public long getLong(@Nonnull final String key){
        return ((Number) contexts.get(key)).longValue();
    }


    @Nonnull
    public Map<String, Object> getContexts() {
        return contexts;
    }
}
