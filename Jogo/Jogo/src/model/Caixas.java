package model;

import java.util.Random;
import jogo.SessaoJogo;

public class Caixas implements Idestrutivel{
    private String powerUp;
    private Principal jogador = SessaoJogo.getInstance().getJogadorAtual();;
    
    public Caixas(){
        int temp;
        Random r = new Random();
        temp = r.nextInt(10);
        switch( temp ){
            case 0 -> powerUp = "VIDA";
            case 1 -> powerUp = "RAIO";
            case 2 -> powerUp = "BS";
            default -> powerUp = null;
        }
    }
    
    public String getPowerUp() {
        return powerUp;
    }

    public void setPowerUp(String powerUp) {
        this.powerUp = powerUp;
    }
    
    public void upgrade(){
        switch( getPowerUp() ){
            case "VIDA" -> jogador.setVida( jogador.getVida() + 1);
            case "RAIO" -> jogador.setRaioDeExplosão( jogador.getRaioDeExplosão() + 1 );
            case "BS" -> jogador.setQuantidadeBombasSimultâneas( jogador.getQuantidadeBombasSimultâneas() + 1 );
            case "SAIDA" -> { /*n deu pra fazer aqui*/ }
        }
    }
    
    @Override
    public void destruido() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
}
