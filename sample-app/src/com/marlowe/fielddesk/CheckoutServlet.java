package com.marlowe.fielddesk;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public final class CheckoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        place(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        place(request, response);
    }

    private void place(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String sku = request.getParameter("sku");
        String buyer = request.getParameter("buyer");
        int quantity = parseQuantity(request.getParameter("qty"));
        if (buyer == null || buyer.isBlank()) {
            buyer = "north-trade";
        }
        try (Connection connection = Db.open()) {
            connection.setAutoCommit(false);
            String tier = ProductServlet.tierFor(connection, buyer);
            ProductServlet.Product product = ProductServlet.findProduct(connection, sku);
            if (product == null) {
                throw new UnknownSkuException(sku);
            }
            Quote quote = new PricingEngine().quote(tier, product.sku, quantity, product.listPrice);
            long orderId = insertOrder(connection, buyer, quote);
            connection.commit();
            Html.page(response, "Purchase order " + orderId,
                    "<p>Buyer " + Html.esc(buyer) + " ordered " + quantity + " × " + Html.esc(sku) + ".</p>"
                            + "<p>Extended price " + quote.getExtendedPrice().toPlainString() + ".</p>");
        } catch (SQLException exception) {
            throw new IOException(exception);
        }
    }

    private static int parseQuantity(String raw) {
        if (raw == null || raw.isBlank()) {
            return 1;
        }
        try {
            int quantity = Integer.parseInt(raw.trim());
            return quantity > 0 ? quantity : 1;
        } catch (NumberFormatException exception) {
            return 1;
        }
    }

    private static long insertOrder(Connection connection, String buyer, Quote quote) throws SQLException {
        try (PreparedStatement order = connection.prepareStatement(
                "INSERT INTO orders (buyer_code, notes) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            order.setString(1, buyer);
            order.setString(2, "web order");
            order.executeUpdate();
            try (ResultSet keys = order.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("MySQL did not return an order id");
                }
                long orderId = keys.getLong(1);
                try (PreparedStatement item = connection.prepareStatement(
                        "INSERT INTO order_items (order_id, sku, quantity, unit_price) VALUES (?, ?, ?, ?)")) {
                    item.setLong(1, orderId);
                    item.setString(2, quote.getSku());
                    item.setInt(3, quote.getQuantity());
                    item.setBigDecimal(4, quote.getUnitPrice());
                    item.executeUpdate();
                }
                return orderId;
            }
        }
    }
}
