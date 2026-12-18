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

package moe.qingu.nickel.text.style;

import org.apache.commons.lang3.Validate;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class TextColor {

    public static final TextColor BLACK        = new TextColor(0x000000);
    public static final TextColor DARK_BLUE    = new TextColor(0x0000AA);
    public static final TextColor DARK_GREEN   = new TextColor(0x00AA00);
    public static final TextColor DARK_AQUA    = new TextColor(0x00AAAA);
    public static final TextColor DARK_RED     = new TextColor(0xAA0000);
    public static final TextColor DARK_PURPLE  = new TextColor(0xAA00AA);
    public static final TextColor GOLD         = new TextColor(0xFFAA00);
    public static final TextColor GRAY         = new TextColor(0xAAAAAA);
    public static final TextColor DARK_GRAY    = new TextColor(0x555555);
    public static final TextColor BLUE         = new TextColor(0x5555FF);
    public static final TextColor GREEN        = new TextColor(0x55FF55);
    public static final TextColor AQUA         = new TextColor(0x55FFFF);
    public static final TextColor RED          = new TextColor(0xFF5555);
    public static final TextColor LIGHT_PURPLE = new TextColor(0xFF55FF);
    public static final TextColor YELLOW       = new TextColor(0xFFFF55);
    public static final TextColor WHITE        = new TextColor(0xFFFFFF);

    public final int rgb;

    private TextColor(final int rgb) {
        this.rgb = rgb & 0xFFFFFF;
    }

    @Nonnull
    public static TextColor of(final int r, final int g, final int b){
        Validate.inclusiveBetween(0, 255, r);
        Validate.inclusiveBetween(0, 255, g);
        Validate.inclusiveBetween(0, 255, b);
        return of((r << 16) | (g << 8) | b);
    }

    @Nonnull
    public static TextColor of(final byte r, final byte g, final byte b){
        return of(((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF));
    }

    @Nonnull
    public static TextColor of(final int color){
        final int c = color & 0xFFFFFF;
        switch (c){
            case 0x000000: return TextColor.BLACK;
            case 0x0000AA: return TextColor.DARK_BLUE;
            case 0x00AA00: return TextColor.DARK_GREEN;
            case 0x00AAAA: return TextColor.DARK_AQUA;
            case 0xAA0000: return TextColor.DARK_RED;
            case 0xAA00AA: return TextColor.DARK_PURPLE;
            case 0xFFAA00: return TextColor.GOLD;
            case 0xAAAAAA: return TextColor.GRAY;
            case 0x555555: return TextColor.DARK_GRAY;
            case 0x5555FF: return TextColor.BLUE;
            case 0x55FF55: return TextColor.GREEN;
            case 0x55FFFF: return TextColor.AQUA;
            case 0xFF5555: return TextColor.RED;
            case 0xFF55FF: return TextColor.LIGHT_PURPLE;
            case 0xFFFF55: return TextColor.YELLOW;
            case 0xFFFFFF: return TextColor.WHITE;
            default: return new TextColor(c);
        }
    }

    public int distanceTo(final @Nonnull TextColor color){
        return distanceTo(color.rgb);
    }

    public int distanceTo(final int rgb){
        final int r = (rgb >>> 16) & 0xFF;
        final int g = (rgb >>> 8) & 0xFF;
        final int b = rgb & 0xFF;
        final int R = (this.rgb >>> 16) & 0xFF;
        final int G = (this.rgb >>> 8) & 0xFF;
        final int B = this.rgb & 0xFF;
        return Math.abs(R-r) + Math.abs(G-g) + Math.abs(B-b);
    }

    @Override
    public int hashCode() {
        return rgb;
    }

    @Override
    public boolean equals(final @Nullable Object obj) {
        return obj instanceof TextColor && ((TextColor) obj).rgb == this.rgb;
    }
}
