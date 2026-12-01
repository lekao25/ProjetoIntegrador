package siga;

/**
 * Define o contrato de comportamento e transição do ciclo de vida de uma
 * {@link Matricula} utilizando o padrão State.
 *
 * <p>Cada implementação representa um estado concreto ({@code PRE_MATRICULADA},
 * {@code CONFIRMADA}, {@code TRANCADA}, {@code CANCELADA} ou {@code CONCLUIDA})
 * e decide quais transições são permitidas a partir dele.</p>
 */
public interface EstadoMatricula {

    /**
     * Transiciona a matrícula para o estado {@code CONFIRMADA}.
     *
     * @param matricula contexto da matrícula que sofrerá a mudança de estado
     * @throws IllegalStateException se o estado atual não permitir confirmação
     *                               (ex.: matrícula já {@code CANCELADA} ou {@code CONCLUIDA})
     */
    void confirmar(Matricula matricula);

    /**
     * Transiciona a matrícula para o estado {@code TRANCADA}.
     *
     * @param matricula contexto da matrícula que sofrerá a mudança de estado
     * @throws IllegalStateException se o estado atual não permitir trancamento
     *                               (ex.: matrícula ainda {@code PRE_MATRICULADA} ou já {@code CONCLUIDA})
     */
    void trancar(Matricula matricula);

    /**
     * Transiciona a matrícula para o estado terminal {@code CANCELADA}.
     *
     * @param matricula contexto da matrícula que sofrerá a mudança de estado
     * @throws IllegalStateException se a matrícula já estiver {@code CANCELADA} ou {@code CONCLUIDA}
     */
    void cancelar(Matricula matricula);

    /**
     * Transiciona a matrícula para o estado terminal {@code CONCLUIDA}.
     *
     * @param matricula contexto da matrícula que sofrerá a mudança de estado
     * @throws IllegalStateException se a matrícula não estiver no estado {@code CONFIRMADA}
     */
    void concluir(Matricula matricula);

    /**
     * Retorna o identificador textual padronizado do estado atual.
     *
     * @return nome do estado em caixa alta (ex.: {@code "PRE_MATRICULADA"}, {@code "CONFIRMADA"})
     */
    String getNome();
}