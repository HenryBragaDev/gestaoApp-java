package dao;

import connection.ConexaoDB;
import entity.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public void salvar(Pedido pedido) {
        String sqlPedido = "INSERT INTO pedido(cliente_id, data) VALUES (?, ?)";
        String sqlItem = "INSERT INTO item_pedido(pedido_id, produto_id, quantidade) VALUES (?, ?, ?)";
        Connection conn = null;
        try {
            conn = ConexaoDB.getConexao();
            conn.setAutoCommit(false);

            PreparedStatement psPedido = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS);
            psPedido.setInt(1, pedido.getCliente().getId());
            psPedido.setDate(2, Date.valueOf(pedido.getData()));
            psPedido.execute();

            ResultSet generatedKeys = psPedido.getGeneratedKeys();
            int pedidoId = 0;
            if (generatedKeys.next()) {
                pedidoId = generatedKeys.getInt(1);
            }
            generatedKeys.close();
            psPedido.close();

            for (ItemPedido item : pedido.getItens()) {
                PreparedStatement psItem = conn.prepareStatement(sqlItem);
                psItem.setInt(1, pedidoId);
                psItem.setInt(2, item.getProduto().getId());
                psItem.setInt(3, item.getQuantidade());
                psItem.execute();
                psItem.close();
            }

            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            }
            throw new RuntimeException("Erro ao salvar pedido: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (Exception e) { e.printStackTrace(); }
            }
        }
    }

    public void alterar(Pedido pedido) {
        String sqlPedido = "UPDATE pedido SET cliente_id = ?, data = ? WHERE id = ?";
        String sqlDeleteItens = "DELETE FROM item_pedido WHERE pedido_id = ?";
        String sqlItem = "INSERT INTO item_pedido(pedido_id, produto_id, quantidade) VALUES (?, ?, ?)";
        Connection conn = null;
        try {
            conn = ConexaoDB.getConexao();
            conn.setAutoCommit(false);

            PreparedStatement psPedido = conn.prepareStatement(sqlPedido);
            psPedido.setInt(1, pedido.getCliente().getId());
            psPedido.setDate(2, Date.valueOf(pedido.getData()));
            psPedido.setInt(3, pedido.getId());
            psPedido.execute();
            psPedido.close();

            PreparedStatement psDelete = conn.prepareStatement(sqlDeleteItens);
            psDelete.setInt(1, pedido.getId());
            psDelete.execute();
            psDelete.close();

            for (ItemPedido item : pedido.getItens()) {
                PreparedStatement psItem = conn.prepareStatement(sqlItem);
                psItem.setInt(1, pedido.getId());
                psItem.setInt(2, item.getProduto().getId());
                psItem.setInt(3, item.getQuantidade());
                psItem.execute();
                psItem.close();
            }

            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            }
            throw new RuntimeException("Erro ao alterar pedido: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (Exception e) { e.printStackTrace(); }
            }
        }
    }

    public void excluir(Integer pedidoId) {
        String sqlItens = "DELETE FROM item_pedido WHERE pedido_id = ?";
        String sqlPedido = "DELETE FROM pedido WHERE id = ?";
        Connection conn = null;
        try {
            conn = ConexaoDB.getConexao();
            conn.setAutoCommit(false);

            PreparedStatement psItens = conn.prepareStatement(sqlItens);
            psItens.setInt(1, pedidoId);
            psItens.execute();
            psItens.close();

            PreparedStatement psPedido = conn.prepareStatement(sqlPedido);
            psPedido.setInt(1, pedidoId);
            psPedido.execute();
            psPedido.close();

            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            }
            throw new RuntimeException("Erro ao excluir pedido: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (Exception e) { e.printStackTrace(); }
            }
        }
    }

    public List<Pedido> listar() {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.id, p.data, c.id cliente_id, c.nome cliente_nome "
                   + "FROM pedido p INNER JOIN cliente c ON c.id = p.cliente_id ORDER BY p.id DESC";
        try {
            Connection conn = ConexaoDB.getConexao();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Pedido pedido = new Pedido();
                pedido.setId(rs.getInt("id"));
                pedido.setData(rs.getDate("data").toLocalDate());
                Cliente cliente = new Cliente();
                cliente.setId(rs.getInt("cliente_id"));
                cliente.setNome(rs.getString("cliente_nome"));
                pedido.setCliente(cliente);
                lista.add(pedido);
            }
            rs.close(); ps.close(); conn.close();
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }

    public List<ItemPedido> buscarItens(Integer pedidoId) {
        List<ItemPedido> lista = new ArrayList<>();
        String sql = "SELECT ip.quantidade, ip.produto_id, pr.nome produto_nome, "
                   + "pr.preco, pr.estoque, pr.categoria_id, c.nome categoria_nome "
                   + "FROM item_pedido ip "
                   + "INNER JOIN produto pr ON pr.id = ip.produto_id "
                   + "INNER JOIN categoria c ON c.id = pr.categoria_id "
                   + "WHERE ip.pedido_id = ?";
        try {
            Connection conn = ConexaoDB.getConexao();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, pedidoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ItemPedido item = new ItemPedido();
                Produto produto = new Produto();
                produto.setId(rs.getInt("produto_id"));
                produto.setNome(rs.getString("produto_nome"));
                produto.setPreco(rs.getBigDecimal("preco"));
                produto.setEstoque(rs.getInt("estoque"));
                Categoria cat = new Categoria();
                cat.setId(rs.getInt("categoria_id"));
                cat.setNome(rs.getString("categoria_nome"));
                produto.setCategoria(cat);
                item.setProduto(produto);
                item.setQuantidade(rs.getInt("quantidade"));
                lista.add(item);
            }
            rs.close(); ps.close(); conn.close();
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }
}
