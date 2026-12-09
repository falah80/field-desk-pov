package com.marlowe.fielddesk;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public final class ProductServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String sku = request.getParameter("sku");
        String buyer = request.getParameter("buyer");
        if (buyer == null || buyer.isBlank()) {
            buyer = "north-trade";
        }
        try (Connection connection = Db.open()) {
            String tier = tierFor(connection, buyer);
            Product product = findProduct(connection, sku);
            if (product == null) {
                throw new UnknownSkuException(sku);
            }
            Quote quote = new PricingEngine().quote(tier, product.sku, 1, product.listPrice);
            String body = "<p>Buyer <strong>" + Html.esc(buyer) + "</strong> · tier " + Html.esc(tier) + "</p>"
                    + "<p>" + Html.esc(product.name) + "</p>"
                    + "<p>Trade unit price " + quote.getUnitPrice().toPlainString() + "</p>"
                    + "<form method=\"post\" action=\"checkout\">"
                    + "<input type=\"hidden\" name=\"sku\" value=\"" + Html.esc(product.sku) + "\">"
                    + "<input type=\"hidden\" name=\"buyer\" value=\"" + Html.esc(buyer) + "\">"
                    + "<label>Quantity <input name=\"qty\" value=\"2\"></label> "
                    + "<button type=\"submit\">Place purchase order</button></form>";
            Html.page(response, product.name, body);
        } catch (SQLException exception) {
            throw new IOException(exception);
        }
    }

    static String tierFor(Connection connection, String buyer) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT tier_name FROM buyers WHERE buyer_code = ?")) {
            statement.setString(1, buyer);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getString(1);
                }
            }
        }
        return "trade";
    }

    static Product findProduct(Connection connection, String sku) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT sku, name, list_price FROM products WHERE sku = ?")) {
            statement.setString(1, sku);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new Product(result.getString("sku"), result.getString("name"), result.getBigDecimal("list_price"));
            }
        }
    }

    static final class Product {
        final String sku;
        final String name;
        final java.math.BigDecimal listPrice;

        Product(String sku, String name, java.math.BigDecimal listPrice) {
            this.sku = sku;
            this.name = name;
            this.listPrice = listPrice;
        }
    }
}
