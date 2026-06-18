package view;

import dao.ClienteDAO;
import entity.Cliente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class FormularioConsultaClienteModal extends JDialog {

    private static final long serialVersionUID = 1L;
    private DefaultTableModel modelo;
    private JTable tabela;
    private Cliente clienteSelecionado;

    public FormularioConsultaClienteModal(Frame parent) {
        super(parent, true);
        setTitle("Selecionar Cliente");
        setBounds(100, 100, 620, 420);
        setLocationRelativeTo(null);

        JPanel contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lbl = new JLabel("Selecione um cliente:");
        lbl.setFont(new Font("Tahoma", Font.BOLD, 13));
        lbl.setBounds(15, 10, 250, 20);
        contentPane.add(lbl);

        modelo = new DefaultTableModel(new String[]{"ID", "Nome", "E-mail"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modelo);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBounds(15, 38, 574, 280);
        contentPane.add(scroll);

        JButton btnSelecionar = new JButton("Selecionar");
        btnSelecionar.setBounds(230, 335, 150, 32);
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
        if (linha == -1) { JOptionPane.showMessageDialog(this, "Selecione um cliente!"); return; }
        List<Cliente> lista = new ClienteDAO().listar();
        clienteSelecionado = lista.get(linha);
        dispose();
    }

    private void carregarTabela() {
        modelo.setRowCount(0);
        for (Cliente c : new ClienteDAO().listar())
            modelo.addRow(new Object[]{c.getId(), c.getNome(), c.getEmail()});
    }

    public Cliente getClienteSelecionado() { return clienteSelecionado; }
}
