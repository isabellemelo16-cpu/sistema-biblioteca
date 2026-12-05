package modelo;

import excecao.DadosInvalidosException;

public class Aluno extends Leitor {

    public Aluno(int id, String nome, String cpf, String telefone)
            throws DadosInvalidosException {
        super(id, nome, cpf, telefone);
    }

    @Override
    public int getPrazoDias() {
        return 7;
    }

    @Override
    public double getMultaPorDia() {
        return 1.00;
    }

    @Override
    public String getTipo() {
        return "Aluno";
    }
}
