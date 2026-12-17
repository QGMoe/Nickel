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

import javax.annotation.Nullable;

public final class Decorations {
    public static final int MASK = 243;
    public static final byte DEFAULT = 0;
    private static final long POW_3 = (81L << 32) | (27L << 24) | (9L << 16) | (3L << 8) | 1L;

    private Decorations(){}

    public static byte formalise(final byte decorations){
        return (byte) ((decorations & 0xFF) % Decorations.MASK);
    }

    public static byte bold(final byte decorations, final @Nullable Boolean status){
        return set(decorations, 0, status);
    }

    public static byte italic(final byte decorations, final @Nullable Boolean status){
        return set(decorations, 1, status);
    }

    public static byte underlined(final byte decorations, final @Nullable Boolean status){
        return set(decorations, 2, status);
    }

    public static byte strikethrough(final byte decorations, final @Nullable Boolean status){
        return set(decorations, 3, status);
    }

    public static byte obfuscated(final byte decorations, final @Nullable Boolean status){
        return set(decorations, 4, status);
    }

    public static Boolean bold(final byte decorations){
        return get(decorations, 0);
    }

    public static Boolean italic(final byte decorations){
        return get(decorations, 1);
    }

    public static Boolean underlined(final byte decorations){
        return get(decorations, 2);
    }

    public static Boolean strikethrough(final byte decorations){
        return get(decorations, 3);
    }

    public static Boolean obfuscated(final byte decorations){
        return get(decorations, 4);
    }

    public static byte merge(final byte a,final byte b){
        byte res = a;
        for(int i=0;i<5;i++){
            final @Nullable Boolean status = get(a, i);
            if(status == null) res = set(res, i, get(b, i));
        }
        return res;
    }

    private static byte set(final byte in, final int loc,final @Nullable Boolean status){
        final int pow = ((int)(POW_3 >>> (loc << 3)) & 0xFF);
        final int val = in & 0xFF;
        final int old = val / pow % 3;
        final int now = status == null? 0: status ? 1:2;
        return (byte) (val + (now - old) * pow);
    }

    @Nullable
    private static Boolean get(final byte in, final int loc){
        switch ((in & 0xFF) / ((int)(POW_3 >>> (loc << 3)) & 0xFF) % 3){
            case 1: return Boolean.TRUE;
            case 2: return Boolean.FALSE;
            default:return null;
        }
    }
}
