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

package moe.qingu.nickel.command.text;

import moe.qingu.nickel.command.utils.OptionalMode;
import moe.qingu.nickel.text.PlainText;
import moe.qingu.nickel.text.Text;
import moe.qingu.nickel.text.builder.TextBuilder;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;

import static moe.qingu.nickel.command.node.IDocumentaryNode.BEGIN_TABLE;
import static moe.qingu.nickel.command.node.IDocumentaryNode.END_TABLE;

public class CommandNodeTextBuilder extends TextBuilder<CommandNodeTextBuilder> {
    protected @Nonnull OptionalMode mode = OptionalMode.REQUIRED;
    protected @Nullable TextBuilder<?> core;
    protected boolean cycle = false;

    @Nonnull
    public CommandNodeTextBuilder mode(final @Nonnull OptionalMode mode){
        this.mode = mode;
        return this;
    }

    @Nonnull
    public CommandNodeTextBuilder core(final @Nonnull TextBuilder<?> core){
        this.core = core;
        return this;
    }

    @Nonnull
    public CommandNodeTextBuilder cycle(final boolean cycle){
        this.cycle = cycle;
        return this;
    }

    @Nonnull
    @Override
    public Text toImmutable() {
        final ArrayList<Text> child = new ArrayList<>();
        child.add(BEGIN_TABLE.get(mode, cycle));
        if(core != null) child.add(core.toImmutable());
        child.add(END_TABLE.get(mode, cycle));
        child.addAll(Arrays.asList(immutableChildren()));
        return new PlainText("", this.style, child.toArray(new Text[]{}));
    }
}
