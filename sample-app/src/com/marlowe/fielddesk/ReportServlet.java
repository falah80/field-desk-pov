package com.marlowe.fielddesk;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public final class ReportServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String buyer = request.getParameter("buyer");
        if (buyer == null || buyer.isBlank()) {
            buyer = "north-trade";
        }
        new ReportBuilder().waitForWarehouseSnapshot();
        StringBuilder rows = new StringBuilder();
        try (Connection connection = Db.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT p.sku, p.name, SUM(oi.quantity) AS units "
                             + "FROM products p "
                             + "JOIN order_items oi ON oi.sku = p.sku "
                             + "JOIN orders o ON o.id = oi.order_id "
                             + "WHERE o.notes LIKE ? AND o.buyer_code = ? "
                             + "GROUP BY p.sku, p.name "
                             + "ORDER BY units DESC")) {
            statement.setString(1, "%rush%");
            statement.setString(2, buyer);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    rows.append("<tr><td>")
                            .append(Html.esc(result.getString("sku")))
                            .append("</td><td>")
                            .append(Html.esc(result.getString("name")))
                            .append("</td><td>")
                            .append(result.getInt("units"))
                            .append("</td></tr>");
                }
            }
        } catch (SQLException exception) {
            throw new IOException(exception);
        }
        Html.page(response, "Monday wholesale report",
                "<p>Rush replenishment for buyer " + Html.esc(buyer) + ".</p>"
                        + "<table><tr><th>SKU</th><th>Name</th><th>Units</th></tr>"
                        + rows
                        + "</table>");
    }
}
