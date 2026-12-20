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

package moe.qingu.nickel.command.node.parameter.generic.number;

import moe.qingu.nickel.command.node.ICommandNode;
import moe.qingu.nickel.command.utils.OptionalMode;
import moe.qingu.nickel.text.i18n.I18nKeys;
import moe.qingu.nickel.command.exception.syntax.NickelNumberException;
import moe.qingu.nickel.command.node.IDocumentaryNode;
import moe.qingu.nickel.command.branch.CommandBranch;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * @author QiguaiAAAA
 */
public final class IntegerNode<S,B> extends NumberNode<Integer,S,B> {
    public static final DefaultParser<Integer,Object> DEFAULT_PARSER = (node, context) -> 0;

    public IntegerNode(@Nonnull final String name,
                       @Nonnull final OptionalMode optional,
                       @Nullable final ICommandNode<? super S, ? super B> child,
                       @Nullable final String localizedName,
                       @Nullable final String comment,
                       @Nullable final Integer minValue,
                       @Nullable final Integer maxValue) {
        super(name, optional, child, localizedName, comment, minValue, maxValue);
        setDefaultParser(DEFAULT_PARSER);
    }

    @Nonnull
    @Override
    public Class<Integer> getTypeClass() {
        return Integer.class;
    }

    @Nonnull
    @Override
    public String getTypeTranslationKey() {
        return I18nKeys.INT;
    }

    @Override
    @SuppressWarnings("DuplicatedCode")
    protected Integer parse(@Nonnull String arg) throws NickelNumberException {
        return getIntegerFromToken(currentBranch, this, minValue, maxValue, arg);
    }

    public static int getIntegerFromToken(final @Nonnull CommandBranch branch,
                                          final @Nonnull IDocumentaryNode<?,?> node,
                                          final @Nonnull String arg) throws NickelNumberException{
        try {
            return Integer.parseInt(arg);
        } catch (final @Nonnull NumberFormatException e) {
            throw new NickelNumberException(branch, node, arg).withCause(e);
        }
    }

    public static int getIntegerFromToken(final @Nonnull CommandBranch branch,
                                          final @Nonnull IDocumentaryNode<?,?> node,
                                          final int minValue,
                                          final int maxValue,
                                          final @Nonnull String arg) throws NickelNumberException{
        final int val = getIntegerFromToken(branch, node, arg);

        if(val < minValue)
            throw new NickelNumberException(branch, node, arg, NickelNumberException.Type.TOO_MIN, minValue);
        if(val > maxValue)
            throw new NickelNumberException(branch, node, arg, NickelNumberException.Type.TOO_MAX, maxValue);
        return val;
    }

    public static int getIntegerFromToken(final @Nonnull CommandBranch branch,
                                          final @Nonnull IDocumentaryNode<?,?> node,
                                          final @Nullable Integer minValue,
                                          final int maxValue,
                                          final @Nonnull String arg) throws NickelNumberException{
        final int val = getIntegerFromToken(branch, node, arg);

        if(minValue != null && val < minValue)
            throw new NickelNumberException(branch, node, arg, NickelNumberException.Type.TOO_MIN, minValue);
        if(val > maxValue)
            throw new NickelNumberException(branch, node, arg, NickelNumberException.Type.TOO_MAX, maxValue);
        return val;
    }

    public static int getIntegerFromToken(final @Nonnull CommandBranch branch,
                                          final @Nonnull IDocumentaryNode<?,?> node,
                                          final int minValue,
                                          final @Nullable Integer maxValue,
                                          final @Nonnull String arg) throws NickelNumberException{
        final int val = getIntegerFromToken(branch, node, arg);
        if(val < minValue)
            throw new NickelNumberException(branch, node, arg, NickelNumberException.Type.TOO_MIN, minValue);
        if(maxValue != null && val > maxValue)
            throw new NickelNumberException(branch, node, arg, NickelNumberException.Type.TOO_MAX, maxValue);
        return val;
    }

    public static int getIntegerFromToken(final @Nonnull CommandBranch branch,
                                          final @Nonnull IDocumentaryNode<?,?> node,
                                          final @Nullable Integer minValue,
                                          final @Nullable Integer maxValue,
                                          final @Nonnull String arg) throws NickelNumberException{
        final int val = getIntegerFromToken(branch, node, arg);

        if(minValue != null && val < minValue)
            throw new NickelNumberException(branch, node, arg, NickelNumberException.Type.TOO_MIN, minValue);
        if(maxValue != null && val > maxValue)
            throw new NickelNumberException(branch, node, arg, NickelNumberException.Type.TOO_MAX, maxValue);
        return val;
    }
}
