package modelo;

public class Celula {
    private boolean temPoco;
    private boolean temWumpus;
    private boolean temOuro;

    private boolean temBrisa;
    private boolean temFedor;
    private boolean temResplendor; 

    private boolean visitada;

    public Celula() {
        this.reset();
    }

    public void reset() {
        this.temPoco = false;
        this.temWumpus = false;
        this.temOuro = false;
        this.temBrisa = false;
        this.temFedor = false;
        this.temResplendor = false;
        this.visitada = false;
    }

    public boolean hasPoco() { return temPoco; }
    public void setPoco(boolean p) { this.temPoco = p; }

    public boolean hasWumpus() { return temWumpus; }
    public void setWumpus(boolean w) { this.temWumpus = w; }

    public boolean hasOuro() { return temOuro; }
    public void setOuro(boolean o) { this.temOuro = o; }

    public boolean hasBrisa() { return temBrisa; }
    public void setBrisa(boolean b) { this.temBrisa = b; }

    public boolean hasFedor() { return temFedor; }
    public void setFedor(boolean f) { this.temFedor = f; }

    public boolean hasResplendor() { return temResplendor; }
    public void setResplendor(boolean r) { this.temResplendor = r; }
    
    public boolean isVisitada() { return visitada; }
    public void setVisitada(boolean v) { this.visitada = v; }

    // [P] = Poço, [W] = Wumpus, [~] = Brisa, [X] = Cheiro Ruim, [*] = Brilho 
    @Override
    public String toString() {
        String s = "[";
        if (temAgente) s += "A"; 
        if (temPoco) s += "P";
        if (temWumpus) s += "W";
        if (temOuro) s += "O";
        
        if ((temPoco || temWumpus || temOuro) && (temBrisa || temFedor || temResplendor)) s += "|";
        
        if (temBrisa) s += "~"; 
        if (temFedor) s += "x"; 
        if (temResplendor) s += "*"; 
        
        if (s.equals("[")) return "[   ";
        return s + "]";
    }
    
    public boolean temAgente = false; 
}