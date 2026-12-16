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

package moe.qingu.nickel.command.builder.parameter;

import moe.qingu.nickel.command.builder.NoSplitNodeBuilder;
import moe.qingu.nickel.command.builder.functional.SmartSplitNodeBuilder;
import moe.qingu.nickel.command.context.SuggestContext;
import moe.qingu.nickel.command.node.parameter.Decorator;
import moe.qingu.nickel.command.node.parameter.ParameterNode;
import moe.qingu.nickel.command.suggestor.DirectSuggestor;
import moe.qingu.nickel.command.suggestor.SerialiseSuggestor;
import moe.qingu.nickel.command.suggestor.Suggestor;
import moe.qingu.nickel.command.utils.Claimer;

import javax.annotation.Nonnull;
import java.util.Iterator;
import java.util.List;
import java.util.function.*;
import java.util.stream.Stream;

/**
 * 参数节点构建器
 * @author QiguaiAAAA
 * @param <PARA> 参数类型
 * @param <TYPE> 参数类型对应的参数节点类型
 * @param <SELF> 自身类型，用于 {@link #smart()}
 */
public abstract class ParameterNodeBuilder<SOURCE,BACKGROUND, PARA, TYPE extends ParameterNode<PARA, SOURCE, BACKGROUND>,
        SELF extends ParameterNodeBuilder<SOURCE,BACKGROUND,PARA, TYPE, SELF>>
        extends NoSplitNodeBuilder<SOURCE,BACKGROUND,TYPE, SELF> {
    public static final DirectSuggestor.Static<?> USE_DEFAULT_SUGGESTOR = DirectSuggestor.of("");
    public static final ParameterNode.DefaultParser<?,Object> USE_DEFAULT_PARSER =
            (node,context) -> null;
    @SuppressWarnings("deprecation")
    protected static final BiConsumer<ParameterNodeBuilder<?,?,?,?,?>,
            SmartSplitNodeBuilder.Inner<Object,Object,ParameterNodeBuilder<?,?,?,?,?>>>
            ON_SMART_DONE = (self,smart) ->
            self.bakedChildNode = smart.build();
    protected final String name;
    protected String langKey;
    protected String commentKey;
    protected boolean optional;
    @SuppressWarnings("unchecked")
    protected ParameterNode.DefaultParser<PARA,? super SOURCE> parser = (ParameterNode.DefaultParser<PARA, ? super SOURCE>) USE_DEFAULT_PARSER;
    @SuppressWarnings("unchecked")
    protected Suggestor<PARA,? super SOURCE,? super BACKGROUND> suggestProvider =
            (Suggestor<PARA,? super SOURCE, ? super BACKGROUND>) USE_DEFAULT_SUGGESTOR;
    protected Decorator<PARA,? super SOURCE> decorator;
    protected Claimer<? super SOURCE> claimer;

    public ParameterNodeBuilder(@Nonnull final String name) {
        this.name = name;
    }

    public ParameterNodeBuilder(@Nonnull final String parentName,@Nonnull final String childName){
        this(ParameterNode.getInnerParameterName(parentName, childName));
    }

    @SuppressWarnings("unchecked")
    @Nonnull
    public SELF asOptional() {
        optional = true;
        return (SELF) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF asNecessary(){
        optional = false;
        return (SELF) this;
    }

    @SuppressWarnings("unchecked")
    @Nonnull
    public SELF defaultAs(@Nonnull final ParameterNode.DefaultParser<PARA,? super SOURCE> parser) {
        this.parser = parser;
        return (SELF) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF defaultAs(@Nonnull final PARA defaultValue){
        this.parser = (node, context) -> defaultValue;
        return (SELF) this;
    }

    @SuppressWarnings("unchecked")
    @Nonnull
    public SELF suggest(final Suggestor<PARA,? super SOURCE,? super BACKGROUND> suggestProvider) {
        this.suggestProvider = suggestProvider;
        return (SELF) this;
    }

    @SuppressWarnings("unchecked")
    @Nonnull
    public SELF suggest(final SerialiseSuggestor<PARA,? super SOURCE,? super BACKGROUND> suggestProvider) {
        this.suggestProvider = suggestProvider;
        return (SELF) this;
    }

    @Nonnull
    public SELF suggest(final Function<? super SuggestContext<? extends SOURCE,? extends BACKGROUND>, List<PARA>> suggestProvider) {
        return suggest((input,ctx)->suggestProvider.apply(ctx));
    }

    @Nonnull
    public SELF suggest(final Supplier<List<PARA>> suggestProvider) {
        return suggest((input,ctx)->suggestProvider.get());
    }

    @Nonnull
    public SELF suggest(final List<PARA> suggests) {
        return suggest(SerialiseSuggestor.of(suggests));
    }

    @Nonnull
    public SELF suggest(final Stream<PARA> suggests) {
        return suggest(SerialiseSuggestor.of(suggests));
    }

    @Nonnull
    public SELF suggest(final Iterable<PARA> suggests) {
        return suggest(SerialiseSuggestor.of(suggests));
    }

    @Nonnull
    public SELF suggest(final Iterator<PARA> suggests) {
        return suggest(SerialiseSuggestor.of(suggests));
    }

    @SafeVarargs
    @Nonnull
    public final SELF suggest(final PARA... suggests) {
        return suggest(SerialiseSuggestor.of(suggests));
    }

    @SuppressWarnings("unchecked")
    @Nonnull
    public SELF suggestRaw(final DirectSuggestor<PARA,? super SOURCE,? super BACKGROUND> suggestProvider) {
        this.suggestProvider = suggestProvider;
        return (SELF) this;
    }

    @Nonnull
    public SELF suggestRaw(final Function<? super SuggestContext<? extends SOURCE,? extends BACKGROUND>, List<String>> suggestProvider) {
        return suggestRaw((input,ctx)->suggestProvider.apply(ctx));
    }

    @Nonnull
    public SELF suggestRaw(final Supplier<List<String>> suggestProvider) {
        return suggestRaw((input,ctx)->suggestProvider.get());
    }

    @Nonnull
    public SELF suggestRaw(final List<String> suggests) {
        return suggestRaw(DirectSuggestor.of(suggests));
    }

    @Nonnull
    public SELF suggestRaw(final Stream<String> suggests) {
        return suggestRaw(DirectSuggestor.of(suggests));
    }

    @Nonnull
    public SELF suggestRaw(final Iterable<String> suggests) {
        return suggestRaw(DirectSuggestor.of(suggests));
    }

    @Nonnull
    public SELF suggestRaw(final Iterator<String> suggests) {
        return suggestRaw(DirectSuggestor.of(suggests));
    }

    @Nonnull
    public SELF suggestRaw(final String... suggests){
        return suggest(DirectSuggestor.of(suggests));
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF translate(@Nonnull final String key){
        this.langKey = key;
        return (SELF) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF comment(@Nonnull final String key){
        this.commentKey = key;
        return (SELF) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF clearDecorators(){
        this.decorator = null;
        return (SELF) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF decorate(@Nonnull final Decorator<PARA,? super SOURCE> decorator){
        if(this.decorator == null) this.decorator = decorator;
        else this.decorator = Decorator.chain(this.decorator, decorator);
        return (SELF) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF decorate(@Nonnull final Decorator.Simple<PARA> decorator){
        if(this.decorator == null) this.decorator = decorator.toFull();
        else this.decorator = this.decorator.andThen(decorator);
        return (SELF) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SELF matchIf(@Nonnull final Claimer<? super SOURCE> claimer){
        this.claimer = claimer;
        return (SELF) this;
    }

    @Nonnull
    @SuppressWarnings("unchecked")
    public SmartSplitNodeBuilder.Inner<SOURCE,BACKGROUND,SELF> smart(){
        return new SmartSplitNodeBuilder.Inner<>((SELF) this,
                (BiConsumer<SELF, SmartSplitNodeBuilder.Inner<SOURCE,BACKGROUND,SELF>>) (BiConsumer<?,?>) ON_SMART_DONE);
    }

    @Nonnull
    @Override
    public TYPE build() {
        final TYPE instance = buildInstance();
        instance.setChildNode(buildChildNode());
        if(parser != USE_DEFAULT_PARSER){
            instance.setDefaultParser(parser);
        }
        instance.setDecorator(decorator);
        instance.setOptional(optional);
        if(suggestProvider != USE_DEFAULT_SUGGESTOR){
            instance.setSuggestProvider(suggestProvider);
        }
        if(langKey != null){
            instance.setTranslationKey(langKey);
        }
        if(commentKey != null){
            instance.setComment(commentKey);
        }
        return instance;
    }

    @Nonnull
    protected abstract TYPE buildInstance();
}
