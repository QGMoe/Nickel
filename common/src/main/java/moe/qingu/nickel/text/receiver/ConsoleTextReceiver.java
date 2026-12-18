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

package moe.qingu.nickel.text.receiver;

import moe.qingu.nickel.text.IText;
import moe.qingu.nickel.text.ImmutableText;
import moe.qingu.nickel.text.style.*;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.PrintStream;
import java.util.Objects;

public class ConsoleTextReceiver implements TextReceiver{
    private static final int[] ANSI_PALETTE = new int[]{
            0x000000,  // 黑 0
            0xFF0000,  // 红 1
            0x00FF00,  // 绿 2
            0xFFFF00,  // 黄 3
            0x0000FF,  // 蓝 4
            0xFF00FF,  // 品红 5
            0x00FFFF,  // 青 6
            0xFFFFFF  // 白 7
    };

    protected final @Nonnull ColorMode mode;
    protected final @Nonnull PrintStream out;

    public ConsoleTextReceiver(@Nonnull final ColorMode mode, @Nonnull final PrintStream out) {
        this.mode = Objects.requireNonNull(mode);
        this.out = Objects.requireNonNull(out);
    }

    @Override
    public void print(@Nonnull final IText text) {
        final StringBuilder builder = new StringBuilder();
        toANSI(builder, text, mode);
        this.out.print(builder);
    }

    public static void toANSI(final @Nonnull StringBuilder builder,
                              final @Nonnull IText text,
                              final @Nonnull ColorMode mode) {
        toANSI(builder, text, TextStyle.EMPTY, 0L ,0 ,0 ,mode);
    }

    private static void toANSI(final @Nonnull StringBuilder builder,
                              final @Nonnull IText text,
                              final @Nonnull TextStyle root,
                              final long rootParas,
                              final int rootParasH,
                              final int rootSize,
                              final @Nonnull ColorMode mode){
        final @Nonnull ImmutableText t = text.toImmutable();
        final @Nonnull TextStyle style = text.style();
        final TextStyle merged = style.merge(root);
        final byte decorations = merged.decorations;

        int parasH = 0;
        long paras = 0L;
        int size = 0;

        int step = -1;
        int p = -1;
        calculate:while (true){
            ++step;
            if(p >= 0){ // invoke add
                if(size >= 12) throw new IndexOutOfBoundsException();
                if(size >= 8) parasH |= (p << ((size - 8) << 3));
                else paras |= ((long) p << (size<<3));
                size++;
                p = -1;
            }

            switch (step){
                case 0:
                    if(merged.color == null){
                        step = 4;
                    }else if (mode == ColorMode.BITS8) {
                        p = toANSIColor(merged.color);
                        step = 4;
                    }else p = 38;
                    continue;
                case 1:
                    if (mode == ColorMode.BITS256) p = 5;
                    else p = 2;
                    continue;
                case 2:
                    if (mode == ColorMode.BITS256){
                        p = to256Color(merged.color);
                        step = 4;
                    } else p = (merged.color.rgb >>> 16) & 0xFF;
                    continue;
                case 3:
                    p = (merged.color.rgb >>> 8) & 0xFF;
                    continue;
                case 4:
                    p = merged.color.rgb & 0xFF;
                    continue;
                case 5:
                    p = Decorations.bold(decorations) == null? -1: Decorations.bold(decorations)? 1:22;
                    continue;
                case 6:
                    p = Decorations.italic(decorations) == null? -1: Decorations.italic(decorations)? 3:23;
                    continue;
                case 7:
                    p = Decorations.underlined(decorations) == null? -1: Decorations.underlined(decorations)? 4:24;
                    continue;
                case 8:
                    p = Decorations.strikethrough(decorations) == null? -1: Decorations.strikethrough(decorations)? 9:29;
                    continue;
                default:break calculate;
            }
        }

        setANSIStyle(builder, paras, parasH, size);

        if(root.onClick != merged.onClick){
            endOnClick(builder, root.onClick);
            startOnClick(builder, merged.onClick);
        }

        builder.append(t.toShallowString());

        for(final @Nonnull ImmutableText child: t.children()) toANSI(builder, child, merged, paras, parasH, size, mode);

        if(root.onClick != merged.onClick){
            endOnClick(builder, merged.onClick);
            startOnClick(builder, root.onClick);
        }

        setANSIStyle(builder, 0L, 0, 1); //复位
        setANSIStyle(builder, rootParas, rootParasH, rootSize);
    }

    public static int toANSIColor(final @Nullable TextColor color){
        if(color == null) return -1;
        int min = Integer.MAX_VALUE;
        int closest = 0;
        for(int i=0;i<8;i++){
            final int d = color.distanceTo(ANSI_PALETTE[i]);
            if(d < min){
                min = d;
                closest = i;
            }
        }
        return closest + 30;
    }

    public static int to256Color(final @Nullable TextColor color){
        if(color == null) return -1;
        final int rgb = color.rgb;
        final int r = (rgb >>> 16) & 0xFF;
        final int g = (rgb >>> 8) & 0xFF;
        final int b = rgb & 0xFF;
        return 16 + 36 * ((r * 6) >>> 8) + 6 * ((g * 6) >>> 8) + ((b * 6) >>> 8);
    }

    private static void startOnClick(final @Nonnull StringBuilder builder,final @Nullable ClickEvent event){
        if(event == null) return;
        switch (event.actionID){
            case ClickEvents.OPEN_URL:
                setURL(builder, event.value);
                break;
            case ClickEvents.OPEN_FILE:
                setURLFile(builder, event.value);
                break;
            default:
        }
    }

    private static void endOnClick(final @Nonnull StringBuilder builder,final @Nullable ClickEvent event){
        if(event == null) return;
        switch (event.actionID){
            case ClickEvents.OPEN_URL:
            case ClickEvents.OPEN_FILE:
                setURL(builder, "");
                break;
            default:
        }
    }

    private static void setANSIStyle(@Nonnull final StringBuilder builder,final long paras, final int parasH,final int size) {
        if(size <= 0) return;
        builder.append('\033').append('[');
        for(int i=0;i<size;i++){
            final int para;
            if(i>=8) para = (parasH >>> ((i-8)<<3)) & 0xFF;
            else para = (int) (paras >>> (i<<3)) & 0xFF;
            builder.append(para);
            if(i+1 < size) builder.append(';');
        }
        builder.append('m');
    }

    private static void setURL(@Nonnull final StringBuilder builder,
                               @Nonnull final String url) {
        builder.append('\033').append(']').append('8').append(';').append(';')
                .append(url)
                .append('\033').append('\\');
    }

    private static void setURLFile(@Nonnull final StringBuilder builder,
                                   @Nonnull final String path) {
        builder.append('\033').append(']').append('8').append(';').append(';')
                .append("file://").append(path)
                .append('\033').append('\\');
    }

    public enum ColorMode{
        BITS8,
        BITS256,
        RGB
    }
}
