package view;

import manager.ScreenManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Principal extends JFrame {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        EventQueue.invokeLater(() -> {
            try {
                Principal frame = new Principal();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public Principal() {
        setTitle("Sistema de Gestão");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 800, 500);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Menu
        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        // Cadastro
        JMenu mnuCadastro = new JMenu("Cadastro");
        menuBar.add(mnuCadastro);

        JMenuItem mniCliente = new JMenuItem("Clientes");
        mniCliente.addActionListener(e -> ScreenManager.abrirTela("cliente", new FormularioCliente()));
        mnuCadastro.add(mniCliente);

        JMenuItem mniProduto = new JMenuItem("Produtos");
        mniProduto.addActionListener(e -> ScreenManager.abrirTela("produto", new FormularioProduto()));
        mnuCadastro.add(mniProduto);

        // Pedidos
        JMenu mnuPedido = new JMenu("Pedidos");
        menuBar.add(mnuPedido);

        JMenuItem mniNovoPedido = new JMenuItem("Novo Pedido");
        mniNovoPedido.addActionListener(e -> new FormularioPedido().setVisible(true));
        mnuPedido.add(mniNovoPedido);

        JMenuItem mniConsultarPedido = new JMenuItem("Consultar Pedidos");
        mniConsultarPedido.addActionListener(e ->
            ScreenManager.abrirTela("consultarPedido", new FormularioConsultaPedido()));
        mnuPedido.add(mniConsultarPedido);

        // Sair
        JMenu mnuSair = new JMenu("Sair");
        mnuSair.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int op = JOptionPane.showConfirmDialog(Principal.this,
                        "Deseja sair do sistema?", "Sair", JOptionPane.YES_NO_OPTION);
                if (op == JOptionPane.YES_OPTION) System.exit(0);
            }
        });
        menuBar.add(mnuSair);

        // Painel central
        JPanel contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        contentPane.setLayout(new BorderLayout());
        setContentPane(contentPane);

        JLabel lblBemVindo = new JLabel("Sistema de Gestão — selecione uma opção no menu acima", SwingConstants.CENTER);
        lblBemVindo.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblBemVindo.setForeground(new Color(60, 60, 100));
        contentPane.add(lblBemVindo, BorderLayout.CENTER);
    }
}
