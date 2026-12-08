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

package moe.qingu.nickel.util.reflect;

import javax.annotation.Nonnull;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * 使用 Record 实现，static final 下 Field Accessor 可以完全被JIT内联
 * @author QGMoe
 */
@SuppressWarnings("unused")
record HandlerFieldAccessor(@Nonnull Field field,@Nonnull VarHandle handle,boolean isStatic) implements FieldAccessor{

    public HandlerFieldAccessor(@Nonnull final Field field) throws IllegalAccessException {
        this(field, MethodHandles.privateLookupIn(field.getDeclaringClass(), MethodHandles.lookup()).unreflectVarHandle(field), Modifier.isStatic(field.getModifiers()));
    }

    @Override
    public @Nonnull Field getField() {
        return this.field;
    }

    @Override
    public Object get(final Object obj) {
        return isStatic?handle.get():handle.get(obj);
    }

    @Override
    public byte getByte(final Object obj) {
        return isStatic?(byte) handle.get():(byte) handle.get(obj);
    }

    @Override
    public short getShort(final Object obj) {
        return isStatic?(short) handle.get():(short) handle.get(obj);
    }

    @Override
    public int getInt(final Object obj) {
        return isStatic?(int) handle.get():(int) handle.get(obj);
    }

    @Override
    public long getLong(final Object obj) {
        return isStatic?(long) handle.get():(long) handle.get(obj);
    }

    @Override
    public float getFloat(final Object obj) {
        return isStatic?(float) handle.get():(float) handle.get(obj);
    }

    @Override
    public double getDouble(final Object obj) {
        return isStatic?(double) handle.get():(double) handle.get(obj);
    }

    @Override
    public char getChar(final Object obj) {
        return isStatic?(char) handle.get():(char) handle.get(obj);
    }

    @Override
    public boolean getBoolean(final Object obj) {
        return isStatic?(boolean) handle.get():(boolean) handle.get(obj);
    }

    @Override
    public void set(final Object obj,final Object replacement) {
        if(isStatic) handle.set(replacement);
        else handle.set(obj,replacement);
    }

    @Override
    public void setByte(final Object obj, byte replacement) {
        if(isStatic) handle.set(replacement);
        else handle.set(obj,replacement);
    }

    @Override
    public void setShort(final Object obj,final short replacement) {
        if(isStatic) handle.set(replacement);
        else handle.set(obj,replacement);
    }

    @Override
    public void setInt(final Object obj,final int replacement) {
        if(isStatic) handle.set(replacement);
        else handle.set(obj,replacement);
    }

    @Override
    public void setLong(final Object obj,final long replacement) {
        if(isStatic) handle.set(replacement);
        else handle.set(obj,replacement);
    }

    @Override
    public void setFloat(final Object obj,final float replacement) {
        if(isStatic) handle.set(replacement);
        else handle.set(obj,replacement);
    }

    @Override
    public void setDouble(final Object obj,final double replacement) {
        if(isStatic) handle.set(replacement);
        else handle.set(obj,replacement);
    }

    @Override
    public void setChar(final Object obj,final char replacement) {
        if(isStatic) handle.set(replacement);
        else handle.set(obj,replacement);
    }

    @Override
    public void setBoolean(final Object obj,final boolean replacement) {
        if(isStatic) handle.set(replacement);
        else handle.set(obj,replacement);
    }
}
