package siga;

import java.util.List;

/**
 * Serviço responsável pelas regras de negócio e validações do cadastro de alunos.
 *
 * <p>Garante que nenhum aluno seja inserido ou alterado com nome em branco
 * ou média fora da escala institucional de {@code 0.0} a {@code 10.0}.</p>
 */
public class ServicoAluno {

    private final AlunoDAO dao;

    /**
     * Constrói o serviço injetando a implementação de persistência.
     *
     * @param dao implementação concreta de {@link AlunoDAO} utilizada para armazenar os dados
     */
    public ServicoAluno(AlunoDAO dao) {
        this.dao = dao;
    }

    /**
     * Valida os dados cadastrais e registra um novo aluno no sistema.
     *
     * @param aluno entidade {@link Aluno} contendo nome obrigatório e média na faixa
     *              de {@code 0.0} a {@code 10.0} (inclusive)
     * @throws IllegalArgumentException se o nome for nulo/vazio ou se a média estiver
     *                                  menor que {@code 0.0} ou maior que {@code 10.0}
     * @throws IllegalStateException    se já existir aluno cadastrado com a mesma matrícula
     */
    public void cadastrar(Aluno aluno) {
        validar(aluno);
        dao.inserir(aluno);
    }

    /**
     * Busca um aluno ativo pelo número de matrícula, exigindo sua existência.
     *
     * @param matricula código da matrícula a ser pesquisada (ex.: {@code "2026001"})
     * @return instância de {@link Aluno} correspondente à matrícula informada
     * @throws IllegalStateException caso nenhum aluno seja encontrado para a matrícula
     */
    public Aluno consultar(String matricula) {
        Aluno aluno = dao.buscarPorMatricula(matricula);
        if (aluno == null) {
            throw new IllegalStateException(
                "Aluno com matrícula " + matricula + " não encontrado.");
        }
        return aluno;
    }

    /**
     * Lista todos os alunos cadastrados no sistema.
     *
     * @return cópia da lista de alunos cadastrados (vazia se não houver registros)
     */
    public List<Aluno> listarTodos() {
        return dao.listarTodos();
    }

    /**
     * Valida os novos dados e atualiza o cadastro de um aluno previamente existente.
     *
     * @param aluno objeto {@link Aluno} com matrícula já existente, nome não vazio e média
     *              entre {@code 0.0} e {@code 10.0}
     * @throws IllegalArgumentException se o nome for inválido ou a média estiver fora de {@code [0.0, 10.0]}
     * @throws IllegalStateException    se a matrícula informada não existir no cadastro
     */
    public void alterar(Aluno aluno) {
        validar(aluno);
        consultar(aluno.getMatricula());
        dao.atualizar(aluno);
    }

    /**
     * Remove o cadastro de um aluno após confirmar que a matrícula existe.
     *
     * @param matricula código da matrícula do aluno a ser excluído
     * @throws IllegalStateException se não houver aluno cadastrado com a matrícula informada
     */
    public void excluir(String matricula) {
        consultar(matricula);
        dao.remover(matricula);
    }

    private void validar(Aluno aluno) {
        if (aluno.getNome() == null || aluno.getNome().isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }
        if (aluno.getMedia() < 0 || aluno.getMedia() > 10) {
            throw new IllegalArgumentException("Média deve estar entre 0 e 10.");
        }
    }
}