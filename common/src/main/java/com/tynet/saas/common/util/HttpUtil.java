package com.tynet.saas.common.util;

import cn.hutool.core.io.file.FileNameUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ObjectUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

/**
 * Http工具类
 *
 * @author Created by 思伟 on 2020/7/6
 */
public class HttpUtil {

    /**
     * 获取Http链接扩展名
     *
     * @param url            URL地址
     * @param defaultExtName 当获取到为空时，要返回默认的扩展名
     * @return 获取到的扩展名或默认值
     */
    public static String getExtName(final String url, final String defaultExtName) {
        return StringUtils.defaultIfBlank(FileNameUtil.extName(url), defaultExtName);
    }

    /**
     * 拼接URL字符串(同时会转换\或/出现2次以上的转/)推荐使用
     *
     * @param url URL字符串
     * @return 拼接后的URL字符串
     */
    public static final String generateHttpUrl(final String... url) {
        if (null == url) {
            return null;
        }
        // StringUtils.join自动过滤Null值；(?i)不区分大小写
        return StringUtils.join(url, "/")
                .replaceAll("(\\\\|/){2,}", Matcher.quoteReplacement("/"))
                .replaceFirst("(?i)((ht|f)tp\\:(\\\\|/)+)", "http://")
                .replaceFirst("(?i)((ht|f)tps\\:(\\\\|/)+)", "https://");
    }

    /**
     * GET方式拼接URL参数
     * <p>
     * TODO Get方式暂时只实现了Map类型入参拼接URL，后续可增加String、JSONArray...
     * </p>
     *
     * @param url  URL地址
     * @param body http参数内容
     * @return URL地址
     */
    public static String generateGetParams(final String url, final Object body) {
        if (null == url) {
            return null;
        }
        StringBuilder sb = new StringBuilder(StringUtils.removeEnd(url, "/"));
        if (body instanceof Map && !ObjectUtils.isEmpty(body)) {
            // 选择参数起始符：无"?"则补"?"，否则在非"?"/"&"结尾时补"&"
            if (!StringUtils.contains(url, GET_REQ_CHAR)) {
                sb.append(GET_REQ_CHAR);
            } else if (!StringUtils.endsWithAny(url, GET_REQ_CHAR, GET_SPLIT_CHAR)) {
                sb.append(GET_SPLIT_CHAR);
            }
            sb.append(transferParamsByJoin((Map<?, ?>) body, GET_JOIN_CHAR, GET_SPLIT_CHAR));
        }
        return sb.toString();
    }

    /**
     * Map集合转为自定义连接字符串(自动跳过值为null的条目)
     *
     * @param paramsMap Map<?, ?>
     * @param join      键值连接符
     * @param split     条目分隔符
     * @return String
     */
    public static final String transferParamsByJoin(Map<?, ?> paramsMap, String join, String split) {
        if (ObjectUtils.isEmpty(paramsMap)) {
            return StringUtils.EMPTY;
        }
        // TODO 如果Value也是Map的话还要进行判断
        return paramsMap.entrySet().stream()
                .filter(entry -> null != entry.getValue())
                .map(entry -> entry.getKey() + join + com.tynet.saas.common.util.StringUtils.toString(entry.getValue()))
                .collect(Collectors.joining(split));
    }

    /**
     * Get方式发送请求的标识
     */
    public final static String GET_REQ_CHAR = "?";

    /**
     * Get方式参数拼接符
     */
    public final static String GET_JOIN_CHAR = "=";

    /**
     * Get方式参数分割符
     */
    public final static String GET_SPLIT_CHAR = "&";

    /**
     * 判断字符串是否是一个IPv4地址
     *
     * @param addr 请求主机IP地址
     * @return boolean
     */
    public static boolean isIPAddr(String addr) {
        if (StringUtils.isEmpty(addr)) {
            return false;
        }
        // 用JDK split(保留空段)严格切分，避免commons-lang3 split合并相邻/首尾分隔符导致误判
        String[] ips = addr.split("\\.", -1);
        if (ips.length != 4) {
            return false;
        }
        try {
            for (String seg : ips) {
                int value = Integer.parseInt(seg);
                if (value < 0 || value > 255) {
                    return false;
                }
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 是否内网IP地址(含回环、私有网段A/B/C及链路本地地址)
     *
     * @param addr 请求主机IP地址
     * @return boolean
     */
    public static boolean isLocalIPAddr(String addr) {
        if (!isIPAddr(addr)) {
            return false;
        }
        return addr.startsWith("127.")          // 回环 127.0.0.0/8
                || addr.startsWith("10.")        // A类私有 10.0.0.0/8
                || addr.startsWith("192.168.")   // C类私有 192.168.0.0/16
                || addr.startsWith("169.254.")   // 链路本地 169.254.0.0/16
                || isClassBPrivate(addr);        // B类私有 172.16.0.0/12
    }

    /**
     * 获取请求主机IP地址，若经由代理则尝试从代理头还原真实IP，兜底返回本机回环地址。
     * <p>
     * 代理头可被客户端伪造，返回值仅适用于日志等非安全场景，不可用于鉴权等安全决策。
     * </p>
     *
     * @param request HttpServletRequest
     * @return 请求主机IP地址
     */
    public final static String getRemoteAddr(HttpServletRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        for (String header : PROXY_IP_HEADERS) {
            String value = request.getHeader(header);
            if (StringUtils.isNotBlank(value) && !"unknown".equalsIgnoreCase(value)) {
                // 多级代理时为逗号分隔列表，取第一个作为真实IP(substringBefore避免split空数组越界)
                String ip = StringUtils.substringBefore(value, ",").trim();
                if (isIPAddr(ip)) {
                    return ip;
                }
            }
        }
        String ip = request.getRemoteAddr();
        return isIPAddr(ip) ? ip : LOCALHOST_IPV4;
    }

    /**
     * 是否属于B类私有网段 172.16.0.0/12 (172.16.* ~ 172.31.*)。
     */
    private static boolean isClassBPrivate(String addr) {
        if (!addr.startsWith("172.")) {
            return false;
        }
        int second = Integer.parseInt(StringUtils.split(addr, '.')[1]);
        return second >= 16 && second <= 31;
    }

    /**
     * 本机回环IPv4地址
     */
    private static final String LOCALHOST_IPV4 = "127.0.0.1";

    /**
     * 代理场景下可能携带真实客户端IP的请求头(按优先级顺序尝试)
     */
    private static final String[] PROXY_IP_HEADERS = {
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_CLIENT_IP",
            "HTTP_X_FORWARDED_FOR",
            "X-Real-IP",
    };

}
