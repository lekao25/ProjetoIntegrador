# ADR-001: Adoção da interface AlunoDAO com persistência inicial em memória

## Status
Aceito

## Contexto
Nas etapas iniciais do SIGA (Aulas 3 e 7), a lógica de negócio das classes de serviço (`ServicoMatricula` e `ServicoAluno`) estava acoplada diretamente à forma de armazenamento dos dados (`GravadorMySQL` e `BancoSimulado`). Sempre que era necessário alterar a estrutura de armazenamento ou simular cenários de teste com matrículas duplicadas e notas inválidas, as regras de negócio precisavam ser modificadas ou dependiam de detalhes de infraestrutura.

## Decisão
Adotar o padrão **Data Access Object (DAO)** por meio da interface `AlunoDAO` (definindo os contratos `inserir`, `buscarPorMatricula`, `listarTodos`, `atualizar` e `remover`), injetando essa abstração via construtor nas classes de serviço (`ServicoAluno` e `ServicoMatricula`). Para o escopo da disciplina, a implementação padrão utilizada é `AlunoDAOMemoria`, apoiada em coleções nativas do Java (`ArrayList` e `LinkedHashMap`).

## Alternativa descartada
Considerou-se conectar o sistema diretamente a um banco de dados relacional via JDBC (MySQL/PostgreSQL) dentro das classes de serviço, ou manter chamadas estáticas diretas a um singleton concreto (`BancoSimulado`). Ambas as alternativas foram descartadas porque:
1. Acoplariam as regras de validação de domínio à disponibilidade de um servidor de banco de dados externo durante a correção;
2. Dificultariam a execução isolada e determinística dos cenários de teste em qualquer máquina com JDK 17+.

## Consequências
* **Positivas:** Desacoplamento total entre regras de negócio e persistência (respeitando SRP e DIP); execução imediata sem configuração de SGBD; possibilidade de substituir `AlunoDAOMemoria` por uma implementação JDBC futura sem alterar uma linha de `ServicoAluno`.
* **Negativas:** Os dados cadastrados são voláteis e são perdidos ao encerrar a execução do programa; regras de unicidade de matrícula precisam ser garantidas manualmente na implementação em memória.