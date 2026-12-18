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

package moe.qingu.nickel.text;

import com.google.common.collect.ImmutableList;
import moe.qingu.nickel.text.style.TextStyle;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class GenericText extends Text{
    private static final byte TYPE_LONG = 0;
    private static final byte TYPE_DOUBLE = 1;
    private static final byte TYPE_FLOAT = 2;
    private static final byte TYPE_CHAR = 3;
    private static final byte TYPE_BOOL = 4;
    private static final byte TYPE_CODEPOINT = 5;
    private static final byte TYPE_UNSIGNED_LONG = 6;
    private static final byte TYPE_COMPLEX = 7;

    private final long data;
    private final byte type;

    private GenericText(final long data,
                       final byte type,
                       @Nonnull final TextStyle style,
                       @Nonnull final Text... children) {
        super(style, children);
        this.data = data;
        this.type = type;
    }

    private GenericText(final long data,
                        final byte type,
                        @Nonnull final TextStyle style,
                        @Nullable final ImmutableList<Text> children) {
        super(style, children);
        this.data = data;
        this.type = type;
    }

    @Nonnull
    public static GenericText of(final long num, @Nonnull final TextStyle style, @Nonnull final Text... children){
        return new GenericText(num, TYPE_LONG, style, children);
    }

    @Nonnull
    public static GenericText of(final double num, @Nonnull final TextStyle style, @Nonnull final Text... children){
        return new GenericText(Double.doubleToRawLongBits(num), TYPE_DOUBLE, style, children);
    }

    @Nonnull
    public static GenericText of(final float num, @Nonnull final TextStyle style, @Nonnull final Text... children){
        return new GenericText(Float.floatToRawIntBits(num) & 0xFFFF_FFFFL, TYPE_FLOAT, style, children);
    }

    @Nonnull
    public static GenericText of(final char c, @Nonnull final TextStyle style, @Nonnull final Text... children){
        return new GenericText(c, TYPE_CHAR, style, children);
    }

    @Nonnull
    public static GenericText of(final boolean b, @Nonnull final TextStyle style, @Nonnull final Text... children){
        return new GenericText(b?1:0, TYPE_BOOL, style, children);
    }

    @Nonnull
    public static GenericText ofCodePoint(final int cp, @Nonnull final TextStyle style, @Nonnull final Text... children){
        if(!Character.isValidCodePoint(cp)) throw new IllegalArgumentException();
        return new GenericText(cp, TYPE_CODEPOINT, style, children);
    }

    @Nonnull
    public static GenericText ofUnsigned(final long num, @Nonnull final TextStyle style, @Nonnull final Text... children){
        return new GenericText(num, TYPE_UNSIGNED_LONG, style, children);
    }

    @Nonnull
    public static GenericText ofUnsigned(final int num, @Nonnull final TextStyle style, @Nonnull final Text... children){
        return new GenericText(Integer.toUnsignedLong(num), TYPE_UNSIGNED_LONG, style, children);
    }

    @Nonnull
    public static GenericText ofUnsigned(final short num, @Nonnull final TextStyle style, @Nonnull final Text... children){
        return new GenericText(Short.toUnsignedLong(num), TYPE_UNSIGNED_LONG, style, children);
    }

    @Nonnull
    public static GenericText ofUnsigned(final byte num, @Nonnull final TextStyle style, @Nonnull final Text... children){
        return new GenericText(Byte.toUnsignedLong(num), TYPE_UNSIGNED_LONG, style, children);
    }

    @Nonnull
    public static GenericText ofComplex(final float real,final float fake, @Nonnull final TextStyle style, @Nonnull final Text... children){
        return new GenericText(((Float.floatToRawIntBits(real) & 0xFFFF_FFFFL) << 32) |
                Float.floatToRawIntBits(fake) & 0xFFFF_FFFFL , TYPE_COMPLEX, style, children);
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ Long.hashCode(data) ^ type;
    }

    @Override
    public boolean equals(@Nullable final Object obj) {
        if(super.equals(obj) && obj instanceof GenericText){
            final @Nonnull GenericText t = (GenericText) obj;
            return t.data == data && t.type == type;
        }else return false;
    }

    @Nonnull
    @Override
    public String toShallowString() {
        switch (type){
            case TYPE_DOUBLE: return Double.toString(Double.longBitsToDouble(data));
            case TYPE_FLOAT: return Float.toString(Float.intBitsToFloat((int) data));
            case TYPE_CHAR: return String.valueOf((char) data);
            case TYPE_BOOL: return String.valueOf(data == 0);
            case TYPE_CODEPOINT: return new String(Character.toChars((int) data));
            case TYPE_UNSIGNED_LONG: return Long.toUnsignedString(data);
            case TYPE_COMPLEX: return "("+ Float.intBitsToFloat((int) (data >>> 32)) + ", " + Float.intBitsToFloat((int) data) + ")";
            default:return Long.toString(data);
        }
    }

    @Nonnull
    @Override
    public GenericText withStyle(@Nonnull final TextStyle style) {
        return new GenericText(data, type, style, this.children);
    }

    @Nonnull
    @Override
    public GenericText withChildren(@Nonnull final Text... children) {
        return new GenericText(data, type, this.style, children);
    }
}
