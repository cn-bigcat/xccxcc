package io.hehe.common.xss;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/**
 * XSS 清洗工具：基于 jsoup 白名单策略清除富文本中的脚本内容。
 *
 * @author xiaoc
 */
public final class XssUtils {

    /**
     * 白名单策略：基础格式标签 + 图片 + 常用展示属性。
     * <p>不放开 embed/object/param 等可执行内容的标签。</p>
     */
    private static final Safelist SAFELIST = Safelist.basic()
            .addTags("img", "span")
            .addAttributes("a", "target", "rel", "nofollow")
            .addAttributes(":all", "class", "style")
            .addAttributes("img", "align", "alt", "height", "width", "title", "src")
            .addAttributes("table", "summary", "width")
            .addAttributes("td", "abbr", "axis", "colspan", "rowspan", "width")
            .addAttributes("th", "abbr", "axis", "colspan", "rowspan", "scope", "width")
            .addAttributes("col", "span", "width")
            .addAttributes("colgroup", "span", "width")
            .addAttributes("ol", "start", "type")
            .addAttributes("ul", "type")
            .addProtocols("img", "src", "http", "https");

    private XssUtils() {
    }

    /**
     * 过滤 HTML 片段，仅保留白名单内的标签与属性。
     *
     * @param html 输入内容
     * @return 清洗后的内容
     */
    public static String filter(String html) {
        if (html == null || html.isEmpty()) {
            return html;
        }
        return Jsoup.clean(html, SAFELIST);
    }
}
