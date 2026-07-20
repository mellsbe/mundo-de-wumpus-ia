# Mundo de Wumpus — Agentes Inteligentes e Algoritmos Genéticos

Simulação do clássico problema de Inteligência Artificial **Mundo de Wumpus**, desenvolvida em Java. O projeto evolui progressivamente três arquiteturas cognitivas — **Reativa**, **Baseada em Conhecimento (Lógica)** e **de Aprendizagem (Algoritmo Genético)** — aplicadas primeiro ao Agente explorador e, depois, ao próprio Wumpus, culminando em um ambiente multiagente com interação social via Teoria dos Jogos.

**Autores:** Alice Izadora, Beatriz Silva de Melo, Rafael Vicente, Thiago Teixeira
**Instituição:** Universidade Federal do Pará (UFPA) — Campus Universitário de Tucuruí, Faculdade de Engenharia da Computação
**Disciplina:** Tópicos Especiais em Computadores I
**Professor:** Dr. Otávio Noura

---

## Sobre o projeto

O trabalho está dividido em oito etapas, agrupadas em dois grandes blocos:

**Bloco 1 — O Agente Explorador (Etapas 1 a 5)**
1. Gerador aleatório de ambientes do Mundo de Wumpus.
2. Agente Reativo v.1 (sem memória, escolha aleatória entre regras).
3. Agente Reativo v.2 / Lógico (com memória, inferência e backtracking).
4. Agente de Aprendizagem v.3, via Algoritmo Genético.
5. Validação estatística comparando as três versões em ambientes de 4x4 a 20x20.

**Bloco 2 — O Wumpus como Agente e Interação Multiagente (Etapas 6 a 8)**
6. O Wumpus deixa de ser um obstáculo passivo e ganha três versões próprias (Reativa, Lógica e Genética), territoriais e capazes de decidir quando atacar.
7. Ambiente multiagente: a prioridade de ação entre Agente e Wumpus é decidida por uma disputa do **Dilema do Prisioneiro Iterado**.
8. Validação estatística das três versões do Wumpus (100 execuções por ambiente, oponente padrão: Agente Lógico).

---

## Estrutura do projeto

```
mundo-de-wumpus-ia/
├── src/
│   ├── App.java                       # Ponto de entrada original (Agente v.3 + GUI)
│   ├── DemoGenetico.java              # Demonstração do Agente Genético (Etapa 4)
│   ├── DemoMultiagente.java           # Demonstração do Dilema + Ambiente Multiagente (Etapa 7)
│   │
│   ├── agentes/                       # O Agente explorador
│   │   ├── AgenteGenerico.java        # Superclasse abstrata (ações, atributos comuns)
│   │   ├── AgenteReativo.java         # v.1 — sem memória
│   │   └── AgenteLogico.java          # v.2 — memória, inferência, backtracking
│   │
│   ├── ambiente/
│   │   └── Ambiente.java              # Matriz do mundo: poços, ouro, Wumpus, percepções
│   │
│   ├── modelo/
│   │   └── Celula.java                # Representa uma casa do tabuleiro
│   │
│   ├── genetico/                      # Algoritmo Genético do Agente (v.3)
│   │   ├── Cromossomo.java            # Codifica uma sequência de movimentos
│   │   └── AlgoritmoGenetico.java     # Seleção, cruzamento, mutação, elitismo
│   │
│   ├── wumpus/                        # O Wumpus como agente (Etapa 6)
│   │   ├── WumpusGenerico.java        # Superclasse abstrata
│   │   ├── WumpusReativo.java         # v.1 — sem memória, uma única investida
│   │   ├── WumpusLogico.java          # v.2 — memória, confirmação por persistência
│   │   ├── WumpusGenetico.java        # v.3 — política evoluída (limiar + agressividade)
│   │   ├── GenomaWumpus.java          # Cromossomo do Wumpus (2 genes)
│   │   └── WumpusAlgoritmoGenetico.java  # GA com fitness estocástico (25 mapas/avaliação)
│   │
│   ├── interacao/                     # Ambiente multiagente (Etapa 7)
│   │   ├── EstrategiaIPD.java         # Contrato de estratégia do Dilema do Prisioneiro
│   │   ├── Estrategias.java           # Aleatória, SempreCooperar, SempreTrair, TitForTat
│   │   ├── DilemaPrisioneiro.java     # Motor do jogo (parâmetros T, R, P, S, d, r)
│   │   ├── AmbienteMultiagente.java   # Orquestra o laço de turnos Agente ↔ Wumpus
│   │   └── ResultadoMultiagente.java  # Estrutura de retorno da simulação
│   │
│   └── motor/                         # Execução, experimentos e interface gráfica
│       ├── Simulador.java             # Motor de simulação do Agente sozinho
│       ├── WumpusGUI.java             # Interface gráfica (Swing)
│       ├── ExecutorExperimento.java   # Validação estatística do Agente (Etapa 5)
│       ├── ExecutorExperimentoWumpus.java  # Validação estatística do Wumpus (Etapa 8)
│       └── GeradorDeDados.java        # Exporta CSVs para os gráficos da Etapa 5
│
├── graficos/
│   └── gerar_graficos_wumpus.py       # Script Python que gera os gráficos da Etapa 8
│
├── dados_tabela_wumpus.csv            # Taxas de captura por versão do Wumpus e dimensão
├── dados_evolucao_wumpus.csv          # Melhor/pior/média de fitness por geração (Etapa 8)
├── grafico_barras_wumpus.png          # Gráfico de barras — taxa de captura
├── grafico_evolucao_wumpus.png        # Curva de aprendizado do Wumpus Genético
│
└── .vscode/dados/                     # Dados e gráficos originais da Etapa 5
    ├── dados_tabela.csv
    ├── dados_evolucao.csv
    ├── grafico_barras_comparativo.png
    ├── grafico_linhas_evolucao.png
    └── demo-wumpus.gif
```

---

## Como compilar

Na raiz do projeto:

```powershell
Remove-Item -Recurse -Force bin -ErrorAction SilentlyContinue
javac -d bin -encoding UTF-8 (Get-ChildItem -Recurse -Filter *.java -Path src).FullName
```

> Remover a pasta `bin` antes de recompilar evita que `.class` antigos causem comportamento inconsistente.

---

## Como executar

| Comando | O que faz |
|---|---|
| `java -cp bin App` | Demonstração original: Agente v.3 (Genético) resolvendo o labirinto, com interface gráfica. |
| `java -cp bin DemoGenetico` | Demonstração isolada do treinamento do Agente Genético. |
| `java -cp bin DemoMultiagente` | Demonstração do Dilema do Prisioneiro decidindo a prioridade, seguido da simulação multiagente (Etapa 7). |
| `java -cp bin motor.ExecutorExperimento` | Validação estatística do Agente (Lógico vs. Genético) — Etapa 5. |
| `java -cp bin motor.ExecutorExperimentoWumpus` | Validação estatística das três versões do Wumpus — Etapa 8. Gera `dados_tabela_wumpus.csv` e `dados_evolucao_wumpus.csv`. |
| `java -cp bin motor.GeradorDeDados` | Gera os CSVs de apoio da Etapa 5 (`dados_tabela.csv`, `dados_evolucao.csv`). |

Para saída sem problemas de acentuação no PowerShell:

```powershell
java -Dstdout.encoding=UTF-8 -cp bin motor.ExecutorExperimentoWumpus
```

### Gerando os gráficos (Python)

```bash
cd graficos
python gerar_graficos_wumpus.py
```

Requer `pandas` e `matplotlib` (`pip install pandas matplotlib`). Lê `dados_tabela_wumpus.csv` e `dados_evolucao_wumpus.csv` da raiz do projeto e gera `grafico_barras_wumpus.png` e `grafico_evolucao_wumpus.png`.

---

## Principais resultados (Etapa 8)

Taxa de captura do Agente Lógico por versão do Wumpus, em 100 execuções por dimensão:

| Ambiente | v.1 Reativo | v.2 Lógico | v.3 Genético |
|---|---|---|---|
| 4x4 | 39,0% | 17,0% | **46,0%** |
| 5x5 | **42,0%** | 8,0% | 35,0% |
| 10x10 | 13,0% | 6,0% | **19,0%** |
| 15x15 | 9,0% | 1,0% | **13,0%** |
| 20x20 | 3,0% | 0,0% | **6,0%** |

Detalhes metodológicos, discussão dos resultados e justificativa das métricas escolhidas estão no relatório técnico completo (Etapas 6, 7 e 8).

---

## Licença

Projeto acadêmico desenvolvido para fins educacionais no âmbito da disciplina de Tópicos Especiais em Computadores I — UFPA, Campus Tucuruí.
