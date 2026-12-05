package model;

public class Principal extends Personagem {
    private int quantidadeBombasSimultâneas, raioDeExplosão;
    private String nome;
    private String mapa;
    private String dificuldade;
    
    public Principal ( ) {
        super( 3 );
        this.quantidadeBombasSimultâneas = 1;
        this.raioDeExplosão = 2;
        this.nome = "";
        this.mapa = "Mapas/mapa1.txt";
        this.dificuldade = "Normal";
    }
    
    public void tomarDano(){
        setVida(getVida() - 1);
    }

    public int getQuantidadeBombasSimultâneas() {
        return quantidadeBombasSimultâneas;
    }

    public void setQuantidadeBombasSimultâneas(int quantidadeBombasSimultâneas) {
        this.quantidadeBombasSimultâneas = quantidadeBombasSimultâneas;
    }

    public int getRaioDeExplosão() {
        return raioDeExplosão;
    }

    public void setRaioDeExplosão(int raioDeExplosão) {
        this.raioDeExplosão = raioDeExplosão;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getMapa() {
        return mapa;
    }

    public void setMapa(String mapa) {
        this.mapa = mapa;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public void setDificuldade(String dificuldade) {
        this.dificuldade = dificuldade;
    }
    
 }
