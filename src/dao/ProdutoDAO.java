package dao;

import connection.ConexaoDB;
import entity.Categoria;
import entity.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    public void salvar(Produto produto) {
        String sql = "INSERT INTO produto(nome, preco, estoque, categoria_id) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = ConexaoDB.getConexao();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, produto.getNome());
            ps.setBigDecimal(2, produto.getPreco());
            ps.setInt(3, produto.getEstoque());
            ps.setInt(4, produto.getCategoria().getId());
            ps.execute();
            ps.close(); conn.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<Produto> listar() {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nome AS categoria_nome FROM produto p "
                   + "INNER JOIN categoria c ON c.id = p.categoria_id ORDER BY p.nome";
        try {
            Connection conn = ConexaoDB.getConexao();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            rs.close(); ps.close(); conn.close();
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }

    public void alterar(Produto produto) {
        String sql = "UPDATE produto SET nome = ?, preco = ?, estoque = ?, categoria_id = ? WHERE id = ?";
        try {
            Connection conn = ConexaoDB.getConexao();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, produto.getNome());
            ps.setBigDecimal(2, produto.getPreco());
            ps.setInt(3, produto.getEstoque());
            ps.setInt(4, produto.getCategoria().getId());
            ps.setInt(5, produto.getId());
            ps.execute();
            ps.close(); conn.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void excluir(Integer id) {
        String sql = "DELETE FROM produto WHERE id = ?";
        try {
            Connection conn = ConexaoDB.getConexao();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.execute();
            ps.close(); conn.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<Produto> buscarPorNome(String nome) {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nome AS categoria_nome FROM produto p "
                   + "INNER JOIN categoria c ON c.id = p.categoria_id WHERE p.nome LIKE ? ORDER BY p.nome";
        try {
            Connection conn = ConexaoDB.getConexao();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + nome + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            rs.close(); ps.close(); conn.close();
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }

    private Produto mapear(ResultSet rs) throws Exception {
        Produto p = new Produto();
        p.setId(rs.getInt("id"));
        p.setNome(rs.getString("nome"));
        p.setPreco(rs.getBigDecimal("preco"));
        p.setEstoque(rs.getInt("estoque"));
        Categoria c = new Categoria();
        c.setId(rs.getInt("categoria_id"));
        c.setNome(rs.getString("categoria_nome"));
        p.setCategoria(c);
        return p;
    }
}
