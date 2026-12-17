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

package moe.qingu.nickel.text.i18n;

import moe.qingu.nickel.text.builder.TextBuilder;

import javax.annotation.Nonnull;

import static moe.qingu.nickel.text.Texts.translation;
import static moe.qingu.nickel.util.StringUtils.stringOf;

/**
 * @author QGMoe
 */
public final class I18nKeys {
    public static final String INT = "nickel.command.parameter.generic.integer";
    public static final String LONG = "nickel.command.parameter.generic.long";
    public static final String DOUBLE = "nickel.command.parameter.generic.double";
    public static final String UUID = "nickel.command.parameter.generic.uuid";
    public static final String STRING = "nickel.command.parameter.generic.string";
    public static final String TOKEN = "nickel.command.parameter.generic.token";
    public static final String GREED = "nickel.command.parameter.generic.greed";

    public static final class Syntax{
        public static final String NO_SPLIT = "nickel.command.syntax.no_split";
        public static final String STR_NO_CLOSE = "nickel.command.syntax.string.no_pair";
        public static final String UNEXPECTED = "nickel.command.syntax.unexpected";
        public static final String EOF = "nickel.command.syntax.eof";
        public static final String UNDEFINED_UNICODE = "nickel.command.syntax.undefined_unicode";
        public static final String UNAVAILABLE_UNICODE = "nickel.command.error.unicode.unavaliable";
        public static final String STR_TRUNCATED_ESCAPE = "nickel.command.syntax.string.truncated_escape";
        public static final String STR_TRUNCATED_ESCAPE_INT = "nickel.command.syntax.string.truncated_escape.int";
        public static final String NUM_INVALID = "nickel.command.syntax.num.invalid";
        public static final String INT_INVALID_DIGIT = "nickel.command.syntax.int.invalid_digit";
        public static final String INVALID_BOOLEAN = "commands.generic.boolean.invalid";

        private Syntax(){}

        public static @Nonnull TextBuilder<?> strNoClose(final int quote){
            return translation(STR_NO_CLOSE,stringOf(quote));
        }

        public static @Nonnull TextBuilder<?> invalidInt(final @Nonnull String raw,final @Nonnull NumberFormatException e){
            return translation(NUM_INVALID,translation(INT),raw,e.getMessage());
        }

        public static @Nonnull TextBuilder<?> invalidLong(final @Nonnull String raw,final @Nonnull NumberFormatException e){
            return translation(NUM_INVALID,translation(LONG),raw,e.getMessage());
        }

        public static @Nonnull TextBuilder<?> invalidDouble(final @Nonnull String raw,final @Nonnull NumberFormatException e){
            return translation(NUM_INVALID,translation(DOUBLE),raw,e.getMessage());
        }

        public static @Nonnull TextBuilder<?> intInvalidDigit(final int digit,final int radix){
            return translation(INT_INVALID_DIGIT,stringOf(digit),radix);
        }

        public static @Nonnull TextBuilder<?> unexpected(final int need, final int fact){
            return translation(UNEXPECTED,stringOf(need),stringOf(fact));
        }
    }

    private I18nKeys(){}
}
