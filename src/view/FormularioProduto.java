package view;

import dao.CategoriaDAO;
import dao.ProdutoDAO;
import entity.Categoria;
import entity.Produto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class FormularioProduto extends JFrame {

    private static final long serialVersionUID = 1L;

    private JTextField txtCodigo, txtNome, txtPreco, txtEstoque, txtPesquisa;
    private JComboBox<Categoria> cbCategoria;
    private JTable tblProdutos;
    private DefaultTableModel modelo;

    public FormularioProduto() {
        setTitle("Cadastro de Produtos");
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 760, 520);
        setLocationRelativeTo(null);

        JPanel contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        addLabel(contentPane, "Código", 10, 10);
        txtCodigo = addField(contentPane, 10, 26, 80, 20);
        txtCodigo.setEnabled(false);

        addLabel(contentPane, "Nome", 10, 52);
        txtNome = addField(contentPane, 10, 68, 360, 20);

        addLabel(contentPane, "Preço", 10, 96);
        txtPreco = addField(contentPane, 10, 112, 130, 20);

        addLabel(contentPane, "Estoque", 155, 96);
        txtEstoque = addField(contentPane, 155, 112, 100, 20);

        addLabel(contentPane, "Categoria", 10, 140);
        cbCategoria = new JComboBox<>();
        cbCategoria.setBounds(10, 156, 260, 22);
        contentPane.add(cbCategoria);

        addLabel(contentPane, "Pesquisar por nome", 10, 186);
        txtPesquisa = addField(contentPane, 10, 202, 300, 20);

        JButton btnPesquisar = new JButton("Pesquisar");
        btnPesquisar.setBounds(320, 201, 120, 22);
        contentPane.add(btnPesquisar);

        JButton btnListarTodos = new JButton("Listar Todos");
        btnListarTodos.setBounds(450, 201, 130, 22);
        contentPane.add(btnListarTodos);

        // Tabela
        String[] colunas = {"ID", "Nome", "Preço", "Estoque", "Categoria"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProdutos = new JTable(modelo);
        tblProdutos.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblProdutos.getColumnModel().getColumn(1).setPreferredWidth(220);
        tblProdutos.getColumnModel().getColumn(2).setPreferredWidth(90);
        tblProdutos.getColumnModel().getColumn(3).setPreferredWidth(60);
        tblProdutos.getColumnModel().getColumn(4).setPreferredWidth(160);

        JScrollPane scroll = new JScrollPane(tblProdutos);
        scroll.setBounds(10, 235, 720, 185);
        contentPane.add(scroll);

        JPanel panel = new JPanel();
        panel.setBounds(0, 430, 744, 38);
        contentPane.add(panel);

        JButton btnSalvar = new JButton("Salvar");
        JButton btnAlterar = new JButton("Alterar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");
        panel.add(btnSalvar); panel.add(btnAlterar);
        panel.add(btnExcluir); panel.add(btnLimpar);

        carregarCategorias();
        carregarTabela();

        // Seleção na tabela
        tblProdutos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblProdutos.getSelectedRow() != -1) {
                int linha = tblProdutos.getSelectedRow();
                txtCodigo.setText(modelo.getValueAt(linha, 0).toString());
                txtNome.setText(modelo.getValueAt(linha, 1).toString());
                txtPreco.setText(modelo.getValueAt(linha, 2).toString());
                txtEstoque.setText(modelo.getValueAt(linha, 3).toString());
                String catNome = modelo.getValueAt(linha, 4).toString();
                for (int i = 0; i < cbCategoria.getItemCount(); i++) {
                    if (cbCategoria.getItemAt(i).getNome().equals(catNome)) {
                        cbCategoria.setSelectedIndex(i); break;
                    }
                }
            }
        });

        btnSalvar.addActionListener(e -> {
            try {
                if (txtNome.getText().trim().isEmpty() || txtPreco.getText().trim().isEmpty()
                        || txtEstoque.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
                    return;
                }
                Produto p = buildProduto();
                new ProdutoDAO().salvar(p);
                JOptionPane.showMessageDialog(this, "Produto salvo com sucesso!");
                limpar(); carregarTabela();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
            }
        });

        btnAlterar.addActionListener(e -> {
            try {
                if (txtCodigo.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Selecione um produto na tabela!"); return;
                }
                Produto p = buildProduto();
                p.setId(Integer.parseInt(txtCodigo.getText()));
                new ProdutoDAO().alterar(p);
                JOptionPane.showMessageDialog(this, "Produto alterado com sucesso!");
                limpar(); carregarTabela();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
            }
        });

        btnExcluir.addActionListener(e -> {
            if (txtCodigo.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione um produto na tabela!"); return;
            }
            int op = JOptionPane.showConfirmDialog(this, "Excluir produto?", "Confirmação", JOptionPane.YES_NO_OPTION);
            if (op == JOptionPane.YES_OPTION) {
                new ProdutoDAO().excluir(Integer.parseInt(txtCodigo.getText()));
                JOptionPane.showMessageDialog(this, "Produto excluído com sucesso!");
                limpar(); carregarTabela();
            }
        });

        btnLimpar.addActionListener(e -> limpar());

        btnPesquisar.addActionListener(e -> {
            if (txtPesquisa.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Digite um nome para pesquisar!"); return;
            }
            modelo.setRowCount(0);
            List<Produto> lista = new ProdutoDAO().buscarPorNome(txtPesquisa.getText().trim());
            if (lista.isEmpty()) JOptionPane.showMessageDialog(this, "Nenhum produto encontrado!");
            for (Produto p : lista)
                modelo.addRow(new Object[]{p.getId(), p.getNome(), p.getPreco(), p.getEstoque(), p.getCategoria().getNome()});
        });

        btnListarTodos.addActionListener(e -> { txtPesquisa.setText(""); carregarTabela(); });
    }

    private Produto buildProduto() {
        Produto p = new Produto();
        p.setNome(txtNome.getText().trim());
        p.setPreco(new BigDecimal(txtPreco.getText().trim().replace(",", ".")));
        p.setEstoque(Integer.parseInt(txtEstoque.getText().trim()));
        p.setCategoria((Categoria) cbCategoria.getSelectedItem());
        return p;
    }

    private void carregarCategorias() {
        cbCategoria.removeAllItems();
        for (Categoria c : new CategoriaDAO().listar())
            cbCategoria.addItem(c);
    }

    private void carregarTabela() {
        modelo.setRowCount(0);
        for (Produto p : new ProdutoDAO().listar())
            modelo.addRow(new Object[]{p.getId(), p.getNome(), p.getPreco(), p.getEstoque(), p.getCategoria().getNome()});
    }

    private void limpar() {
        txtCodigo.setText(""); txtNome.setText(""); txtPreco.setText("");
        txtEstoque.setText(""); txtPesquisa.setText("");
        if (cbCategoria.getItemCount() > 0) cbCategoria.setSelectedIndex(0);
        tblProdutos.clearSelection();
    }

    private JLabel addLabel(JPanel p, String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Tahoma", Font.BOLD, 10));
        lbl.setBounds(x, y, 120, 14);
        p.add(lbl); return lbl;
    }

    private JTextField addField(JPanel p, int x, int y, int w, int h) {
        JTextField tf = new JTextField();
        tf.setBounds(x, y, w, h);
        p.add(tf); return tf;
    }
}
