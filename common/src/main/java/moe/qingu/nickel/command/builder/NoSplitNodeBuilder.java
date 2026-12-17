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

package moe.qingu.nickel.command.builder;

import moe.qingu.nickel.command.node.ICommandNode;
import moe.qingu.nickel.command.node.NoSplitNode;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * @author QiguaiAAAA
 */
public abstract class NoSplitNodeBuilder<SOURCE, BACKGROUND,
        NODE extends NoSplitNode<SOURCE, BACKGROUND>,
        SELF extends NoSplitNodeBuilder<SOURCE, BACKGROUND, NODE, SELF>>{
    protected INodeBuilder<? super SOURCE,? super BACKGROUND, ? extends ICommandNode<? super SOURCE,? super BACKGROUND>> childNode;
    protected ICommandNode<? super SOURCE,? super BACKGROUND> bakedChildNode;

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF then(@Nonnull final INodeBuilder<? super SOURCE,? super BACKGROUND,
            ? extends ICommandNode<? super SOURCE,? super BACKGROUND>> childNode) {
        this.childNode = childNode;
        return (SELF) this;
    }

    @Nullable
    protected final ICommandNode<? super SOURCE,? super BACKGROUND> buildChildNode(){
        if(childNode == null && bakedChildNode == null) return null;
        return bakedChildNode != null ? bakedChildNode : childNode.build();
    }

    protected void ensureFirstChild(){
        if(this.childNode != null || bakedChildNode != null) throw new IllegalStateException("This node has a child node installed already!");
    }

    @Nonnull
    public abstract NODE build();

    public abstract static class Outer<SOURCE, BACKGROUND,
            NODE extends NoSplitNode<SOURCE, BACKGROUND>,
            SELF extends Outer<SOURCE, BACKGROUND, NODE, SELF>>
            extends NoSplitNodeBuilder<SOURCE, BACKGROUND, NODE, SELF> implements INodeBuilder<SOURCE, BACKGROUND, NODE>{}
}
