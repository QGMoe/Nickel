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

import moe.qingu.nickel.command.exception.syntax.NickelNumberException;
import moe.qingu.nickel.command.node.ICommandNode;
import moe.qingu.nickel.command.node.parameter.ParameterNode;
import moe.qingu.nickel.command.utils.OptionalMode;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.math.BigDecimal;

/**
 * @author QiguaiAAAA
 */
public final class BigDecimalNode<S,B> extends NumberNode<BigDecimal,S,B> {
    public static final ParameterNode.DefaultParser<BigDecimal,Object> DEFAULT_PARSER =
            (node, context) -> new BigDecimal("0");

    public BigDecimalNode(@Nonnull final String name,
                          @Nonnull final OptionalMode optional,
                          @Nullable final ICommandNode<? super S, ? super B> child,
                          @Nullable final String localizedName,
                          @Nullable final String comment,
                          @Nullable final BigDecimal minValue,
                          @Nullable final BigDecimal maxValue) {
        super(name, optional, child, localizedName, comment, minValue, maxValue);
        setDefaultParser(DEFAULT_PARSER);
    }


    @Nonnull
    @Override
    public Class<BigDecimal> getTypeClass() {
        return BigDecimal.class;
    }

    @Nonnull
    @Override
    public String getTypeTranslationKey() {
        return "nickel.command.parameter.generic.big_decimal";
    }

    @Override
    @SuppressWarnings("DuplicatedCode")
    protected BigDecimal parse(@Nonnull String arg) throws NickelNumberException {
        try {
            final BigDecimal decimal = new BigDecimal(arg);

            if(minValue != null && minValue.compareTo(decimal)>0)
                throw new NickelNumberException(currentBranch, this, arg, NickelNumberException.Type.TOO_MIN, minValue);
            if(maxValue != null && maxValue.compareTo(decimal)<0)
                throw new NickelNumberException(currentBranch, this, arg, NickelNumberException.Type.TOO_MAX, maxValue);
            return decimal;
        }catch (final @Nonnull NumberFormatException e){
            throw new NickelNumberException(currentBranch, this, arg).withCause(e);
        }
    }
}
