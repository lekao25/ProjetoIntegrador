package siga;

import java.util.List;

/**
 * Contrato de leitura de alunos provenientes de fontes externas ou legadas.
 *
 * <p>Permite que clientes como {@link ImportadorAlunos} e {@link RelatorioSituacao}
 * consumam objetos de domínio {@link Aluno} sem depender do formato bruto da origem.</p>
 */
public interface FonteDeAlunos {

    /**
     * Obtém e converte todos os registros de alunos disponíveis na fonte externa.
     *
     * @return lista de instâncias {@link Aluno} já normalizadas com status ativo/inativo
     */
    List<Aluno> listar();
}