import pandas as pd
import matplotlib.pyplot as plt
import numpy as np

df_tabela = pd.read_csv('dados_tabela_wumpus.csv')

ambientes = df_tabela['Ambiente']
v1 = df_tabela['CapturaV1']
v2 = df_tabela['CapturaV2']
v3 = df_tabela['CapturaV3']

x = np.arange(len(ambientes))
width = 0.25

fig, ax1 = plt.subplots(figsize=(9, 4.5))
bar1 = ax1.bar(x - width, v1, width, label='Wumpus v.1 (Reativo)', color='#ff7f0e', edgecolor='black')
bar2 = ax1.bar(x, v2, width, label='Wumpus v.2 (Lógico)', color='#d62728', edgecolor='black')
bar3 = ax1.bar(x + width, v3, width, label='Wumpus v.3 (Genético)', color='#1f77b4', edgecolor='black')

ax1.set_ylabel('Taxa de Captura do Agente (%)', fontsize=12)
ax1.set_xlabel('Dimensão do Ambiente', fontsize=12)
ax1.set_title('Desempenho do Wumpus como Agente: Taxa de Captura (100 Execuções)', fontsize=13, fontweight='bold')
ax1.set_xticks(x)
ax1.set_xticklabels(ambientes)
ax1.legend()
ax1.grid(axis='y', linestyle='--', alpha=0.7)

ax1.bar_label(bar1, fmt='%.1f', padding=3, fontsize=8)
ax1.bar_label(bar2, fmt='%.1f', padding=3, fontsize=8)
ax1.bar_label(bar3, fmt='%.1f', padding=3, fontsize=8)

plt.tight_layout()
plt.savefig('grafico_barras_wumpus.png', dpi=300)
print("-> grafico_barras_wumpus.png gerado com sucesso!")

df_evolucao = pd.read_csv('dados_evolucao_wumpus.csv')
df_10 = df_evolucao[df_evolucao['Dimensao'] == 10]
df_filtrado = df_10[df_10['Geracao'] % 20 == 0]

fig2, ax2 = plt.subplots(figsize=(9, 4.5))
ax2.plot(df_filtrado['Geracao'], df_filtrado['Melhor'], color='#2ca02c', linewidth=2, label='Melhor')
ax2.plot(df_filtrado['Geracao'], df_filtrado['Media'], color='#1f77b4', linewidth=2, label='Média')
ax2.plot(df_filtrado['Geracao'], df_filtrado['Pior'], color='#d62728', linewidth=2, label='Pior')

ax2.set_xlabel('Gerações', fontsize=12)
ax2.set_ylabel('Fitness da População', fontsize=12)
ax2.set_title('Curva de Aprendizado do Wumpus Genético (Ambiente 10x10)', fontsize=13, fontweight='bold')
ax2.legend()
ax2.grid(True, linestyle='--', alpha=0.7)

plt.tight_layout()
plt.savefig('grafico_evolucao_wumpus.png', dpi=300)
print("-> grafico_evolucao_wumpus.png gerado com sucesso!")