package modelo;

import excecao.DadosInvalidosException;

/**
 * Classe abstrata: não existe "um leitor genérico", ele é sempre
 * um Aluno ou um Professor. Cada subclasse define suas próprias regras.
 */
public abstract class Leitor implements Pesquisavel {

    private int id;
    private String nome;
    private String cpf;
    private String telefone;

    public Leitor(int id, String nome, String cpf, String telefone)
            throws DadosInvalidosException {
        this.id = id;
        setNome(nome);
        setCpf(cpf);
        setTelefone(telefone);
    }

    // Métodos abstratos: cada subclasse implementa do seu jeito (polimorfismo)
    public abstract int getPrazoDias();

    public abstract double getMultaPorDia();

    public abstract String getTipo();

    public double calcularMulta(int diasAtraso) {
        if (diasAtraso <= 0) {
            return 0;
        }
        return diasAtraso * getMultaPorDia();
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws DadosInvalidosException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new DadosInvalidosException("O nome é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) throws DadosInvalidosException {
        // Guarda apenas os números
        String numeros = (cpf == null) ? "" : cpf.replaceAll("\\D", "");
        if (numeros.length() != 11) {
            throw new DadosInvalidosException("O CPF deve ter 11 números.");
        }
        this.cpf = numeros;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) throws DadosInvalidosException {
        if (telefone == null || telefone.trim().isEmpty()) {
            throw new DadosInvalidosException("O telefone é obrigatório.");
        }
        this.telefone = telefone.trim();
    }

    @Override
    public boolean corresponde(String termo) {
        String t = termo.toLowerCase();
        return nome.toLowerCase().contains(t) || cpf.contains(t);
    }

    @Override
    public String toString() {
        return id + " - " + nome + " (" + getTipo() + ")";
    }
}