package com.example.computerscience.filter;

import com.example.computerscience.util.XssUtils;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.util.HashMap;
import java.util.Map;

/**
 * XSS防护请求包装类
 * 重写获取参数的方法，对参数值进行XSS过滤
 */
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    public XssHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public String getParameter(String name) {
        String value = super.getParameter(name);
        return XssUtils.stripXss(value);
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values != null) {
            int length = values.length;
            String[] escapseValues = new String[length];
            for (int i = 0; i < length; i++) {
                escapseValues[i] = XssUtils.stripXss(values[i]);
            }
            return escapseValues;
        }
        return super.getParameterValues(name);
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> map = super.getParameterMap();
        Map<String, String[]> escapseMap = new HashMap<>();
        if (map != null) {
            for (Map.Entry<String, String[]> entry : map.entrySet()) {
                String key = entry.getKey();
                String[] values = entry.getValue();
                if (values != null) {
                    int length = values.length;
                    String[] escapseValues = new String[length];
                    for (int i = 0; i < length; i++) {
                        escapseValues[i] = XssUtils.stripXss(values[i]);
                    }
                    escapseMap.put(key, escapseValues);
                } else {
                    escapseMap.put(key, null);
                }
            }
        }
        return escapseMap;
    }

    @Override
    public String getHeader(String name) {
        String value = super.getHeader(name);
        return XssUtils.stripXss(value);
    }
}
