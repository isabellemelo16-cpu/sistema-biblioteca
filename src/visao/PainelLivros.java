package visao;

import controle.Biblioteca;
import excecao.DadosInvalidosException;
import excecao.OperacaoInvalidaException;
import modelo.Livro;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class PainelLivros extends JPanel {

    private final Biblioteca biblioteca;
    private final JTextField txtBusca = new JTextField();
    private final JTextField txtTitulo = new JTextField();
    private final JTextField txtAutor = new JTextField();
    private final JTextField txtAno = new JTextField();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Código", "Título", "Autor", "Ano", "Situação"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false; // a tabela é somente leitura
        }
    };
    private final JTable tabela = new JTable(modelo);

    // null = cadastrando um livro novo; preenchido = editando um existente
    private Integer codigoSelecionado = null;

    public PainelLivros(Biblioteca biblioteca) {
        this.biblioteca = biblioteca;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Parte de cima: busca
        JPanel topo = new JPanel(new BorderLayout(5, 5));
        JButton btnBuscar = new JButton("Buscar");
        topo.add(new JLabel("Buscar (título ou autor):"), BorderLayout.WEST);
        topo.add(txtBusca, BorderLayout.CENTER);
        topo.add(btnBuscar, BorderLayout.EAST);

        // Parte de baixo: formulário e botões
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Título:"));
        form.add(txtTitulo);
        form.add(new JLabel("Autor:"));
        form.add(txtAutor);
        form.add(new JLabel("Ano de publicação:"));
        form.add(txtAno);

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

        // Ao clicar numa linha, preenche o formulário para edição
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (!e.getValueIsAdjusting() && linha >= 0) {
                codigoSelecionado = (Integer) modelo.getValueAt(linha, 0);
                txtTitulo.setText((String) modelo.getValueAt(linha, 1));
                txtAutor.setText((String) modelo.getValueAt(linha, 2));
                txtAno.setText(String.valueOf(modelo.getValueAt(linha, 3)));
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
            String titulo = txtTitulo.getText();
            String autor = txtAutor.getText();
            int ano = Integer.parseInt(txtAno.getText().trim());

            if (codigoSelecionado == null) {
                biblioteca.cadastrarLivro(titulo, autor, ano);
                JOptionPane.showMessageDialog(this, "Livro cadastrado com sucesso!");
            } else {
                biblioteca.alterarLivro(codigoSelecionado, titulo, autor, ano);
                JOptionPane.showMessageDialog(this, "Livro alterado com sucesso!");
            }
            limpar();
            atualizar();
        } catch (NumberFormatException ex) {
            erro("O ano deve ser um número inteiro (ex.: 1999).");
        } catch (DadosInvalidosException | OperacaoInvalidaException ex) {
            erro(ex.getMessage());
        }
    }

    private void excluir() {
        if (codigoSelecionado == null) {
            erro("Selecione um livro na tabela para excluir.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir este livro?", "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            biblioteca.excluirLivro(codigoSelecionado);
            JOptionPane.showMessageDialog(this, "Livro excluído com sucesso!");
            limpar();
            atualizar();
        } catch (OperacaoInvalidaException ex) {
            erro(ex.getMessage());
        }
    }

    private void limpar() {
        codigoSelecionado = null;
        txtTitulo.setText("");
        txtAutor.setText("");
        txtAno.setText("");
        tabela.clearSelection();
    }

    // Recarrega a tabela com os livros (aplicando o filtro da busca)
    public void atualizar() {
        modelo.setRowCount(0);
        List<Livro> lista = biblioteca.listarLivros(txtBusca.getText());
        for (Livro l : lista) {
            modelo.addRow(new Object[]{
                l.getCodigo(), l.getTitulo(), l.getAutor(), l.getAno(),
                l.isDisponivel() ? "Disponível" : "Emprestado"
            });
        }
    }

    private void erro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}