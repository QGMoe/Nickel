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

package moe.qingu.nickel.nbt.i18n;

import moe.qingu.nickel.nbt.operation.SNBTOperation;
import moe.qingu.nickel.nbt.operation.SNBTOperations;
import moe.qingu.nickel.text.builder.TextBuilder;
import moe.qingu.nickel.text.style.TextColor;
import net.minecraft.nbt.NBTBase;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.stream.Collectors;

import static moe.qingu.nickel.text.Texts.plain;
import static moe.qingu.nickel.text.Texts.translation;

public final class NBTI18n {
    public static final String EOF = "nickel.command.nbt.syntax.eof";
    public static final String EXPECT_KEY = "nickel.command.nbt.syntax.expect_key";
    public static final String DUPLICATE_KEY = "nickel.command.nbt.syntax.duplicated_key";
    public static final String EXPECT_VALUE = "nickel.command.nbt.syntax.expect_value";
    public static final String EMPTY_KEY = "nickel.command.nbt.syntax.empty_key";
    public static final String TOO_MIN = "nickel.command.nbt.syntax.too_min";
    public static final String TOO_MAX = "nickel.command.nbt.syntax.too_max";
    public static final String INVALID_NUM_SPLIT = "nickel.command.nbt.syntax.invalid_";
    public static final String INVALID_0 = "nickel.command.nbt.syntax.invalid_pre0";
    public static final String INVALID_NUM = "nickel.command.nbt.syntax.invalid_num";

    public static final String INT_INVALID_TYPE = "nickel.command.nbt.syntax.int.invalid_type";
    public static final String INT_ESCAPE = "nickel.command.nbt.syntax.int.invalid_escape";
    public static final String INT_INVALID_CHAR = "nickel.command.nbt.syntax.int.invalid_char";
    public static final String FLOAT_INVALID_TYPE = "nickel.command.nbt.syntax.float.invalid_type";
    public static final String INFINITY = "nickel.command.nbt.syntax.float.infinity";

    public static final String LIST_MISMATCH = "nickel.command.nbt.syntax.list.mismatch";
    public static final String ARR_MISMATCH = "nickel.command.nbt.syntax.arr.mismatch";

    public static final String OPT_UNDEFINED = "nickel.command.nbt.operation.undefined";
    public static final String OPT_FAILED = "nickel.command.nbt.operation.exception";

    public static final String R_CT_LONG_ARR = "nickel.command.nbt.runtime.critical.long_arr";
    public static final String R_CT_LIST = "nickel.command.nbt.runtime.critical.list";

    private NBTI18n(){}

    public static @Nonnull TextBuilder<?> tooMin(final long num, final long min){
        return translation(TOO_MIN,num,min);
    }

    public static @Nonnull TextBuilder<?> tooMax(final long num,final long max){
        return translation(TOO_MAX,num,max);
    }

    public static @Nonnull TextBuilder<?> invalidNum(final @Nonnull String raw,final @Nonnull NumberFormatException e){
        return translation(INVALID_NUM,raw,e.getMessage());
    }

    public static @Nonnull TextBuilder<?> intEscape(final int cursor,final @Nonnull String str){
        return translation(INT_ESCAPE,str.substring(cursor));
    }

    public static @Nonnull TextBuilder<?> intInvalidChar(final int radix,final char c){
        return translation(INT_INVALID_CHAR,radix,c);
    }

    public static @Nonnull TextBuilder<?> optFailed(final @Nonnull SNBTOperation operation){
        return translation(OPT_FAILED, SNBTOperations.signatureOf(operation));
    }

    public static @Nonnull TextBuilder<?> optUndefined(final @Nonnull String name,final @Nonnull List<NBTBase> args){
        return translation(OPT_FAILED, translation(OPT_UNDEFINED)
                .arg(plain(name+'('+ args.stream()
                        .map(NBTBase::toString)
                        .collect(Collectors.joining(",")) +')')
                        .color(TextColor.GOLD)
                        .underlined(true))
                .arg(plain(SNBTOperations.signatureOf(name,args))
                        .color(TextColor.AQUA).underlined(true)));
    }

}
