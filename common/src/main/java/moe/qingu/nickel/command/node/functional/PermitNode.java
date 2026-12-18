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

package moe.qingu.nickel.command.node.functional;

import moe.qingu.nickel.command.exception.NickelException;
import moe.qingu.nickel.command.exception.NickelPermissionException;
import moe.qingu.nickel.command.node.ICommandNode;
import moe.qingu.nickel.reader.InputReader;
import moe.qingu.nickel.command.suggestor.Suggestion;
import moe.qingu.nickel.command.context.CommandContext;
import moe.qingu.nickel.command.context.ExecuteContext;
import moe.qingu.nickel.command.context.SuggestContext;
import moe.qingu.nickel.command.node.StemNode;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * @author QiguaiAAAA
 */
public class PermitNode<S,B> extends StemNode<S,B> {
    public static final Predicate<CommandContext<?>> PERMIT_ALL = context -> true;
    public static final Predicate<CommandContext<?>> REJECT_ALL = context -> false;

    protected @Nonnull Predicate<? super CommandContext<? extends S>> checker = REJECT_ALL;

    public PermitNode(@Nullable final ICommandNode<? super S, ? super B> childNode) {
        super(childNode);
    }

    @Nonnull
    public static <S> Predicate<? super CommandContext<? extends S>> combinePredicates(
            @Nonnull final Predicate<? super CommandContext<? extends S>> current,
            @Nullable final Predicate<? super CommandContext<? extends S>> toBeCombined){
        if(toBeCombined == null) return current;
        return current == PERMIT_ALL?toBeCombined: ctx-> current.test(ctx) && toBeCombined.test(ctx);
    }

    public void setChecker(@Nonnull final Predicate<? super CommandContext<? extends S>> predicate) {
        this.checker = Objects.requireNonNull(predicate);
    }

    protected boolean checkPermission(@Nonnull final CommandContext<? extends S> context) {
        return checker.test(context);
    }

    @Override
    public void execute(@Nonnull final InputReader<? extends S> input, @Nonnull final ExecuteContext<? extends S> context) throws NickelException {
        if(!checkPermission(context)) throw new NickelPermissionException();
        if(childNode != null) context.enter(childNode);
    }

    @Nullable
    @Override
    public Suggestion suggest(@Nonnull final InputReader<? extends S> input,
                              @Nonnull final SuggestContext<? extends S,? extends B> context) throws NickelException {
        if(!checkPermission(context)) throw new NickelPermissionException();
        return childNode==null?null:context.enter(childNode);
    }
}
