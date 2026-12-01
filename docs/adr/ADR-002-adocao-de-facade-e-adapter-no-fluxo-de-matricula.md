# ADR-002: Uso de Adapter para integração legada e Facade na orquestração de matrícula

## Status
Aceito

## Contexto
Na evolução do módulo de matrículas (Aula 10), surgiram dois problemas estruturais críticos:
1. O componente externo `SecretariaLegadoWS` (que não pode ser modificado) retorna uma matriz `String[][]` com códigos textuais de situação (`"A"`, `"I"`, `"a"`). Tanto `ImportadorAlunos` quanto `RelatorioSituacao` convertiam essa matriz separadamente, gerando uma divergência onde a aluna `2024003` (com status `"a"` minúsculo) era importada como inativa, mas exibida como ativa no relatório.
2. A classe de apresentação `TelaMatricula` conhecia seis colaboradores internos (`ValidadorCpf`, `AlunoDAO`, `ControleVagas`, `CalculadoraDesconto`, `MatriculaDAO` e `NotificadorEmail`) e precisava executar a sequência exata de passos da matrícula.

## Decisão
Aplicar dois padrões estruturais GoF:
* **Adapter:** Criar a interface `FonteDeAlunos` e a classe `AdaptadorSecretariaLegado`, centralizando em um único ponto a tradução de `String[][]` para `List<Aluno>` com normalização `equalsIgnoreCase("A")`.
* **Facade:** Criar a classe `FachadaMatricula` com o método único `matricular(matricula, cpf, codigoTurma)`, encapsulando toda a orquestração do subsistema e deixando `TelaMatricula` com apenas um colaborador.

## Alternativa descartada
Foram descartadas as opções de:
1. Alterar o código-fonte de `SecretariaLegadoWS` para retornar `List<Aluno>`, pois o componente simula um serviço externo imutável;
2. Manter a sequência de validação, reserva de vaga e notificação dentro de `TelaMatricula`, pois isso duplicaria regras de negócio caso o sistema ganhe uma interface web ou API no futuro.

## Consequências
* **Positivas:** Eliminação definitiva da inconsistência de dados entre importação e relatório; redução drástica do acoplamento da camada de apresentação (`TelaMatricula`); isolamento do serviço legado em uma única classe adaptadora.
* **Negativas:** Aumento na quantidade de classes e interfaces no pacote `siga`; qualquer nova etapa obrigatória no processo de matrícula exige alteração centralizada em `FachadaMatricula`.