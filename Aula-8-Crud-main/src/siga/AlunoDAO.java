package siga;

import java.util.List;

/**
 * Contrato de persistência para a entidade {@link Aluno}.
 *
 * <p>Isola a camada de regras de negócio ({@link ServicoAluno}) da tecnologia
 * de armazenamento utilizada (memória, banco relacional ou arquivo).</p>
 */
public interface AlunoDAO {

    /**
     * Persiste um novo aluno no repositório de dados.
     *
     * @param aluno instância válida de {@link Aluno} com matrícula única não nula
     * @throws IllegalStateException caso já exista um aluno cadastrado com a mesma matrícula
     */
    void inserir(Aluno aluno);

    /**
     * Consulta um aluno pela sua matrícula exata.
     *
     * @param matricula código identificador único da matrícula (ex.: {@code "2026001"})
     * @return o {@link Aluno} encontrado, ou {@code null} caso não exista registro correspondente
     */
    Aluno buscarPorMatricula(String matricula);

    /**
     * Retorna todos os alunos atualmente armazenados.
     *
     * @return lista contendo os alunos cadastrados; retorna lista vazia caso não haja registros
     */
    List<Aluno> listarTodos();

    /**
     * Atualiza os dados de um aluno já existente com base na sua matrícula.
     *
     * @param aluno instância contendo a matrícula existente e os novos dados atualizados
     * @throws IllegalStateException caso não exista aluno com a matrícula informada
     */
    void atualizar(Aluno aluno);

    /**
     * Remove permanentemente o registro de um aluno pelo número de matrícula.
     *
     * @param matricula código identificador único do aluno a ser removido
     * @throws IllegalStateException caso a matrícula não seja encontrada no repositório
     */
    void remover(String matricula);
}