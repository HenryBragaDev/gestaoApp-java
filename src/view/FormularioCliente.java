package view;

import dao.ClienteDAO;
import entity.Cliente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FormularioCliente extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private DefaultTableModel modelo;
    private JTextField txtCodigo;
    private JTextField txtNome;
    private JTextField txtEmail;
    private JTable tblClientes;
    private JTextField txtPesquisa;

    public FormularioCliente() {
        setTitle("Cadastro de Clientes");
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 620, 430);
        setLocationRelativeTo(null);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // Código
        JLabel lblCodigo = new JLabel("Código");
        lblCodigo.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblCodigo.setBounds(10, 10, 50, 14);
        contentPane.add(lblCodigo);

        txtCodigo = new JTextField();
        txtCodigo.setEnabled(false);
        txtCodigo.setBounds(10, 26, 70, 20);
        contentPane.add(txtCodigo);

        // Nome
        JLabel lblNome = new JLabel("Nome");
        lblNome.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblNome.setBounds(10, 52, 50, 14);
        contentPane.add(lblNome);

        txtNome = new JTextField();
        txtNome.setBounds(10, 68, 360, 20);
        contentPane.add(txtNome);

        // Email
        JLabel lblEmail = new JLabel("E-mail");
        lblEmail.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblEmail.setBounds(10, 96, 50, 14);
        contentPane.add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(10, 112, 360, 20);
        contentPane.add(txtEmail);

        // Pesquisa
        JLabel lblPesquisa = new JLabel("Pesquisar por nome");
        lblPesquisa.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblPesquisa.setBounds(10, 140, 130, 14);
        contentPane.add(lblPesquisa);

        txtPesquisa = new JTextField();
        txtPesquisa.setBounds(10, 156, 300, 20);
        contentPane.add(txtPesquisa);

        JButton btnPesquisar = new JButton("Pesquisar");
        btnPesquisar.setBounds(320, 155, 110, 22);
        contentPane.add(btnPesquisar);

        JButton btnListarTodos = new JButton("Listar Todos");
        btnListarTodos.setBounds(440, 155, 120, 22);
        contentPane.add(btnListarTodos);

        // Tabela
        String[] colunas = {"ID", "Nome", "E-mail"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblClientes = new JTable(modelo);
        tblClientes.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblClientes.getColumnModel().getColumn(1).setPreferredWidth(200);
        tblClientes.getColumnModel().getColumn(2).setPreferredWidth(250);

        JScrollPane scroll = new JScrollPane(tblClientes);
        scroll.setBounds(10, 185, 580, 160);
        contentPane.add(scroll);

        // Botões
        JPanel panel = new JPanel();
        panel.setBounds(0, 355, 604, 38);
        contentPane.add(panel);

        JButton btnSalvar = new JButton("Salvar");
        JButton btnAlterar = new JButton("Alterar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");

        panel.add(btnSalvar);
        panel.add(btnAlterar);
        panel.add(btnExcluir);
        panel.add(btnLimpar);

        carregarTabela();

        // Eventos
        tblClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblClientes.getSelectedRow() != -1) {
                int linha = tblClientes.getSelectedRow();
                txtCodigo.setText(modelo.getValueAt(linha, 0).toString());
                txtNome.setText(modelo.getValueAt(linha, 1).toString());
                txtEmail.setText(modelo.getValueAt(linha, 2).toString());
            }
        });

        btnSalvar.addActionListener(e -> {
            if (txtNome.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
                return;
            }
            Cliente c = new Cliente();
            c.setNome(txtNome.getText().trim());
            c.setEmail(txtEmail.getText().trim());
            new ClienteDAO().salvar(c);
            JOptionPane.showMessageDialog(this, "Cliente salvo com sucesso!");
            limpar(); carregarTabela();
        });

        btnAlterar.addActionListener(e -> {
            if (txtCodigo.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela!");
                return;
            }
            if (txtNome.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
                return;
            }
            Cliente c = new Cliente();
            c.setId(Integer.parseInt(txtCodigo.getText()));
            c.setNome(txtNome.getText().trim());
            c.setEmail(txtEmail.getText().trim());
            new ClienteDAO().alterar(c);
            JOptionPane.showMessageDialog(this, "Cliente alterado com sucesso!");
            limpar(); carregarTabela();
        });

        btnExcluir.addActionListener(e -> {
            if (txtCodigo.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela!");
                return;
            }
            int op = JOptionPane.showConfirmDialog(this,
                    "Deseja excluir este cliente?", "Confirmação", JOptionPane.YES_NO_OPTION);
            if (op == JOptionPane.YES_OPTION) {
                new ClienteDAO().excluir(Integer.parseInt(txtCodigo.getText()));
                JOptionPane.showMessageDialog(this, "Cliente excluído com sucesso!");
                limpar(); carregarTabela();
            }
        });

        btnLimpar.addActionListener(e -> limpar());

        btnPesquisar.addActionListener(e -> {
            if (txtPesquisa.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Digite um nome para pesquisar!");
                return;
            }
            modelo.setRowCount(0);
            List<Cliente> lista = new ClienteDAO().buscarPorNome(txtPesquisa.getText().trim());
            if (lista.isEmpty()) JOptionPane.showMessageDialog(this, "Nenhum cliente encontrado!");
            for (Cliente c : lista)
                modelo.addRow(new Object[]{c.getId(), c.getNome(), c.getEmail()});
        });

        btnListarTodos.addActionListener(e -> {
            txtPesquisa.setText("");
            carregarTabela();
        });
    }

    private void carregarTabela() {
        modelo.setRowCount(0);
        for (Cliente c : new ClienteDAO().listar())
            modelo.addRow(new Object[]{c.getId(), c.getNome(), c.getEmail()});
    }

    private void limpar() {
        txtCodigo.setText("");
        txtNome.setText("");
        txtEmail.setText("");
        tblClientes.clearSelection();
    }
}
