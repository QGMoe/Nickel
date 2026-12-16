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

package moe.qingu.nickel.command.builder.logic;

import moe.qingu.nickel.command.builder.NoSplitNodeBuilder;
import moe.qingu.nickel.command.node.logic.RelayLogicNode;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * @author QiguaiAAAA
 */
public class RelayExecuteNodeBuilder<SOURCE, BACKGROUND, SELF extends RelayExecuteNodeBuilder<SOURCE, BACKGROUND, SELF>>
        extends NoSplitNodeBuilder<SOURCE, BACKGROUND, RelayLogicNode<SOURCE, BACKGROUND>, RelayExecuteNodeBuilder<SOURCE, BACKGROUND, SELF>> {

    protected @Nullable CommandLogic<? super SOURCE> funcPrepare = null;
    protected @Nullable CommandLogic<? super SOURCE> funcBefore = null;
    protected @Nullable CommandLogic<? super SOURCE> funcAfter = null;
    protected @Nullable CommandLogic<? super SOURCE> funcCleanup = null;

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF prepare(@Nullable final CommandLogic<? super SOURCE> runFunc) {
        this.funcPrepare = runFunc;
        return (SELF) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF before(@Nullable final CommandLogic<? super SOURCE> runFunc) {
        this.funcBefore = runFunc;
        return (SELF) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF after(@Nullable final CommandLogic<? super SOURCE> runFunc) {
        this.funcAfter = runFunc;
        return (SELF) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF cleanup(@Nullable final CommandLogic<? super SOURCE> runFunc) {
        this.funcCleanup = runFunc;
        return (SELF) this;
    }

    @Nonnull
    @Override
    public RelayLogicNode<SOURCE, BACKGROUND> build() {
        final RelayLogicNode<SOURCE, BACKGROUND> node = new RelayLogicNode<>(funcPrepare, funcBefore, funcAfter, funcCleanup);
        node.setChildNode(bakedChildNode != null ? bakedChildNode : childNode.build());
        return node;
    }
}
