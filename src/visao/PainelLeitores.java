package visao;

import controle.Biblioteca;
import excecao.DadosInvalidosException;
import excecao.OperacaoInvalidaException;
import modelo.Leitor;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class PainelLeitores extends JPanel {

    private final Biblioteca biblioteca;
    private final JTextField txtBusca = new JTextField();
    private final JComboBox<String> cmbTipo =
            new JComboBox<>(new String[]{"Aluno", "Professor"});
    private final JTextField txtNome = new JTextField();
    private final JTextField txtCpf = new JTextField();
    private final JTextField txtTelefone = new JTextField();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Tipo", "Nome", "CPF", "Telefone", "Prazo"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    private Integer idSelecionado = null;

    public PainelLeitores(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topo = new JPanel(new BorderLayout(5, 5));
        JButton btnBuscar = new JButton("Buscar");
        topo.add(new JLabel("Buscar (nome ou CPF):"), BorderLayout.WEST);
        topo.add(txtBusca, BorderLayout.CENTER);
        topo.add(btnBuscar, BorderLayout.EAST);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Tipo:"));
        form.add(cmbTipo);
        form.add(new JLabel("Nome:"));
        form.add(txtNome);
        form.add(new JLabel("CPF (11 números):"));
        form.add(txtCpf);
        form.add(new JLabel("Telefone:"));
        form.add(txtTelefone);

        JButton btnSalvar = new JButton("Salvar");
        JButton btnLimpar = new JButton("Novo / Limpar");
        JButton btnExcluir = new JButton("Excluir");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnSalvar);
        botoes.add(btnLimpar);
        botoes.add(btnExcluir);

        JPanel sul = new JPanel(new BorderLayout(5, 5));
        sul.add(form, BorderLayout.NORTH);
        sul.add(botoes, BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(sul, BorderLayout.SOUTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (!e.getValueIsAdjusting() && linha >= 0) {
                idSelecionado = (Integer) modelo.getValueAt(linha, 0);
                cmbTipo.setSelectedItem(modelo.getValueAt(linha, 1));
                cmbTipo.setEnabled(false); // o tipo não muda depois de cadastrado
                txtNome.setText((String) modelo.getValueAt(linha, 2));
                txtCpf.setText((String) modelo.getValueAt(linha, 3));
                txtTelefone.setText((String) modelo.getValueAt(linha, 4));
            }
        });

        btnBuscar.addActionListener(e -> atualizar());
        btnSalvar.addActionListener(e -> salvar());
        btnLimpar.addActionListener(e -> limpar());
        btnExcluir.addActionListener(e -> excluir());

        atualizar();
    }

    private void salvar() {
        try {
            if (idSelecionado == null) {
                biblioteca.cadastrarLeitor((String) cmbTipo.getSelectedItem(),
                        txtNome.getText(), txtCpf.getText(), txtTelefone.getText());
                JOptionPane.showMessageDialog(this, "Leitor cadastrado com sucesso!");
            } else {
                biblioteca.alterarLeitor(idSelecionado,
                        txtNome.getText(), txtCpf.getText(), txtTelefone.getText());
                JOptionPane.showMessageDialog(this, "Leitor alterado com sucesso!");
            }
            limpar();
            atualizar();
        } catch (DadosInvalidosException | OperacaoInvalidaException ex) {
            erro(ex.getMessage());
        }
    }

    private void excluir() {
        if (idSelecionado == null) {
            erro("Selecione um leitor na tabela para excluir.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir este leitor?", "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            biblioteca.excluirLeitor(idSelecionado);
            JOptionPane.showMessageDialog(this, "Leitor excluído com sucesso!");
            limpar();
            atualizar();
        } catch (OperacaoInvalidaException ex) {
            erro(ex.getMessage());
        }
    }

    private void limpar() {
        idSelecionado = null;
        cmbTipo.setEnabled(true);
        cmbTipo.setSelectedIndex(0);
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
        tabela.clearSelection();
    }

    public void atualizar() {
        modelo.setRowCount(0);
        List<Leitor> lista = biblioteca.listarLeitores(txtBusca.getText());
        for (Leitor l : lista) {
            modelo.addRow(new Object[]{
                l.getId(), l.getTipo(), l.getNome(), l.getCpf(), l.getTelefone(),
                l.getPrazoDias() + " dias"
            });
        }
    }

    private void erro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}