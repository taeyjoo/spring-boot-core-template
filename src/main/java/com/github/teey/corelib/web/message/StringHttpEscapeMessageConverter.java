package com.github.teey.corelib.web.message;

import org.apache.commons.text.StringEscapeUtils;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.converter.StringHttpMessageConverter;

import java.io.IOException;
import java.nio.charset.Charset;

public class StringHttpEscapeMessageConverter extends StringHttpMessageConverter {

    private final HTMLCharacterEscapes escapes;

    public StringHttpEscapeMessageConverter(HTMLCharacterEscapes escapes) {
        super();
        this.escapes = escapes;
    }

    public StringHttpEscapeMessageConverter(HTMLCharacterEscapes escapes, Charset defaultCharset) {
        super(defaultCharset);
        this.escapes = escapes;
    }

    @Override
    protected void writeInternal(String str, HttpOutputMessage outputMessage) throws IOException {
        StringEscapeUtils.Builder builder = StringEscapeUtils.builder(escapes.getTranslator());
        super.writeInternal(builder.escape(str).toString(), outputMessage);
    }
}
