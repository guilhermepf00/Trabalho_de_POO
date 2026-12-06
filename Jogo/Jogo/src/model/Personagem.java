package model;

import java.io.Serializable;

public abstract class Personagem implements Serializable {
    private static final long serialVersionUID = 1L;
    private int vida;
     
    public Personagem ( int vida ) {
        this.vida = vida;
    }

    public int getVida() {
        return vida;
    }

    public void setVida(int vida) {
        this.vida = vida;
    }
    
    
}
