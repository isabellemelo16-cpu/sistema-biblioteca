# Sistema de Biblioteca

Trabalho final da disciplina de Programação — desenvolvido em Java (Swing) com NetBeans.

## Objetivo
Sistema para gerenciar o acervo de livros de uma biblioteca, seus leitores e os empréstimos e devoluções.

## Funcionalidades
- CRUD de livros (cadastro, consulta, alteração e exclusão)
- CRUD de leitores (Aluno e Professor)
- Empréstimo e devolução de livros
- Prazo e multa por atraso diferentes para cada tipo de leitor
- Limite de 3 empréstimos ativos por leitor
- Busca por título, autor, nome ou CPF
- Validação de dados e tratamento de exceções

## Conceitos de POO aplicados
- Classe abstrata: “Leitor”
- Herança: “Aluno” e “Professor” estendem “Leitor”
- Polimorfismo: prazo e multa específicos de cada subclasse
- Interface: “Pesquisavel”
- Encapsulamento: atributos privados com getters e setters
- Coleções: “ArrayList”
- Exceções personalizadas: “DadosInvalidosException” e “OperacaoInvalidaException”

## Como executar
1. Instale o JDK 11 ou superior e o Apache NetBeans.
2. Clone o repositório: `git clone <https://github.com/isabellemelo16-cpu/sistema-biblioteca>`
3. No NetBeans: File → Open Project e selecione a pasta do projeto.
4. Execute a classe `visao.TelaPrincipal` (Run File).

## Observação
Os dados são armazenados em memória, ou seja, são perdidos ao fechar o programa. O sistema já inicia com dados de exemplo.

## Autor
Isabelle Cristina Oliveira Melo

