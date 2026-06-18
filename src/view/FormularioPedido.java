package view;

import dao.PedidoDAO;
import entity.Cliente;
import entity.ItemPedido;
import entity.Pedido;
import entity.Produto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FormularioPedido extends JFrame {

    private static final long serialVersionUID = 1L;

    private JTextField txtCodigoCliente;
    private JTextField txtNomeCliente;
    private JTextField txtData;
    private JTable tabela;
    private DefaultTableModel modelo;
    private Pedido pedido;

    public FormularioPedido() {
        pedido = new Pedido();
        pedido.setData(LocalDate.now());
        init();
        setTitle("Novo Pedido");
    }

    public FormularioPedido(Pedido pedido) {
        this.pedido = pedido;
        init();
        setTitle("Editar Pedido #" + pedido.getId());
        carregarDados();
    }

    private void init() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 920, 540);
        setLocationRelativeTo(null);

        JPanel contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblCliente = new JLabel("Cliente");
        lblCliente.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblCliente.setBounds(10, 10, 60, 14);
        contentPane.add(lblCliente);

        txtCodigoCliente = new JTextField();
        txtCodigoCliente.setEnabled(false);
        txtCodigoCliente.setBounds(10, 26, 70, 22);
        contentPane.add(txtCodigoCliente);

        txtNomeCliente = new JTextField();
        txtNomeCliente.setEnabled(false);
        txtNomeCliente.setBounds(90, 26, 310, 22);
        contentPane.add(txtNomeCliente);

        JButton btnSelecionarCliente = new JButton("Selecionar Cliente");
        btnSelecionarCliente.setBounds(415, 25, 165, 25);
        contentPane.add(btnSelecionarCliente);

        JLabel lblData = new JLabel("Data");
        lblData.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblData.setBounds(10, 56, 60, 14);
        contentPane.add(lblData);

        txtData = new JTextField(pedido.getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        txtData.setEnabled(false);
        txtData.setBounds(10, 72, 120, 22);
        contentPane.add(txtData);

        JButton btnAdicionarProduto = new JButton("+ Adicionar Produto");
        btnAdicionarProduto.setBounds(10, 105, 185, 28);
        contentPane.add(btnAdicionarProduto);

        // Tabela — coluna Quantidade editável
        String[] colunas = {"Código", "Produto", "Quantidade"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 2 ? Integer.class : String.class;
            }
        };

        tabela = new JTable(modelo);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(60);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(350);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(90);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBounds(10, 145, 880, 270);
        contentPane.add(scroll);

        JButton btnRemoverItem = new JButton("Remover Item Selecionado");
        btnRemoverItem.setBounds(10, 425, 220, 25);
        contentPane.add(btnRemoverItem);

        JPanel panel = new JPanel();
        panel.setBounds(0, 458, 904, 38);
        contentPane.add(panel);

        JButton btnSalvar = new JButton("Salvar Pedido");
        JButton btnCancelar = new JButton("Cancelar");
        panel.add(btnSalvar);
        panel.add(btnCancelar);

        // Eventos

        btnSelecionarCliente.addActionListener(e -> {
            FormularioConsultaClienteModal modal = new FormularioConsultaClienteModal(this);
            modal.setVisible(true);
            Cliente c = modal.getClienteSelecionado();
            if (c != null) {
                pedido.setCliente(c);
                txtCodigoCliente.setText(String.valueOf(c.getId()));
                txtNomeCliente.setText(c.getNome());
            }
        });

        btnAdicionarProduto.addActionListener(e -> {
            if (pedido.getCliente() == null) {
                JOptionPane.showMessageDialog(this, "Selecione um cliente primeiro!");
                return;
            }
            // Garante que quantidades editadas não se percam ao abrir o modal
            confirmarEdicaoTabela();
            sincronizarQuantidades();

            FormularioConsultaProdutoModal modal = new FormularioConsultaProdutoModal(this);
            modal.setVisible(true);
            Produto p = modal.getProdutoSelecionado();
            if (p != null) {
                for (ItemPedido item : pedido.getItens()) {
                    if (item.getProduto().getId().equals(p.getId())) {
                        item.setQuantidade(item.getQuantidade() + 1);
                        recarregarTabela();
                        return;
                    }
                }
                ItemPedido item = new ItemPedido();
                item.setPedido(pedido);
                item.setProduto(p);
                item.setQuantidade(1);
                pedido.getItens().add(item);
                recarregarTabela();
            }
        });

        btnRemoverItem.addActionListener(e -> {
            confirmarEdicaoTabela();
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione um item para remover!");
                return;
            }
            pedido.getItens().remove(linha);
            recarregarTabela();
        });

        btnSalvar.addActionListener(e -> {
            // Para qualquer célula ainda em edição
            confirmarEdicaoTabela();

            if (pedido.getCliente() == null) {
                JOptionPane.showMessageDialog(this, "Selecione um cliente!");
                return;
            }
            if (modelo.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Adicione ao menos um produto!");
                return;
            }

            // Lê quantidades da tabela para os objetos
            sincronizarQuantidades();

            // Valida
            for (int i = 0; i < pedido.getItens().size(); i++) {
                if (pedido.getItens().get(i).getQuantidade() <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Quantidade inválida na linha " + (i + 1) + ". Use um valor maior que zero.");
                    return;
                }
            }

            try {
                if (pedido.getId() == null) {
                    new PedidoDAO().salvar(pedido);
                    JOptionPane.showMessageDialog(this, "Pedido salvo com sucesso!");
                } else {
                    new PedidoDAO().alterar(pedido);
                    JOptionPane.showMessageDialog(this, "Pedido atualizado com sucesso!");
                }
                dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erro ao salvar pedido:\n" + ex.getMessage());
            }
        });

        btnCancelar.addActionListener(e -> dispose());
    }

    private void carregarDados() {
        if (pedido.getCliente() != null) {
            txtCodigoCliente.setText(String.valueOf(pedido.getCliente().getId()));
            txtNomeCliente.setText(pedido.getCliente().getNome());
        }
        if (pedido.getData() != null)
            txtData.setText(pedido.getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        recarregarTabela();
    }

    private void recarregarTabela() {
        modelo.setRowCount(0);
        for (ItemPedido item : pedido.getItens()) {
            modelo.addRow(new Object[]{
                    item.getProduto().getId(),
                    item.getProduto().getNome(),
                    item.getQuantidade()
            });
        }
    }

    private void confirmarEdicaoTabela() {
        if (tabela.isEditing()) {
            tabela.getCellEditor().stopCellEditing();
        }
    }

    private void sincronizarQuantidades() {
        for (int i = 0; i < modelo.getRowCount() && i < pedido.getItens().size(); i++) {
            Object val = modelo.getValueAt(i, 2);
            try {
                int qtd = Integer.parseInt(val.toString().trim());
                pedido.getItens().get(i).setQuantidade(qtd);
            } catch (Exception ignored) {
                // mantém a quantidade anterior se o valor não for numérico
            }
        }
    }
}
