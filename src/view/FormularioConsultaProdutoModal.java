package view;

import dao.ProdutoDAO;
import entity.Produto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class FormularioConsultaProdutoModal extends JDialog {

    private static final long serialVersionUID = 1L;
    private DefaultTableModel modelo;
    private JTable tabela;
    private Produto produtoSelecionado;

    public FormularioConsultaProdutoModal(Frame parent) {
        super(parent, true);
        setTitle("Selecionar Produto");
        setBounds(100, 100, 720, 420);
        setLocationRelativeTo(null);

        JPanel contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lbl = new JLabel("Selecione um produto:");
        lbl.setFont(new Font("Tahoma", Font.BOLD, 13));
        lbl.setBounds(15, 10, 250, 20);
        contentPane.add(lbl);

        modelo = new DefaultTableModel(new String[]{"ID", "Nome", "Preço", "Estoque", "Categoria"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modelo);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(220);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBounds(15, 38, 680, 280);
        contentPane.add(scroll);

        JButton btnSelecionar = new JButton("Selecionar");
        btnSelecionar.setBounds(275, 335, 160, 32);
        contentPane.add(btnSelecionar);

        carregarTabela();

        btnSelecionar.addActionListener(e -> selecionar());
        tabela.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) selecionar();
            }
        });
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) { JOptionPane.showMessageDialog(this, "Selecione um produto!"); return; }
        List<Produto> lista = new ProdutoDAO().listar();
        produtoSelecionado = lista.get(linha);
        dispose();
    }

    private void carregarTabela() {
        modelo.setRowCount(0);
        for (Produto p : new ProdutoDAO().listar())
            modelo.addRow(new Object[]{p.getId(), p.getNome(), p.getPreco(), p.getEstoque(), p.getCategoria().getNome()});
    }

    public Produto getProdutoSelecionado() { return produtoSelecionado; }
}
