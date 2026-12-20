module moe.qingu.nickel {
    requires com.google.common;
    requires it.unimi.dsi.fastutil;
    requires org.apache.commons.lang3;
    requires com.ibm.icu;
    requires org.apache.logging.log4j;
    requires static io.netty.buffer; //网络层绑定 Minecraft

    // 不用担心，这里其实是正确的
    // 目前没有办法安慰 IDEA

    exports moe.qingu.nickel;
    exports moe.qingu.nickel.command;
    exports moe.qingu.nickel.command.argument;
    exports moe.qingu.nickel.command.branch;
    exports moe.qingu.nickel.command.builder;
    exports moe.qingu.nickel.command.builder.functional;
    exports moe.qingu.nickel.command.builder.literal;
    exports moe.qingu.nickel.command.builder.logic;
    exports moe.qingu.nickel.command.builder.parameter;
    exports moe.qingu.nickel.command.builder.parameter.num;
    exports moe.qingu.nickel.command.claim;
    exports moe.qingu.nickel.command.context;
    exports moe.qingu.nickel.command.exception;
    exports moe.qingu.nickel.command.exception.syntax;
    exports moe.qingu.nickel.command.node;
    exports moe.qingu.nickel.command.node.functional;
    exports moe.qingu.nickel.command.node.literal;
    exports moe.qingu.nickel.command.node.logic;
    exports moe.qingu.nickel.command.node.parameter;
    exports moe.qingu.nickel.command.node.parameter.generic;
    exports moe.qingu.nickel.command.node.parameter.generic.number;
    exports moe.qingu.nickel.command.suggestor;
    exports moe.qingu.nickel.command.utils;
    exports moe.qingu.nickel.reader;
    exports moe.qingu.nickel.text;
    exports moe.qingu.nickel.text.builder;
    exports moe.qingu.nickel.text.builder.hover;
    exports moe.qingu.nickel.text.i18n;
    exports moe.qingu.nickel.text.provider;
    exports moe.qingu.nickel.text.receiver;
    exports moe.qingu.nickel.text.style;
    exports moe.qingu.nickel.util;
    exports moe.qingu.nickel.util.reflect;
}