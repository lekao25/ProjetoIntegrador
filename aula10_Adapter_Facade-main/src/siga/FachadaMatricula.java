package siga;

/**
 * Fachada (Facade) que centraliza e orquestra o fluxo completo de efetivação
 * de matrícula acadêmica.
 *
 * <p>Encapsula a ordem obrigatória de execução entre os seis colaboradores do
 * subsistema: validação de CPF, consulta de aluno, verificação de vagas, cálculo
 * de desconto, persistência da matrícula, reserva de vaga e envio de e-mail.</p>
 */
public class FachadaMatricula {

    private final ValidadorCpf validadorCpf;
    private final AlunoDAO alunoDAO;
    private final ControleVagas controleVagas;
    private final CalculadoraDesconto calculadoraDesconto;
    private final MatriculaDAO matriculaDAO;
    private final NotificadorEmail notificador;

    /**
     * Inicializa a fachada com todos os componentes necessários ao subsistema de matrícula.
     *
     * @param validadorCpf        componente de validação sintática de CPF
     * @param alunoDAO            repositório para consulta do aluno
     * @param controleVagas       gerenciador de disponibilidade de vagas por turma
     * @param calculadoraDesconto calculadora do percentual de desconto aplicável ao aluno
     * @param matriculaDAO        repositório para gravação da matrícula efetivada
     * @param notificador         serviço de envio de confirmação por e-mail
     */
    public FachadaMatricula(ValidadorCpf validadorCpf, AlunoDAO alunoDAO,
                            ControleVagas controleVagas,
                            CalculadoraDesconto calculadoraDesconto,
                            MatriculaDAO matriculaDAO,
                            NotificadorEmail notificador) {
        this.validadorCpf = validadorCpf;
        this.alunoDAO = alunoDAO;
        this.controleVagas = controleVagas;
        this.calculadoraDesconto = calculadoraDesconto;
        this.matriculaDAO = matriculaDAO;
        this.notificador = notificador;
    }

    /**
     * Executa o processo completo de matrícula de um aluno em uma turma.
     *
     * <p>Além de retornar a matrícula criada, este método gera efeitos colaterais:
     * persiste o registro em {@link MatriculaDAO}, decrementa em 1 unidade o saldo de vagas
     * da turma em {@link ControleVagas} e dispara uma notificação de e-mail.</p>
     *
     * @param matricula   código de matrícula de um aluno previamente cadastrado (ex.: {@code "2024001"})
     * @param cpf         CPF do aluno contendo exatamente 11 dígitos numéricos (aceita máscara com
     *                    pontos e hífen, como {@code "123.456.789-09"}, ou apenas dígitos)
     * @param codigoTurma código identificador da turma com saldo de vagas maior que zero (ex.: {@code "DSM-2A"})
     * @return instância de {@link Matricula} efetivada, contendo o aluno, a turma e o desconto
     *         calculado na faixa de {@code 0.0} (0%) a {@code 0.50} (50%)
     * @throws IllegalArgumentException se o {@code cpf} for nulo ou não possuir 11 dígitos numéricos
     * @throws IllegalStateException    se o aluno não for encontrado no repositório ou se a turma
     *                                  informada não possuir vagas disponíveis ({@code <= 0})
     */
    public Matricula matricular(String matricula, String cpf, String codigoTurma) {
        if (!validadorCpf.valido(cpf)) {
            throw new IllegalArgumentException("CPF inválido.");
        }
        Aluno aluno = alunoDAO.buscarPorMatricula(matricula);
        if (aluno == null) {
            throw new IllegalStateException("Aluno não encontrado: " + matricula);
        }
        if (!controleVagas.haVaga(codigoTurma)) {
            throw new IllegalStateException("Turma sem vagas: " + codigoTurma);
        }

        double desconto = calculadoraDesconto.calcular(aluno);
        Matricula nova = new Matricula(aluno, codigoTurma, desconto);

        matriculaDAO.inserir(nova);
        controleVagas.reservar(codigoTurma);
        notificador.enviarConfirmacao(aluno, nova);

        return nova;
    }
}