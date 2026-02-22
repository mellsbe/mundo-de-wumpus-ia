import pandas as pd
import matplotlib.pyplot as plt
import numpy as np
import os

print("Lendo os dados gerados pelo Java...")

if not os.path.exists('dados_tabela.csv') or not os.path.exists('dados_evolucao.csv'):
    print("ERRO: Os arquivos CSV não foram encontrados. Rode o GeradorDeDados.java primeiro!")
    exit()

df_tabela = pd.read_csv('dados_tabela.csv')

ambientes = df_tabela['Ambiente']
media_v2 = df_tabela['MediaLogico']
media_v3 = df_tabela['MediaGenetico']

x = np.arange(len(ambientes))
width = 0.35

fig, ax1 = plt.subplots(figsize=(8, 4))
bar1 = ax1.bar(x - width/2, media_v2, width, label='Agente v.2 (Lógico)', color='#d62728', edgecolor='black')
bar2 = ax1.bar(x + width/2, media_v3, width, label='Agente v.3 (Genético)', color='#1f77b4', edgecolor='black')

ax1.set_ylabel('Pontuação Média (Fitness)', fontsize=12)
ax1.set_xlabel('Dimensão do Ambiente', fontsize=12)
ax1.set_title('Desempenho Médio: Lógico vs Genético (20 Execuções)', fontsize=14, fontweight='bold')
ax1.set_xticks(x)
ax1.set_xticklabels(ambientes)
ax1.legend()
ax1.grid(axis='y', linestyle='--', alpha=0.7)
ax1.axhline(0, color='black', linewidth=1.2) 

ax1.bar_label(bar1, fmt='%.1f', padding=3, fontsize=9)
ax1.bar_label(bar2, fmt='%.1f', padding=3, fontsize=9)

plt.tight_layout()
plt.savefig('grafico_barras_comparativo.png', dpi=300)
print("-> grafico_barras_comparativo.png gerado com sucesso!")


df_evolucao = pd.read_csv('dados_evolucao.csv')

df_filtrado = df_evolucao[df_evolucao['Geracao'] % 50 == 0]

fig2, ax2 = plt.subplots(figsize=(8, 4))

ax2.plot(df_filtrado['Geracao'], df_filtrado['Fitness'], marker='o', linestyle='-', color='#2ca02c', linewidth=2.5, markersize=6)

ax2.set_xlabel('Gerações', fontsize=12)
ax2.set_ylabel('Melhor Fitness da População', fontsize=12)
ax2.set_title('Curva de Aprendizado do Agente Genético (Ambiente 10x10)', fontsize=14, fontweight='bold')
ax2.grid(True, linestyle='--', alpha=0.7)

plt.tight_layout()
plt.savefig('grafico_linhas_evolucao.png', dpi=300)
print("-> grafico_linhas_evolucao.png gerado com sucesso!")

print("\nTudo pronto! Os gráficos foram salvos na sua pasta como imagens PNG.")
plt.show()