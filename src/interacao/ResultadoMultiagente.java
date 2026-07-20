package interacao;

public class ResultadoMultiagente {
    public final int pontuacaoAgente;
    public final String motivo;
    public final int passos;
    public final boolean wumpusSobreviveu;

    public ResultadoMultiagente(int pontuacaoAgente, String motivo, int passos, boolean wumpusSobreviveu) {
        this.pontuacaoAgente = pontuacaoAgente;
        this.motivo = motivo;
        this.passos = passos;
        this.wumpusSobreviveu = wumpusSobreviveu;
    }
}