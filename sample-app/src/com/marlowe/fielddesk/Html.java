package com.marlowe.fielddesk;

import java.io.IOException;
import javax.servlet.http.HttpServletResponse;

public final class Html {
    private Html() {
    }

    public static String esc(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    public static void page(HttpServletResponse response, String title, String body) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\"><title>"
                + esc(title)
                + "</title><style>body{font-family:Georgia,serif;margin:2rem;color:#1c1914;background:#f3efe6}"
                + "a{color:#083f3b}table{border-collapse:collapse}td,th{padding:.35rem .6rem;border-bottom:1px solid #ddd4c6;text-align:left}"
                + "</style></head><body><p><a href=\"catalog\">Catalog</a> · <a href=\"report?buyer=north-trade\">Monday report</a></p><h1>"
                + esc(title)
                + "</h1>"
                + body
                + "</body></html>");
    }
}
