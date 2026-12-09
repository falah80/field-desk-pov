package com.marlowe.fielddesk;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public final class CatalogServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        StringBuilder rows = new StringBuilder();
        try (Connection connection = Db.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT sku, name, list_price FROM products ORDER BY name");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                String sku = result.getString("sku");
                rows.append("<tr><td><a href=\"product?sku=")
                        .append(Html.esc(sku))
                        .append("&amp;buyer=north-trade\">")
                        .append(Html.esc(sku))
                        .append("</a></td><td>")
                        .append(Html.esc(result.getString("name")))
                        .append("</td><td>")
                        .append(result.getBigDecimal("list_price").toPlainString())
                        .append("</td></tr>");
            }
        } catch (SQLException exception) {
            throw new IOException(exception);
        }
        Html.page(response, "Field Desk catalog",
                "<p>Wholesale catalog for Marlowe Field Goods.</p><table><tr><th>SKU</th><th>Name</th><th>List price</th></tr>"
                        + rows
                        + "</table>");
    }
}
