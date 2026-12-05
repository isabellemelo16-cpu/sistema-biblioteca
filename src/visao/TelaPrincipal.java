package visao;

import controle.Biblioteca;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class TelaPrincipal extends JFrame {

    public TelaPrincipal() {
        super("Sistema de Biblioteca");

        Biblioteca biblioteca = new Biblioteca();
        biblioteca.carregarDadosExemplo();

        PainelLivros painelLivros = new PainelLivros(biblioteca);
        PainelLeitores painelLeitores = new PainelLeitores(biblioteca);
        PainelEmprestimos painelEmprestimos = new PainelEmprestimos(biblioteca);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Livros", painelLivros);
        abas.addTab("Leitores", painelLeitores);
        abas.addTab("Empréstimos", painelEmprestimos);

        // Ao trocar de aba, todas as telas recarregam os dados
        abas.addChangeListener(e -> {
            painelLivros.atualizar();
            painelLeitores.atualizar();
            painelEmprestimos.atualizar();
        });

        add(abas);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null); // centraliza na tela
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
