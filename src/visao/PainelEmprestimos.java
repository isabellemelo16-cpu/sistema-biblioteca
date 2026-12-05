package visao;

import controle.Biblioteca;
import excecao.OperacaoInvalidaException;
import modelo.Emprestimo;
import modelo.Leitor;
import modelo.Livro;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class PainelEmprestimos extends JPanel {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Biblioteca biblioteca;
    private final JComboBox<Leitor> cmbLeitor = new JComboBox<>();
    private final JComboBox<Livro> cmbLivro = new JComboBox<>();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Livro", "Leitor", "Empréstimo", "Previsto", "Devolução", "Multa"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public PainelEmprestimos(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEmprestar = new JButton("Emprestar");
        topo.add(new JLabel("Leitor:"));
        topo.add(cmbLeitor);
        topo.add(new JLabel("Livro:"));
        topo.add(cmbLivro);
        topo.add(btnEmprestar);

        JButton btnDevolver = new JButton("Devolver livro selecionado");
        JPanel sul = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sul.add(btnDevolver);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(sul, BorderLayout.SOUTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        btnEmprestar.addActionListener(e -> emprestar());
        btnDevolver.addActionListener(e -> devolver());

        atualizar();
    }

    private void emprestar() {
        Leitor leitor = (Leitor) cmbLeitor.getSelectedItem();
        Livro livro = (Livro) cmbLivro.getSelectedItem();
        if (leitor == null || livro == null) {
            erro("Selecione um leitor e um livro disponível.");
            return;
        }
        try {
            Emprestimo emp = biblioteca.emprestar(leitor.getId(), livro.getCodigo());
            JOptionPane.showMessageDialog(this, "Empréstimo realizado!\nDevolução até: "
                    + emp.getDataPrevista().format(FORMATO));
            atualizar();
        } catch (OperacaoInvalidaException ex) {
            erro(ex.getMessage());
        }
    }

    private void devolver() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            erro("Selecione um empréstimo na tabela.");
            return;
        }
        int id = (Integer) modelo.getValueAt(linha, 0);
        try {
            Emprestimo emp = biblioteca.devolver(id);
            String msg = "Livro devolvido com sucesso!";
            if (emp.getMulta() > 0) {
                msg += String.format("\nAtraso de %d dia(s). Multa: R$ %.2f",
                        emp.getDiasAtraso(), emp.getMulta());
            }
            JOptionPane.showMessageDialog(this, msg);
            atualizar();
        } catch (OperacaoInvalidaException ex) {
            erro(ex.getMessage());
        }
    }

    // Recarrega as caixas de seleção e a tabela
    public void atualizar() {
        cmbLeitor.removeAllItems();
        for (Leitor l : biblioteca.listarLeitores("")) {
            cmbLeitor.addItem(l);
        }
        cmbLivro.removeAllItems();
        for (Livro l : biblioteca.listarLivrosDisponiveis()) {
            cmbLivro.addItem(l);
        }

        modelo.setRowCount(0);
        for (Emprestimo e : biblioteca.listarEmprestimos()) {
            modelo.addRow(new Object[]{
                e.getId(),
                e.getLivro().getTitulo(),
                e.getLeitor().getNome(),
                formatar(e.getDataEmprestimo()),
                formatar(e.getDataPrevista()),
                e.getDataDevolucao() == null ? "-" : formatar(e.getDataDevolucao()),
                String.format("R$ %.2f", e.getMulta())
            });
        }
    }

    private String formatar(LocalDate data) {
        return data.format(FORMATO);
    }

    private void erro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
