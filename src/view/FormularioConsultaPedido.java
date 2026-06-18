package view;

import dao.PedidoDAO;
import entity.ItemPedido;
import entity.Pedido;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FormularioConsultaPedido extends JFrame {

    private static final long serialVersionUID = 1L;

    private JTable tblPedidos;
    private JTable tblItens;
    private DefaultTableModel modeloPedidos;
    private DefaultTableModel modeloItens;
    private List<Pedido> pedidos;

    public FormularioConsultaPedido() {
        setTitle("Consulta de Pedidos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 940, 630);
        setLocationRelativeTo(null);

        JPanel contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // Tabela de pedidos
        JLabel lblPedidos = new JLabel("Pedidos");
        lblPedidos.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblPedidos.setBounds(10, 8, 100, 18);
        contentPane.add(lblPedidos);

        modeloPedidos = new DefaultTableModel(new String[]{"ID", "Cliente", "Data"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPedidos = new JTable(modeloPedidos);
        tblPedidos.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblPedidos.getColumnModel().getColumn(1).setPreferredWidth(350);
        tblPedidos.getColumnModel().getColumn(2).setPreferredWidth(100);

        JScrollPane scrollPedidos = new JScrollPane(tblPedidos);
        scrollPedidos.setBounds(10, 30, 900, 210);
        contentPane.add(scrollPedidos);

        // Tabela de itens
        JLabel lblItens = new JLabel("Itens do Pedido Selecionado");
        lblItens.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblItens.setBounds(10, 250, 260, 18);
        contentPane.add(lblItens);

        modeloItens = new DefaultTableModel(new String[]{"Produto", "Quantidade", "Preço Unit.", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblItens = new JTable(modeloItens);

        JScrollPane scrollItens = new JScrollPane(tblItens);
        scrollItens.setBounds(10, 272, 900, 200);
        contentPane.add(scrollItens);

        // Botões
        JPanel panel = new JPanel();
        panel.setBounds(0, 482, 924, 38);
        contentPane.add(panel);

        JButton btnNovo = new JButton("Novo Pedido");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnAtualizar = new JButton("Atualizar");
        panel.add(btnNovo); panel.add(btnEditar);
        panel.add(btnExcluir); panel.add(btnAtualizar);

        carregarPedidos();

        // Seleciona pedido - mostra itens
        tblPedidos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPedidos.getSelectedRow() != -1)
                carregarItens();
        });

        btnNovo.addActionListener(e -> {
            FormularioPedido tela = new FormularioPedido();
            tela.setVisible(true);
            tela.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosed(java.awt.event.WindowEvent we) {
                    carregarPedidos();
                }
            });
        });

        btnEditar.addActionListener(e -> {
            int linha = tblPedidos.getSelectedRow();
            if (linha == -1) { JOptionPane.showMessageDialog(this, "Selecione um pedido!"); return; }
            Pedido pedido = pedidos.get(linha);
            pedido.setItens(new PedidoDAO().buscarItens(pedido.getId()));
            FormularioPedido tela = new FormularioPedido(pedido);
            tela.setVisible(true);
            tela.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosed(java.awt.event.WindowEvent we) {
                    carregarPedidos();
                }
            });
        });

        btnExcluir.addActionListener(e -> {
            int linha = tblPedidos.getSelectedRow();
            if (linha == -1) { JOptionPane.showMessageDialog(this, "Selecione um pedido!"); return; }
            int op = JOptionPane.showConfirmDialog(this,
                    "Excluir o pedido #" + pedidos.get(linha).getId() + " e todos os seus itens?",
                    "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
            if (op == JOptionPane.YES_OPTION) {
                try {
                    new PedidoDAO().excluir(pedidos.get(linha).getId());
                    JOptionPane.showMessageDialog(this, "Pedido excluído com sucesso!");
                    carregarPedidos();
                    modeloItens.setRowCount(0);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao excluir: " + ex.getMessage());
                }
            }
        });

        btnAtualizar.addActionListener(e -> carregarPedidos());
    }

    private void carregarPedidos() {
        modeloPedidos.setRowCount(0);
        modeloItens.setRowCount(0);
        pedidos = new PedidoDAO().listar();
        for (Pedido p : pedidos)
            modeloPedidos.addRow(new Object[]{p.getId(), p.getCliente().getNome(), p.getData()});
    }

    private void carregarItens() {
        modeloItens.setRowCount(0);
        int linha = tblPedidos.getSelectedRow();
        if (linha == -1) return;
        Pedido pedido = pedidos.get(linha);
        for (ItemPedido item : new PedidoDAO().buscarItens(pedido.getId())) {
            java.math.BigDecimal subtotal = item.getProduto().getPreco()
                    .multiply(new java.math.BigDecimal(item.getQuantidade()));
            modeloItens.addRow(new Object[]{
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getProduto().getPreco(),
                subtotal
            });
        }
    }
}
