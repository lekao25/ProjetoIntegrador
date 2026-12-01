# SIGA — Sistema de Gestão Acadêmica Simplificado

Projeto Integrador desenvolvido na disciplina de **Técnicas de Programação II (TP2)** — CST em Desenvolvimento de Software Multiplataforma · Fatec de Porto Ferreira (2026/2).

---

## 1. O que é o sistema?

O **SIGA** é um sistema acadêmico modular desenvolvido em **Java 17+**, construído de forma incremental ao longo das etapas práticas do semestre. O projeto modela o núcleo operacional de uma instituição de ensino superior (alunos, professores, turmas, matrículas, descontos, relatórios e documentos acadêmicos), aplicando princípios **SOLID**, persistência desacoplada com **DAO** e **Padrões de Projeto GoF** (Criacionais, Estruturais e Comportamentais).

## 2. Para que serve?

O sistema resolve problemas reais de manutenção, acoplamento e consistência de regras acadêmicas, permitindo:
* Gerenciar o ciclo de vida completo de alunos e matrículas sem acoplar regras de negócio ao meio de armazenamento;
* Integrar dados de sistemas legados externos sem espalhar conversões de formato pelo código;
* Unificar regras de cálculo de mensalidades, descontos e emissão de documentos institucionais evitando duplicação e falhas de ordem de execução.

## 3. Estrutura do Repositório e Como Executar

### Pré-requisitos
* **JDK 17** ou superior instalado e configurado no `PATH` (`java -version`).
* Terminal aberto na raiz do repositório.

### Organização das pastas por etapa
* `aula1/` — Modelagem inicial das entidades acadêmicas (`Aluno`, `Professor`, `Turma`, `Matricula`).
* `aula3-siga-solid-main/` — Refatoração aplicando SRP, OCP, LSP, ISP e DIP (cálculo de descontos e relatórios).
* `aula4-siga-uml-main/` — Implementação alinhada aos diagramas de classes e sequência UML.
* `aula5-siga-factory-main/` — Padrão *Factory Method* para criação de relatórios e documentos.
* `Aula-6-siga_criacionais-main/` — Padrões Criacionais (*Singleton*, *Builder* e *Abstract Factory* para conexão e consultas).
* `Aula-7-siga-dao-main/` — Separação de persistência com o padrão *DAO* (`AlunoDAO` e `AlunoDAOMemoria`).
* `Aula-8-Crud-main/` — Operações completas de CRUD e regras de negócio na camada `ServicoAluno`.
* `aula10_Adapter_Facade-main/` — Integração com secretaria legada via *Adapter* e orquestração de matrícula via *Facade*.
* `aula11-padroes-estruturais-main/` — Padrões Estruturais (*Decorator*, *Composite* e *Proxy*) aplicados ao domínio acadêmico.
* `aula12-padroes-comportamentais-main/` — Padrões Comportamentais (*Strategy*, *Observer* e *Command*).
* `aula13_siga-comportamentais-ii-main/` — *Template Method* para emissão de documentos acadêmicos e *State* para ciclo de vida da matrícula.
* `docs/adr/` — Registros de Decisão Arquitetural (*Architecture Decision Records*).

### Comandos para compilar e executar

**Módulo CRUD e DAO (`Aula-8-Crud-main`):**
```bash
javac -encoding UTF-8 -d bin Aula-8-Crud-main/src/siga/*.java
java -cp bin siga.Main
```

**Módulo Adapter e Facade (`aula10_Adapter_Facade-main`):**
```bash
javac -encoding UTF-8 -d bin aula10_Adapter_Facade-main/src/siga/*.java
java -cp bin siga.Main
```

**Módulo Template Method e State (`aula13_siga-comportamentais-ii-main`):**
```bash
javac -encoding UTF-8 -d bin aula13_siga-comportamentais-ii-main/src/siga/*.java
java -cp bin siga.Main
```

**Gerar documentação Javadoc localmente:**
```bash
javadoc -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -d docs/javadoc aula10_Adapter_Facade-main/src/siga/*.java
```

---

## 4. Arquitetura e Decisões de Projeto

1. **Como o sistema está dividido em camadas e pacotes?**  
   Todas as classes de cada entrega residem no pacote `siga`, separadas conceitualmente em: **Entidades de Domínio** (`Aluno`, `Turma`, `Matricula`), **Contratos e Persistência** (`AlunoDAO`, `AlunoDAOMemoria`), **Serviços e Regras de Negócio** (`ServicoAluno`, `Desconto`), **Integração e Orquestração** (`FonteDeAlunos`, `AdaptadorSecretariaLegado`, `FachadaMatricula`), **Estados e Documentos** (`EstadoMatricula`, `DocumentoAcademico`) e **Interface de Entrada** (`Main`, `TelaMatricula`).

2. **Por que utilizar interfaces como `AlunoDAO`, `Desconto` e `FonteDeAlunos`?**  
   Para aplicar o Princípio da Inversão de Dependência (DIP) e o Princípio Aberto/Fechado (OCP): os serviços dependem apenas de abstrações estáveis, permitindo trocar o armazenamento em memória por banco relacional ou adicionar novas políticas de desconto sem alterar os clientes.

3. **Qual problema o `AdaptadorSecretariaLegado` resolve?**  
   Isola a conversão do formato matricial bruto (`String[][]` com status `"A"`/`"I"`) vindo do sistema legado para objetos `Aluno` padronizados, evitando que detalhes externos contaminem o domínio do SIGA.

4. **Por que centralizar a matrícula na `FachadaMatricula`?**  
   A matrícula envolve múltiplas etapas dependentes (validar CPF, localizar aluno, verificar vaga na turma, calcular desconto, registrar matrícula e enviar confirmação). A *Facade* garante a ordem correta e impede que a tela (`TelaMatricula`) execute operações parciais.

5. **Como o padrão *State* e o *Template Method* aumentam a segurança do fluxo?**  
   O *State* (`EstadoMatricula`) encapsula as transições válidas (`PRE_MATRICULADA` -> `CONFIRMADA` -> `CONCLUIDA` ou `CANCELADA`), bloqueando operações inválidas por estado. Já o *Template Method* (`DocumentoAcademico`) fixa a validação de regularidade antes de gravar o log de auditoria, evitando registros de documentos não emitidos.

---

## 5. Fluxo da `FachadaMatricula`

```mermaid
flowchart TD
    A[TelaMatricula solicita matricula] --> B{CPF valido?}
    B -- Nao --> E1[Retorna erro: CPF invalido]
    B -- Sim --> C{Aluno existe no repositorio?}
    C -- Nao --> E2[Retorna erro: Aluno nao encontrado]
    C -- Sim --> D{Turma possui vagas?}
    D -- Nao --> E3[Retorna erro: Turma sem vagas]
    D -- Sim --> F[Calcula desconto aplicavel]
    F --> G[Registra matricula e ocupa vaga]
    G --> H[Envia confirmacao por e-mail]
    H --> I[Retorna confirmacao para a tela]
```

---

## 6. Decisões Arquiteturais (ADRs)

* [ADR-001: Uso do Padrão DAO e Persistência em Memória](docs/adr/ADR-001-uso-do-padrao-dao-e-persistencia-em-memoria.md)
* [ADR-002: Adoção de Facade e Adapter no Fluxo de Matrícula](docs/adr/ADR-002-adocao-de-facade-e-adapter-no-fluxo-de-matricula.md)

---

## 7. Limitações Conhecidas

* **Persistência volátil:** Os dados são armazenados em coleções em memória (`Map`/`List`), sendo reiniciados a cada execução do programa.
* **Execução via linha de comando (CLI):** Não há interface gráfica web ou desktop; as interações são simuladas pela classe `Main` de cada módulo.
* **Módulos independentes por aula:** Cada diretório de etapa mantém sua própria classe `Main` para preservar a rastreabilidade incremental das entregas do semestre.

---

## 8. Registro de Evidência — Commit Conjunto de Código e Documentação

* **Hash curto do commit:** `[PREENCHER_HASH_DO_COMMIT]`
* **Quantidade de arquivos alterados no commit:** `7`
* **Escopo:** Atualização conjunta dos contratos Javadoc nas interfaces/serviços (`AlunoDAO`, `ServicoAluno`, `FonteDeAlunos`, `FachadaMatricula`, `EstadoMatricula`, `Desconto`) e da documentação arquitetural no `README.md`.