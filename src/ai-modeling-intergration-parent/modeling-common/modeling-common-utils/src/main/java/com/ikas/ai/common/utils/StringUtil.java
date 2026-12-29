package com.ikas.ai.common.utils;

import lombok.extern.slf4j.Slf4j;
import net.sourceforge.pinyin4j.PinyinHelper;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * String Util
 *
 * @author HXH
 */
@Slf4j
public class StringUtil extends org.apache.commons.lang3.StringUtils {

    private static String htmlCodeAmp = "&amp;";
    private static String htmlCodeQuot = "&quot;";

    public static final String EMPTY = "";

    /**
     * ArrayList<String>转成String,逗号隔开
     *
     * @param arrayList
     * @return
     */
    public static String arrayList2String(List<String> arrayList) {
        String result = "";
        if (arrayList != null && !arrayList.isEmpty()) {
            StringBuilder stringBuilder = new StringBuilder();
            for (String item : arrayList) {
                if (!StringUtils.isEmpty(item)) {
                    stringBuilder.append(item).append(",");
                }
            }
            result = stringBuilder.toString();
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    /**
     * 格式化输出字符串
     *
     * @param format
     * @param args
     * @return
     */
    public static String format(String format, Object... args) {
        return String.format(format, args);
    }

    /**
     * 判断字符串是否包含非法字符
     *
     * @param str
     * @return
     */
    public static boolean existIllegalCharacter(String str) {
        Pattern p = Pattern.compile("[a-zA-Z0-9_-]+");   // a~z、A~Z、0~9、下划线、横线
        Matcher m = p.matcher(str);
        return !m.matches();
    }

    /**
     * compare two string
     *
     * @param actual
     * @param expected
     * @return
     * @see ObjectUtil#isEquals(Object, Object)
     */
    public static boolean isEquals(String actual, String expected) {
        return ObjectUtil.isEquals(actual, expected);
    }

    /**
     * null string to empty string
     *
     * <pre>
     * nullStrToEmpty(null) = &quot;&quot;;
     * nullStrToEmpty(&quot;&quot;) = &quot;&quot;;
     * nullStrToEmpty(&quot;aa&quot;) = &quot;aa&quot;;
     * </pre>
     *
     * @param str
     * @return
     */
    public static String nullStrToEmpty(String str) {
        return (str == null ? "" : str);
    }

    /**
     * capitalize first letter
     *
     * <pre>
     * capitalizeFirstLetter(null)     =   null;
     * capitalizeFirstLetter("")       =   "";
     * capitalizeFirstLetter("2ab")    =   "2ab"
     * capitalizeFirstLetter("a")      =   "A"
     * capitalizeFirstLetter("ab")     =   "Ab"
     * capitalizeFirstLetter("Abc")    =   "Abc"
     * </pre>
     *
     * @param str
     * @return
     */
    public static String capitalizeFirstLetter(String str) {
        if (str != null && !StringUtils.isEmpty(str)) {
            char c = str.charAt(0);
            return (!Character.isLetter(c) || Character.isUpperCase(c)) ? str
                    : new StringBuilder(str.length()).append(Character.toUpperCase(c)).append(str.substring(1)).toString();
        }

        return str;
    }

    /**
     * encoded in utf-8
     *
     * <pre>
     * utf8Encode(null)        =   null
     * utf8Encode("")          =   "";
     * utf8Encode("aa")        =   "aa";
     * utf8Encode("啊啊啊啊")   = "%E5%95%8A%E5%95%8A%E5%95%8A%E5%95%8A";
     * </pre>
     *
     * @param str
     * @return
     * @throws UnsupportedEncodingException if an error occurs
     */
    public static String utf8Encode(String str) {
        if (str != null && !StringUtils.isEmpty(str) && str.getBytes().length != str.length()) {
            try {
                return URLEncoder.encode(str, "UTF-8");
            } catch (UnsupportedEncodingException e) {
                log.error(e.getMessage(), e);
            }
        }
        return str;
    }

    /**
     * encoded in utf-8, if exception, return defultReturn
     *
     * @param str
     * @param defultReturn
     * @return
     */
    public static String utf8Encode(String str, String defultReturn) {
        if (str != null && !StringUtils.isEmpty(str) && str.getBytes().length != str.length()) {
            try {
                return URLEncoder.encode(str, "UTF-8");
            } catch (UnsupportedEncodingException e) {
                return defultReturn;
            }
        }
        return str;
    }

    /**
     * get innerHtml from href
     *
     * <pre>
     * getHrefInnerHtml(null)                                  = ""
     * getHrefInnerHtml("")                                    = ""
     * getHrefInnerHtml("mp3")                                 = "mp3";
     * getHrefInnerHtml("&lt;a innerHtml&lt;/a&gt;")                    = "&lt;a innerHtml&lt;/a&gt;";
     * getHrefInnerHtml("&lt;a&gt;innerHtml&lt;/a&gt;")                    = "innerHtml";
     * getHrefInnerHtml("&lt;a&lt;a&gt;innerHtml&lt;/a&gt;")                    = "innerHtml";
     * getHrefInnerHtml("&lt;a href="baidu.com"&gt;innerHtml&lt;/a&gt;")               = "innerHtml";
     * getHrefInnerHtml("&lt;a href="baidu.com" title="baidu"&gt;innerHtml&lt;/a&gt;") = "innerHtml";
     * getHrefInnerHtml("   &lt;a&gt;innerHtml&lt;/a&gt;  ")                           = "innerHtml";
     * getHrefInnerHtml("&lt;a&gt;innerHtml&lt;/a&gt;&lt;/a&gt;")                      = "innerHtml";
     * getHrefInnerHtml("jack&lt;a&gt;innerHtml&lt;/a&gt;&lt;/a&gt;")                  = "innerHtml";
     * getHrefInnerHtml("&lt;a&gt;innerHtml1&lt;/a&gt;&lt;a&gt;innerHtml2&lt;/a&gt;")        = "innerHtml2";
     * </pre>
     *
     * @param href
     * @return <ul>
     * <li>if href is null, return ""</li>
     * <li>if not match regx, return source</li>
     * <li>return the last string that match regx</li>
     * </ul>
     */
    public static String getHrefInnerHtml(String href) {
        if (StringUtils.isEmpty(href)) {
            return "";
        }

        String hrefReg = ".*<[\\s]*a[\\s]*.*>(.+?)<[\\s]*/a[\\s]*>.*";
        Pattern hrefPattern = Pattern.compile(hrefReg, Pattern.CASE_INSENSITIVE);
        Matcher hrefMatcher = hrefPattern.matcher(href);
        if (hrefMatcher.matches()) {
            return hrefMatcher.group(1);
        }
        return href;
    }

    /**
     * process special char in html
     *
     * <pre>
     * htmlEscapeCharsToString(null) = null;
     * htmlEscapeCharsToString("") = "";
     * htmlEscapeCharsToString("mp3") = "mp3";
     * htmlEscapeCharsToString("mp3&lt;") = "mp3<";
     * htmlEscapeCharsToString("mp3&gt;") = "mp3\>";
     * htmlEscapeCharsToString("mp3&amp;mp4") = "mp3&mp4";
     * htmlEscapeCharsToString("mp3"mp4") = "mp3\"mp4";
     * htmlEscapeCharsToString("mp3&lt;&gt;&amp;"mp4") = "mp3\<\>&\"mp4";
     * </pre>
     *
     * @param source
     * @return
     */
    public static String htmlEscapeCharsToString(String source) {
        if (StringUtils.isBlank(source)) {
            return source;
        } else {
            return source.replace("&lt;", "<").replace("&gt;", ">").replace(htmlCodeAmp, "&").replace(htmlCodeQuot, "\"");
        }
    }

    /**
     * transform half width char to full width char
     *
     * <pre>
     * fullWidthToHalfWidth(null) = null;
     * fullWidthToHalfWidth("") = "";
     * fullWidthToHalfWidth(new String(new char[] {12288})) = " ";
     * fullWidthToHalfWidth("！＂＃＄％＆) = "!\"#$%&";
     * </pre>
     *
     * @param s
     * @return
     */
    public static String fullWidthToHalfWidth(String s) {
        if (s == null || StringUtils.isEmpty(s)) {
            return s;
        }

        char[] source = s.toCharArray();
        for (int i = 0; i < source.length; i++) {
            if (source[i] == 12288) {
                source[i] = ' ';
            } else if (source[i] >= 65281 && source[i] <= 65374) {
                source[i] = (char) (source[i] - 65248);
            }
        }
        return new String(source);
    }

    /**
     * transform full width char to half width char
     *
     * <pre>
     * halfWidthToFullWidth(null) = null;
     * halfWidthToFullWidth("") = "";
     * halfWidthToFullWidth(" ") = new String(new char[] {12288});
     * halfWidthToFullWidth("!\"#$%&) = "！＂＃＄％＆";
     * </pre>
     *
     * @param s
     * @return
     */
    public static String halfWidthToFullWidth(String s) {
        if (s == null || StringUtils.isEmpty(s)) {
            return s;
        }

        char[] source = s.toCharArray();
        for (int i = 0; i < source.length; i++) {
            if (source[i] == ' ') {
                source[i] = (char) 12288;
            } else if (source[i] >= 33 && source[i] <= 126) {
                source[i] = (char) (source[i] + 65248);
            }
        }
        return new String(source);
    }

    public static String encodeHTML(String source) {
        StringBuilder sb = new StringBuilder();
        int len = source.length();
        for (int i = 0; i < len; i++) {
            char ch = source.charAt(i);
            if (ch == '<') {
                sb.append("&lt;");
            } else if (ch == '>') {
                sb.append("&gt;");
            } else if (ch == '"') {
                sb.append(htmlCodeQuot);
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    /**
     * 在不足指定长度字符串的左边填充指定字符.
     *
     * @param source
     * @param pad
     * @param length
     * @return
     */
    public static String padLeft(String source, char pad, int length) {
        int sLen = source.length();
        if (sLen < length) {
            byte[] bs = new byte[length];
            byte[] ss = source.getBytes();
            Arrays.fill(bs, (byte) (pad & 0xff));
            System.arraycopy(ss, 0, bs, length - ss.length, ss.length);
            return new String(bs);
        } else {
            return source.substring(sLen - length);
        }
    }

    /**
     * 在不足指定长度字符串的右边填充指定字符.
     *
     * @param source
     * @param pad
     * @param length
     * @return
     */
    public static String padRight(String source, char pad, int length) {
        int sLen = source.length();
        if (sLen < length) {
            byte[] bs = new byte[length];
            byte[] ss = source.getBytes();
            Arrays.fill(bs, (byte) (pad & 0xff));
            System.arraycopy(ss, 0, bs, 0, ss.length);
            return new String(bs);
        } else {
            return source.substring(0, length);
        }
    }

    /**
     * 处理传到页面上的字符串，对特殊字符进行转义.
     *
     * @param source
     * @return
     * @author HXH
     */
    public static String exscapeCharacter(String source) {
        source = source.replace("<", "&lt;");
        source = source.replace(">", "&gt;");
        source = source.replace("\"", "&quot;");
        return source;
    }

    public static String jsToHTML(String source) {
        if (StringUtils.isBlank(source)) {
            return "";
        }
        source = source.replace("&", htmlCodeAmp);
        source = source.replace("\"", htmlCodeQuot);
        source = source.replace("<", "&lt;");
        source = source.replace(">", "&gt;");
        source = source.replace("\\", "\\\\");
        return source;
    }

    public static String htmlToJs(String source) {
        if (StringUtils.isBlank(source)) {
            return "";
        }
        source = source.replace(htmlCodeAmp, "&");
        source = source.replace(htmlCodeQuot, "\"");
        source = source.replace("&lt;", "<");
        source = source.replace("&gt;", ">");
        return source;
    }

    public static String toJson(String source) {
        source = source.replace("'", "\\'");
        source = source.replace("\"", "\\\"");
        source = source.replace("\r\n", "\\uoood\\uoooa");
        source = source.replace("\n", "\\uoooa");
        return source;
    }

    public static String join(Object[] obj, String splitString) {
        StringBuilder bld = new StringBuilder();
        String s = "";
        for (Object o : obj) {
            bld.append(splitString);
            bld.append(o.toString());
        }
        s = bld.toString();
        if (s.length() > 0) {
            s = s.substring(1);
        }
        return s;
    }

    public static String subString(String str, int maxLength) {
        if (StringUtils.isBlank(str)) {
            return str;
        }
        if (str.length() > maxLength) {
            return str.substring(0, maxLength);
        } else {
            return str;
        }
    }

    /**
     * 将字符串进行字节截取
     *
     * @param str
     * @param len
     * @return
     */
    public static String subStringByByte(String str, int len) {
        String result = null;
        if (str != null) {
            byte[] a = str.getBytes();
            if (a.length <= len) {
                result = str;
            } else if (len > 0) {
                result = new String(a, 0, len);
                int length = result.length();
                if (str.charAt(length - 1) != result.charAt(length - 1)) {
                    if (length < 2) {
                        result = null;
                    } else {
                        result = result.substring(0, length - 1);
                    }
                }
            }
        }
        return result;
    }

    /**
     * 模糊查询时，转义%和_通配符
     *
     * @param source
     * @return
     */
    public static String escapeLike(String source) {
        if (StringUtils.isBlank(source)) {
            return source;
        }
        return source.replace("%", "\\%").replace("_", "\\_");
    }

    /**
     * 模糊查询时，转义正则表达式元素字符
     *
     * @param source
     * @return
     */
    public static String escapeRegexp(String source) {
        if (StringUtils.isBlank(source)) {
            return source;
        }
        String[] fbsArr = {"\\", "$", "(", ")", "*", "+", ".", "[", "]", "?", "^", "{", "}", "|"};
        for (String key : fbsArr) {
            if (source.contains(key)) {
                source = source.replace(key, "\\" + key);
            }
        }
        return source;
    }

    public static String byte2String(byte[] buff) {
        StringBuilder sbuf = new StringBuilder();
        for (int i = 0; i < buff.length; i++) {
            int tmp = buff[i] & 0XFF;
            String str = Integer.toHexString(tmp);
            if (str.length() == 1) {
                sbuf.append("0" + str);
            } else {
                sbuf.append(str);
            }

        }
        return sbuf.toString();
    }

    public static String byte2String(byte[] buff, String charsetName) {
        String str = null;
        try {
            str = new String(buff, charsetName);
        } catch (UnsupportedEncodingException e) {
            log.error(e.getMessage(), e);
        }

        return str;
    }

    public static byte[] string2byte(String str) {
        byte[] result = new byte[str.length() / 2];
        int index = 0;
        for (int i = 0; i < str.length(); i += 2) {
            result[index++] = (byte) Integer.parseInt(str.substring(i, i + 2), 16);
        }
        return result;
    }

    public static String concatPath(String... paths) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < paths.length; i++) {
            String path = paths[i];
            if (org.apache.commons.lang3.StringUtils.isBlank(path)) {
                continue;
            }
            path = StringUtils.appendIfMissing(path, "/");
            if (i != 0) {
                path = StringUtils.removeStart(path, "/");
            }
            if (i == paths.length - 1) {
                path = StringUtils.removeEnd(path, "/");
            }
            stringBuilder.append(path);
        }
        return StringUtils.removeEnd(stringBuilder.toString(), "/");
    }

    /**
     * 字符串分组
     *
     * @param id
     * @return
     */
    public static int getGroupIndex(String id) {
        int rtn = 0;
        if (StringUtils.isNotBlank(id)) {
            rtn = id.toCharArray()[0];
        }
        return rtn;
    }

    /**
     * 将指定的字符串首字母转成小写
     *
     * @param oldStr
     * @return
     */
    public static String lowerFirst(String oldStr) {
        char[] chars = oldStr.toCharArray();
        chars[0] += 32;
        return String.valueOf(chars);
    }

    /**
     * 判断字符串中是否包含中文
     *
     * @param str 待校验字符串
     * @return 包含的中文
     * @warn 不能校验是否为中文标点符号
     */
    public static boolean getContainChinese(String str) {
        Pattern p = Pattern.compile("[\u4e00-\u9fa5]");
        Matcher m = p.matcher(str);
        while (m.find()) {
            return true;
        }
        return false;
    }

    /**
     * 转换为unicode编码
     *
     * @param inStr
     * @return
     */
    public static String getStrUnicode(String inStr) {
        StringBuffer unicode = new StringBuffer();
        char c;
        int bit;
        String tmp = null;
        for (int i = 0; i < inStr.length(); i++) {
            c = inStr.charAt(i);
            if (c > 255) {
                unicode.append("\\u");
                bit = (c >>> 8);
                tmp = Integer.toHexString(bit);
                if (tmp.length() == 1) {
                    unicode.append("0");
                }
                unicode.append(tmp);
                bit = (c & 0xFF);
                tmp = Integer.toHexString(bit);
                if (tmp.length() == 1) unicode.append("0");
                unicode.append(tmp);
            } else {
                unicode.append(c);
            }
        }
        return (new String(unicode));
    }

    /**
     * 去除 字符串收尾的 特殊的Unicode [ "\uFEFF" ]
     * csv 文件可能会带有该编码
     *
     * @param str
     * @return
     */
    public static String specialUnicode(String str) {
        if (str.startsWith("\uFEFF") || str.endsWith("\uFEFF")) {
            return str.replace("\uFEFF", "");
        }
        return str;
    }

    public static List<String> replace(List<String> columns) {
        return columns.stream().map(p -> p.replace(".", "_").replace("$", "_"))
                .collect(Collectors.toList());
    }

    public static List<String> rename(List<String> columns) {
        columns = replace(columns);
        Set<String> set = new LinkedHashSet<>();
        for (String str : columns) {
            String value = str;
            for (int i = 1; !set.add(value); i++) {
                value = str.concat("(rename").concat(i + "").concat(")");
            }
        }
        List<String> newList = new ArrayList<>(set);
        return newList;
    }

    /**
     * 将驼峰命名转化成下划线
     * @param para
     * @return
     */
    public static String camelToUnderline(String para){
        int length = 3;
        if(para.length()<length){
            return para.toLowerCase();
        }
        StringBuilder sb=new StringBuilder(para);
        //定位
        int temp=0;
        //从第三个字符开始 避免命名不规范
        for(int i=2;i<para.length();i++){
            if(Character.isUpperCase(para.charAt(i))){
                sb.insert(i+temp, "_");
                temp+=1;
            }
        }
        return sb.toString().toLowerCase();
    }

    /**
     * 随机数
     * @param place 定义随机数的位数
     */
    public static String randomGen(int place) {
        String base = "qwertyuioplkjhgfdsazxcvbnmQAZWSXEDCRFVTGBYHNUJMIKLOP0123456789";
        StringBuffer sb = new StringBuffer();
        Random rd = new Random();
        for(int i=0;i<place;i++) {
            sb.append(base.charAt(rd.nextInt(base.length())));
        }
        return sb.toString();
    }

    /**
     * 是否包含字符串
     *
     * @param str 验证字符串
     * @param strs 字符串组
     * @return 包含返回true
     */
    public static boolean inStringIgnoreCase(String str, String... strs) {
        if (str != null && strs != null) {
            for (String s : strs) {
                if (str.equalsIgnoreCase(trim(s))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 提取汉字的首字母
     * @param chinese
     * @return
     */
    public static String getFirstLetter(String chinese) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < chinese.length(); i++) {
            char c = chinese.charAt(i);
            if (c >= 0x0391 && c <= 0x03A9) {
                sb.append((char) (c + 32));
            } else if (c >= 0x03B1 && c <= 0x03C9) {
                sb.append((char) (c - 32));
            } else if (c >= 0x4e00 && c <= 0x9fa5) {
                String[] pinyinArray = PinyinHelper.toHanyuPinyinStringArray(c);
                if (pinyinArray != null && pinyinArray.length > 0) {
                    sb.append(pinyinArray[0].charAt(0));
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        String letter = getFirstLetter("csdsd3434");
        System.out.println(letter);
    }


}
