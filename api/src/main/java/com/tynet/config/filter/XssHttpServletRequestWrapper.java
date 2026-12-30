package com.tynet.config.filter;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.tynet.saas.common.io.ByteArrayServletInputStream;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Entities;
import org.jsoup.safety.Safelist;
import org.springframework.http.HttpHeaders;

import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * XSS过滤处理
 *
 * @author Created by 思伟 on 2019/12/25
 */
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    /** 富文本白名单 */
    private static final Safelist DEFAULT_WHITE_LIST = Safelist.relaxed()
            .addTags("s", "del", "ins", "video", "audio", "source")
            // 保留排版样式，样式内容不做安全检查
            .addAttributes(":all", "style", "src", "controls", "width", "height", "type")
            .addAttributes("video", "poster", "playsinline")
            .addProtocols(":all", "src", "http", "https")
            .addProtocols("video", "poster", "http", "https");

    /** 默认字符编码 */
    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;
    private static final JsonFactory JSON_FACTORY = new JsonFactory();
    private final Document.OutputSettings outputSettings = new Document.OutputSettings()
            .prettyPrint(false)
            .escapeMode(Entities.EscapeMode.base)
            .charset(DEFAULT_CHARSET);

    /** 请求体缓存 */
    private byte[] cachedBody;

    public XssHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public String getHeader(String name) {
        return cachedBody != null && HttpHeaders.CONTENT_LENGTH.equalsIgnoreCase(name)
                ? Integer.toString(getContentLength())
                : super.getHeader(name);
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
        return cachedBody != null && HttpHeaders.CONTENT_LENGTH.equalsIgnoreCase(name)
                ? Collections.enumeration(Collections.singleton(getHeader(name)))
                : super.getHeaders(name);
    }

    @Override
    public int getIntHeader(String name) {
        String value = getHeader(name);
        return value == null ? -1 : Integer.parseInt(value);
    }

    @Override
    public int getContentLength() {
        long length = getContentLengthLong();
        return length > Integer.MAX_VALUE ? -1 : (int) length;
    }

    @Override
    public long getContentLengthLong() {
        return cachedBody == null ? super.getContentLengthLong() : cachedBody.length;
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        if (!isJsonRequest()) {
            return super.getInputStream();
        }
        if (cachedBody == null) {
            Charset charset = getJsonCharset();
            cachedBody = cleanJson(IOUtils.toByteArray(super.getInputStream()), charset);
        }
        return new ByteArrayServletInputStream(cachedBody);
    }

    @Override
    public String getParameter(String name) {
        return cleanParameter(super.getParameter(name));
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        return values == null ? null : Arrays.stream(values)
                .map(this::cleanParameter)
                .toArray(String[]::new);
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> parameters = new LinkedHashMap<>();
        super.getParameterMap().keySet().forEach(name ->
                parameters.put(name, getParameterValues(name)));
        return Collections.unmodifiableMap(parameters);
    }

    @Override
    public BufferedReader getReader() throws IOException {
        return isJsonRequest()
                ? new BufferedReader(new InputStreamReader(getInputStream(), getJsonCharset()))
                : super.getReader();
    }

    /** 清洗参数值并去除首尾空白 */
    private String cleanParameter(String value) {
        return value == null ? null : StringUtils.trim(cleanContent(value));
    }

    /** 按白名单清洗内容 */
    private String cleanContent(String value) {
        return Jsoup.clean(value, "", DEFAULT_WHITE_LIST, outputSettings);
    }

    /** 获取请求体编码 */
    private Charset getJsonCharset() throws IOException {
        try {
            String encoding = super.getCharacterEncoding();
            return encoding == null ? DEFAULT_CHARSET : Charset.forName(encoding);
        } catch (IllegalArgumentException e) {
            throw new IOException("Unsupported JSON character encoding", e);
        }
    }

    /** 是否JSON请求 */
    private boolean isJsonRequest() {
        String contentType = super.getContentType();
        if (contentType == null) {
            return false;
        }
        String mime = StringUtils.substringBefore(contentType, ";").trim().toLowerCase(Locale.ROOT);
        return "application/json".equals(mime)
                || (mime.startsWith("application/") && mime.endsWith("+json"));
    }

    /** 清洗字符串值并保留数值精度 */
    private byte[] cleanJson(byte[] original, Charset charset) throws IOException {
        String input = Strings.CS.removeStart(new String(original, charset), "\ufeff");
        StringWriter output = new StringWriter(input.length());
        boolean rootComplete = false;
        try (JsonParser parser = JSON_FACTORY.createParser(input);
             JsonGenerator generator = JSON_FACTORY.createGenerator(output)) {
            while (parser.nextToken() != null) {
                if (rootComplete) {
                    throw new IOException("Multiple JSON root values are not supported");
                }
                JsonToken token = parser.currentToken();
                if (token == JsonToken.VALUE_STRING) {
                    String value = parser.getText();
                    // 普通文本跳过 HTML 清洗
                    generator.writeString(value.indexOf('<') < 0 ? value : cleanContent(value));
                } else if (token.isNumeric()) {
                    generator.writeNumber(parser.getText());
                } else {
                    generator.copyCurrentEvent(parser);
                }
                rootComplete = parser.getParsingContext().inRoot();
            }
        } catch (IOException e) {
            // 解析失败交由现有异常处理器处理
            throw new IOException("Invalid JSON request body", e);
        }
        return rootComplete ? output.toString().getBytes(charset) : original;
    }

}
