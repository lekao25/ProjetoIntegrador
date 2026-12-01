package siga;

/**
 * Define o contrato para políticas de cálculo de desconto aplicadas sobre
 * o valor bruto de uma mensalidade acadêmica.
 *
 * <p>As implementações devem respeitar o Princípio Aberto/Fechado (OCP),
 * permitindo adicionar novas modalidades de desconto sem alterar a classe
 * {@link Matricula}.</p>
 */
public interface Desconto {

    /**
     * Calcula o valor final da mensalidade após aplicar o percentual de desconto
     * correspondente à regra da implementação.
     *
     * @param valorBase valor bruto da mensalidade em reais (R$); deve ser maior ou
     *                  igual a {@code 0.0}. Caso seja {@code 0.0}, o retorno será {@code 0.0}
     * @return valor líquido a pagar em reais (R$), sempre maior ou igual a {@code 0.0}
     * @throws IllegalArgumentException caso {@code valorBase} seja negativo
     */
    double aplicar(double valorBase);
}