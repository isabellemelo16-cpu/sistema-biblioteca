package controle;

import excecao.DadosInvalidosException;
import excecao.OperacaoInvalidaException;
import modelo.Aluno;
import modelo.Emprestimo;
import modelo.Leitor;
import modelo.Livro;
import modelo.Pesquisavel;
import modelo.Professor;
import java.util.ArrayList;
import java.util.List;

public class Biblioteca {

    private static final int LIMITE_EMPRESTIMOS = 3;

    private final List<Livro> livros = new ArrayList<>();
    private final List<Leitor> leitores = new ArrayList<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();

    private int proximoCodigoLivro = 1;
    private int proximoIdLeitor = 1;
    private int proximoIdEmprestimo = 1;

    // LIVROS

    public Livro cadastrarLivro(String titulo, String autor, int ano)
            throws DadosInvalidosException {
        Livro livro = new Livro(proximoCodigoLivro, titulo, autor, ano);
        livros.add(livro);
        proximoCodigoLivro++;
        return livro;
    }

    public Livro buscarLivro(int codigo) throws OperacaoInvalidaException {
        for (Livro l : livros) {
            if (l.getCodigo() == codigo) {
                return l;
            }
        }
        throw new OperacaoInvalidaException("Livro não encontrado.");
    }

    public List<Livro> listarLivros(String termo) {
        return filtrar(livros, termo);
    }

    public List<Livro> listarLivrosDisponiveis() {
        List<Livro> resultado = new ArrayList<>();
        for (Livro l : livros) {
            if (l.isDisponivel()) {
                resultado.add(l);
            }
        }
        return resultado;
    }

    public void alterarLivro(int codigo, String titulo, String autor, int ano)
            throws DadosInvalidosException, OperacaoInvalidaException {
        Livro livro = buscarLivro(codigo);
        // Cria um livro temporário só para validar tudo antes de alterar
        new Livro(codigo, titulo, autor, ano);
        livro.setTitulo(titulo);
        livro.setAutor(autor);
        livro.setAno(ano);
    }

    public void excluirLivro(int codigo) throws OperacaoInvalidaException {
        Livro livro = buscarLivro(codigo);
        if (!livro.isDisponivel()) {
            throw new OperacaoInvalidaException(
                    "Não é possível excluir um livro que está emprestado.");
        }
        livros.remove(livro);
    }

    // LEITORES

    public Leitor cadastrarLeitor(String tipo, String nome, String cpf, String telefone)
            throws DadosInvalidosException {
        Leitor leitor;
        if ("Professor".equals(tipo)) {
            leitor = new Professor(proximoIdLeitor, nome, cpf, telefone);
        } else {
            leitor = new Aluno(proximoIdLeitor, nome, cpf, telefone);
        }
        verificarCpfDuplicado(leitor.getCpf(), -1);
        leitores.add(leitor);
        proximoIdLeitor++;
        return leitor;
    }

    public Leitor buscarLeitor(int id) throws OperacaoInvalidaException {
        for (Leitor l : leitores) {
            if (l.getId() == id) {
                return l;
            }
        }
        throw new OperacaoInvalidaException("Leitor não encontrado.");
    }

    public List<Leitor> listarLeitores(String termo) {
        return filtrar(leitores, termo);
    }

    public void alterarLeitor(int id, String nome, String cpf, String telefone)
            throws DadosInvalidosException, OperacaoInvalidaException {
        Leitor leitor = buscarLeitor(id);
        // Leitor temporário apenas para validar os dados
        Leitor validacao = new Aluno(id, nome, cpf, telefone);
        verificarCpfDuplicado(validacao.getCpf(), id);
        leitor.setNome(nome);
        leitor.setCpf(cpf);
        leitor.setTelefone(telefone);
    }

    public void excluirLeitor(int id) throws OperacaoInvalidaException {
        Leitor leitor = buscarLeitor(id);
        if (contarEmprestimosAtivos(leitor) > 0) {
            throw new OperacaoInvalidaException(
                    "Não é possível excluir um leitor com empréstimo ativo.");
        }
        leitores.remove(leitor);
    }

    private void verificarCpfDuplicado(String cpf, int idIgnorar)
            throws DadosInvalidosException {
        for (Leitor l : leitores) {
            if (l.getCpf().equals(cpf) && l.getId() != idIgnorar) {
                throw new DadosInvalidosException("Já existe um leitor com este CPF.");
            }
        }
    }

    // EMPRÉSTIMOS
    public Emprestimo emprestar(int idLeitor, int codigoLivro)
            throws OperacaoInvalidaException {
        Leitor leitor = buscarLeitor(idLeitor);
        Livro livro = buscarLivro(codigoLivro);

        if (!livro.isDisponivel()) {
            throw new OperacaoInvalidaException("Este livro já está emprestado.");
        }
        if (contarEmprestimosAtivos(leitor) >= LIMITE_EMPRESTIMOS) {
            throw new OperacaoInvalidaException(
                    "O leitor já atingiu o limite de " + LIMITE_EMPRESTIMOS
                    + " empréstimos ativos.");
        }

        Emprestimo emprestimo = new Emprestimo(proximoIdEmprestimo, leitor, livro);
        proximoIdEmprestimo++;
        livro.setDisponivel(false);
        emprestimos.add(emprestimo);
        return emprestimo;
    }

    public Emprestimo devolver(int idEmprestimo) throws OperacaoInvalidaException {
        for (Emprestimo e : emprestimos) {
            if (e.getId() == idEmprestimo) {
                if (!e.isAtivo()) {
                    throw new OperacaoInvalidaException("Este livro já foi devolvido.");
                }
                e.devolver();
                e.getLivro().setDisponivel(true);
                return e;
            }
        }
        throw new OperacaoInvalidaException("Empréstimo não encontrado.");
    }

    public List<Emprestimo> listarEmprestimos() {
        return new ArrayList<>(emprestimos);
    }

    private int contarEmprestimosAtivos(Leitor leitor) {
        int total = 0;
        for (Emprestimo e : emprestimos) {
            if (e.isAtivo() && e.getLeitor().getId() == leitor.getId()) {
                total++;
            }
        }
        return total;
    }

    private <T extends Pesquisavel> List<T> filtrar(List<T> origem, String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return new ArrayList<>(origem);
        }
        List<T> resultado = new ArrayList<>();
        for (T item : origem) {
            if (item.corresponde(termo.trim())) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    public void carregarDadosExemplo() {
        try {
            cadastrarLivro("Percy Jackson - O ladrão de raios", "Rick Riordan", 2005);
            cadastrarLivro("Percy Jackson - Mar de Monstros", "Rick Riordan", 2006);
            cadastrarLivro("Percy Jackson - A maldição do Titã", "Rick Riordan", 2007);
            cadastrarLeitor("Aluno", "Isabelle Melo", "10971239606", "(35) 99127-0530");
            cadastrarLeitor("Professor", "Eduardo Henrique", "12345678960", "(35) 99999-8888");
        } catch (DadosInvalidosException e) {
            System.out.println("Erro ao carregar dados de exemplo: " + e.getMessage());
        }
    }
}
